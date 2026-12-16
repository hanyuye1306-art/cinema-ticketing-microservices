#!/usr/bin/env bash
# 服务生命周期统一入口。读取 services.tsv，按依赖、端口和健康状态调度各实例。
# 失败命令、未定义变量和失败管道按严格模式处理；脚本内用条件分支显式处理可预期的失败。
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
runtime=$root/.runtime
# 第一个位置参数为操作；shift 移走操作名，留下服务名和启动选项。
action=$1
shift
# 在 Git Bash 等 Windows 兼容环境，把 Bash 选项翻译成 PowerShell 参数并切换到对应入口。
case $(uname -s) in
  MINGW*|MSYS*|CYGWIN*)
    args=()
    while (($#)); do
      case $1 in
        --backend-only) args+=(-BackendOnly);;
        --skip-build) args+=(-SkipBuild);;
        --build) args+=(-Build);;
        --hystrix-demo) args+=(-HystrixDemo);;
        --test-db-url) args+=(-TestDatabaseUrl "$2"); shift;;
        --parallel) args+=(-Parallel "$2"); shift;;
        --service) args+=("$2"); shift;;
        *) args+=("$1");;
      esac
      shift
    done
    exec powershell.exe -NoProfile -ExecutionPolicy Bypass -File "$(cygpath -w "$root/scripts/$action.ps1")" ${args[@]+"${args[@]}"}
    ;;
esac

# 默认最多同时启动四个实例。--backend-only 过滤前端，--skip-build 复用已有包，--build 强制构建，--hystrix-demo 启用演示模式。
parallel=4
backend=false
skip=false
force=false
demo=false
db_mode=normal
test_db_url=
targets=' '
created=' '
mkdir -p "$runtime"
while (($#)); do
  case $1 in
    --backend-only) backend=true;;
    --skip-build) skip=true;;
    --build) force=true;;
    --hystrix-demo) demo=true;;
    --test-db-url) db_mode=test; test_db_url=${2:?missing test JDBC URL}; shift;;
    --parallel) parallel=${2:?missing parallel count}; shift;;
    --service) targets="$targets${2:?missing service} "; shift;;
    -*) echo "Unknown option: $1" >&2; exit 2;;
    *) targets="$targets$1 ";;
  esac
  shift
done
if [[ $db_mode == test && $test_db_url != jdbc:mysql://* ]]; then
  echo "--test-db-url must be a jdbc:mysql:// URL" >&2; exit 2
fi
if [[ $db_mode == test && ( $test_db_url == *@* || $test_db_url == *password=* ) ]]; then
  echo "Credentials are forbidden in --test-db-url; use MYSQL_PASSWORD" >&2; exit 2
fi
[[ $parallel =~ ^[1-9][0-9]*$ ]] || exit 2
selected=$targets
manifest=$(tr -d '\r' < scripts/services.tsv)
# 从 services.tsv 读取实例对应的模块、端口、依赖、应用名和启动参数，后续函数共用这些值。
lookup() {
  local row
  row=$(awk -F'|' -v name="$1" '$1 == name { print; found = 1 } END { if (!found) exit 1 }' <<< "$manifest") ||
    { echo "Unknown service: $1" >&2; return 1; }
  IFS='|' read -r name component port dependencies app args demo_args <<< "$row"
  jar=$root/gouyan-cloud/$component/target/$component-0.0.1-SNAPSHOT-exec.jar
  mode=normal
  case $name in actor|auth|cinema|hall|movie-a|movie-b|admin|bill) mode="normal-db-$db_mode";; esac
  if $demo && [[ -n $demo_args ]]; then args="$args $demo_args"; mode="hystrix-demo-db-$db_mode"; fi
  if [[ $component == gouyan-movie && ${DEMO_SCHEDULE_ENABLED:-} == [Tt][Rr][Uu][Ee] ]]; then
    mode="$mode-schedule"
  fi
}
database_service() {
  case $name in actor|auth|cinema|hall|movie-a|movie-b|admin|bill) return 0;; *) return 1;; esac
}
# 整理选定数据库的连接地址及环境变量，测试模式使用单独提供的 JDBC 地址。
configure_database() {
  export MYSQL_PASSWORD=${MYSQL_PASSWORD:-}
  db_url='jdbc:mysql://127.0.0.1:3306/movie?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8'
  db_host=127.0.0.1 db_port=3306 db_name=movie
  if [[ $db_mode == test ]]; then
    db_url=$test_db_url
    local address=${db_url#jdbc:mysql://} authority path
    authority=${address%%/*}; path=${address#*/}
    db_name=${path%%\?*}; db_host=${authority%%:*}; db_port=${authority##*:}
    [[ $authority == *:* ]] || db_port=3306
    [[ -n $db_host && -n $db_name && $db_name != movie ]] || {
      echo "Test mode requires an explicit non-movie database" >&2; return 1;
    }
  fi
  unset SPRING_DATASOURCE_DRUID_URL MYSQL_TCP_PORT
  command -v mysql >/dev/null || { echo "mysql client is required for database preflight" >&2; return 1; }
  echo "[DB] mode=$db_mode host=$db_host port=$db_port database=$db_name user=root"
  if ! MYSQL_PWD=$MYSQL_PASSWORD mysql --protocol=TCP --connect-timeout=5 -h "$db_host" -P "$db_port" -uroot -D "$db_name" --batch --skip-column-names -e 'SELECT 1' >/dev/null; then
    echo "[DB ERROR] Cannot connect to $db_host:$db_port/$db_name as root; no fallback was attempted" >&2
    return 1
  fi
}
front() { [[ $name == *-web ]]; }
for target in $targets; do lookup "$target"; done
if [[ $targets == ' ' ]]; then
  while IFS='|' read -r target _; do
    [[ $target == '#'* ]] && continue
    if $backend && [[ $target == *-web ]]; then continue; fi
    selected="$selected$target "
  done <<< "$manifest"
fi
# 递归加入所选实例的前置依赖，直到服务清单覆盖启动顺序所需的节点。
include_dependencies() {
  local dependency prior
  lookup "$1"
  prior=$dependencies
  for dependency in ${prior//,/ }; do
    [[ $selected == *" $dependency "* ]] && continue
    selected="$selected$dependency "
    include_dependencies "$dependency"
  done
}

process_start() { LC_ALL=C ps -p "$1" -o lstart= 2>/dev/null | awk '{$1=$1; print}'; }
# 把记录中的 PID 和启动时间与当前进程核对，防止 PID 被其他程序复用。
owned() {
  [[ -s $runtime/$name.run ]] || return 1
  { read -r pid; read -r born; read -r recorded_mode; } < "$runtime/$name.run"
  [[ $pid =~ ^[1-9][0-9]*$ && -n $born && $(process_start "$pid") == "$born" ]] || return 1
  ps ww -p "$pid" -o command= | awk -v marker="$runtime/$name.run" 'index($0, marker) { found = 1 } END { exit !found }'
}
listeners() { lsof -nP -iTCP -sTCP:LISTEN -FpPn 2>/dev/null || true; }
port_owners() {
  awk -v port="$port" '/^p/{pid=substr($0,2)} $0 ~ ":" port "$" {print pid}' <<< "$1"
}
# 检查当前服务是否已返回健康响应，作为后续依赖启动的条件之一。
healthy() {
  if front; then
    curl -fsS --max-time 3 -o /dev/null "http://127.0.0.1:$port/"
  else
    curl -fsS --max-time 3 "http://127.0.0.1:$port/actuator/health" |
      awk '/^[[:space:]]*\{"status"[[:space:]]*:[[:space:]]*"UP"/ {up=1} END {exit !up}'
  fi
}
# 访问 Eureka 注册表确认应该注册的实例已出现。
registered() {
  [[ -z $app ]] && return 0
  local peer
  for peer in 7001 7002; do
    curl -fsS --max-time 3 -H 'Accept: application/xml' "http://127.0.0.1:$peer/eureka/apps/$app" 2>/dev/null |
      awk -v port="$port" 'BEGIN { RS="</instance>" } /<status>UP<\/status>/ && $0 ~ "<port[^>]*>" port "</port>" {up=1} END {exit !up}' || return 1
  done
}

# 检测 JAR 和构建时间戳。只有 Maven 成功后才提交新的缓存标记。
build_backend() {
  local stamp=$runtime/build.stamp target missing=false inputs
  for target in $selected; do
    lookup "$target"
    if ! front && [[ ! -s $jar ]]; then missing=true; fi
  done
  if $skip; then
    if $missing; then echo "Executable JAR missing; run scripts/build.sh" >&2; return 1; fi
    return
  fi
  inputs=$(find gouyan-cloud -name target -prune -o -type f \( -name pom.xml -o -path '*/src/*' \) -print | LC_ALL=C sort | cksum)
  if ! $force && ! $missing && [[ -f $stamp && $(cat "$stamp") == "$inputs" ]] &&
    [[ -z $(find gouyan-cloud \( -name target -prune \) -o \( -type f -newer "$stamp" \( -name pom.xml -o -path '*/src/*' \) -print \)) ]]; then
    echo "[BUILD] cached"
    return
  fi
  printf '%s\n' "$inputs" > "$stamp.pending"
  mvn -B -f gouyan-cloud/pom.xml -DskipTests package
  mv "$stamp.pending" "$stamp"
}

# 先挑出没有其他待停实例依赖的一批服务，给受管理的进程组发送 TERM；超时后再强制停止。
stop_services() {
  local remaining=$1 target other deps batch snapshot deadline rc=0
  while [[ $remaining != ' ' ]]; do
    batch=' '
    for target in $remaining; do
      for other in $remaining; do
        lookup "$other"
        deps=",${dependencies},"
        [[ $deps != *",$target,"* ]] || break
      done
      [[ $deps != *",$target,"* ]] && batch="$batch$target "
    done
    for target in $batch; do
      lookup "$target"
      if owned; then
        echo "[TERM] $name PID=$pid"
        kill -TERM -- "-$pid" 2>/dev/null || true
      fi
    done
    deadline=$((SECONDS + 5))
    while :; do
      local active=false
      for target in $batch; do lookup "$target"; if owned; then active=true; fi; done
      if ! $active || ((SECONDS >= deadline)); then break; fi
      sleep 0.2
    done
    for target in $batch; do
      lookup "$target"
      if owned; then
        echo "[KILL] $name PID=$pid"
        kill -KILL -- "-$pid" 2>/dev/null || true
      fi
      remaining=${remaining/ $target / }
    done
  done
  snapshot=$(listeners)
  for target in $1; do
    lookup "$target"
    if [[ -n $(port_owners "$snapshot") ]]; then
      echo "[OCCUPIED] $name :$port"
      rc=1
    elif ! owned; then
      rm -f "$runtime/$name.run" "$runtime/$name.pid"
    fi
  done
  return "$rc"
}

# 前端由 Node 执行 Vue CLI，后端由 Java 运行 JAR。记录 PID、启动时间与命令，并把输出写到 .runtime 日志。
launch() {
  local command=() directory born
  if front; then
    directory=$root/gouyan-web/$component
    local fingerprint
    fingerprint=$(cd "$directory" && cksum package.json package-lock.json)
    if [[ ! -f $directory/node_modules/@vue/cli-service/bin/vue-cli-service.js ||
          $(cat "$runtime/$name.dependencies" 2>/dev/null || true) != "$fingerprint" ]]; then
      (cd "$directory" && npm ci)
      printf '%s\n' "$fingerprint" > "$runtime/$name.dependencies"
    fi
    command=(node -e 'process.argv[1] = require.resolve("./node_modules/@vue/cli-service/bin/vue-cli-service"); require(process.argv[1])' "$runtime/$name.run" serve --port "$port")
  else
    directory=$root/gouyan-cloud/$component
    # Manifest arguments are whitespace-delimited flags; paths are separate array items.
    command=(java "-Dgouyan.runtime=$runtime/$name.run" -jar "$jar")
    if [[ $component != gouyan-movie ]]; then command+=("--server.port=$port"); fi
    command+=($args)
    if database_service; then command+=("--spring.datasource.druid.url=$db_url"); fi
  fi
  (( began = SECONDS + 1 ))
  set -m
  (
    cd "$directory"
    if [[ $name == auth ]]; then
      source "$root/scripts/mail-env.sh"
      load_gouyan_mac_mail
    fi
    exec nohup "${command[@]}"
  ) </dev/null >"$runtime/$name.log" 2>&1 &
  pid=$!
  set +m
  born=$(process_start "$pid")
  printf '%s\n' "$pid" "$born" "$mode" "${command[@]}" > "$runtime/$name.run"
  printf '%s\n' "$pid" > "$runtime/$name.pid"
  printf '%s\n' "$began" > "$runtime/$name.started"
  created="$created$name "
}

# 同时验证进程属于本脚本、端口由它监听、健康检查通过，并满足注册条件。
probe() {
  lookup "$1"
  owned && [[ $(port_owners "$2" | sort -u) == "$pid" ]] && healthy && registered
}

# 先补齐依赖并准备构建产物，再在 pending、running、ready 间推进实例。前置项就绪才启动依赖方，受并发数和超时约束。
start_services() {
  local target pending running=' ' ready=' ' count snapshot deps dependency usable start now probes
  for target in $selected; do include_dependencies "$target"; done
  build_backend
  pending=$selected
  start=$SECONDS
  while [[ $pending != ' ' || $running != ' ' ]]; do
    snapshot=$(listeners)
    probes=''
    for target in $running; do
      lookup "$target"
      if ! owned; then echo "[EXIT] $name $runtime/$name.log" >&2; return 1; fi
      (probe "$target" "$snapshot") >/dev/null 2>&1 &
      probes="$probes $target:$!"
    done
    for entry in $probes; do
      target=${entry%:*}
      if wait "${entry#*:}"; then
        lookup "$target"
        owned || return 1
        now=$(cat "$runtime/$name.started")
        echo "[UP] $name :$port PID=$pid $((SECONDS - now + 1))s $runtime/$name.log"
        running=${running/ $target / }
        ready="$ready$target "
      fi
    done
    set -- $running
    count=$#
    for target in $pending; do
      lookup "$target"
      deps=$dependencies
      usable=true
      for dependency in ${deps//,/ }; do [[ $ready == *" $dependency "* ]] || usable=false; done
      $usable || continue
      if owned; then
        if [[ $mode != "$recorded_mode" ]]; then echo "[MODE] Restart $name to change mode" >&2; return 1; fi
        if probe "$name" "$snapshot" >/dev/null 2>&1; then
          echo "[REUSE] $name :$port PID=$pid"
          ready="$ready$name "
          pending=${pending/ $target / }
          continue
        fi
        echo "[UNHEALTHY] $name $runtime/$name.log" >&2
        return 1
      fi
      if [[ -n $(port_owners "$snapshot") ]]; then echo "[CONFLICT] $name :$port" >&2; return 1; fi
      (( count < parallel )) || continue
      launch
      running="$running$target "
      pending=${pending/ $target / }
      count=$((count + 1))
    done
    if ((SECONDS - start >= ${GOUYAN_START_TIMEOUT:-120})); then
      echo "[TIMEOUT] pending:$pending running:$running" >&2
      return 1
    fi
    if [[ $running != ' ' ]]; then sleep 0.25; fi
  done
}

# 根据入口脚本给出的操作分发到状态、日志、构建或生命周期管理流程。
case $action in
  status)
    snapshot=$(listeners)
    for target in $selected; do
      (
        lookup "$target"
        if probe "$target" "$snapshot" 2>/dev/null; then state="UP PID=$pid"
        elif owned; then state="NOT READY PID=$pid"
        elif [[ -n $(port_owners "$snapshot") ]]; then state=OCCUPIED
        else state=DOWN; fi
        echo "$name :$port $state $runtime/$name.log"
      ) &
    done
    wait
    ;;
  logs)
    [[ $targets != ' ' ]] || { echo "Specify a service" >&2; exit 2; }
    for target in $targets; do tail -n 50 "$runtime/$target.log"; done
    ;;
  start-all|stop-all|restart|build)
    lock=$runtime/manage.lock
    mkdir "$lock" 2>/dev/null || { echo "Another lifecycle command is active: $lock" >&2; exit 1; }
    trap 'rc=$?; if ((rc)) && [[ $created != " " ]]; then stop_services "$created" || true; fi; rmdir "$lock"; exit "$rc"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    # 根据入口脚本给出的操作分发到状态、日志、构建或生命周期管理流程。
    case $action in
      build) force=true; build_backend;;
      stop-all) stop_services "$selected";;
      restart)
        [[ $targets != ' ' ]] || { echo "Specify a service" >&2; exit 2; }
        configure_database
        stop_services "$selected"
        start_services
        ;;
      start-all) configure_database; start_services;;
    esac
    ;;
  *) exit 2;;
esac
