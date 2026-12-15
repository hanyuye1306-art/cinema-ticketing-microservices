# gouyan 课程验收运行手册

## 1. 环境与依赖

本机 Windows 的版本、Git Bash 命令和答辩演练见 [现场答辩操作指导书](现场答辩操作指导书.md)。

项目最近一次完整验证使用以下版本：

- OpenJDK 11.0.32.1（源码目标版本为 Java 8，因此也支持兼容的 JDK 8）
- Apache Maven 3.9.16
- MySQL 8.4.11
- Node.js 20.20.2、npm 10.8.2
- Python 3.14.6
- curl 8.7.1

除 Java、Maven、MySQL、Node.js 和 npm 外，自动化脚本还需要：

- `mysql`：启动前验证数据库连接和电影表
- `lsof`：检查端口并记录服务进程
- `curl`：执行 HTTP 冒烟测试
- `python3`：解析冒烟测试的 JSON 响应

macOS 使用 Homebrew 时可安装主要依赖：

```bash
brew install openjdk@11 maven mysql node lsof python
```

## 2. 数据库连接（禁止自动初始化）

默认模式使用 `jdbc:mysql://127.0.0.1:3306/movie`，用户为 `root`。密码只通过环境变量 `MYSQL_PASSWORD` 提供，不写入仓库；空密码也必须显式导出为空值。启动器会先执行只读连接检查，打印模式、主机、端口、库名和用户（不打印密码），失败即停止且不会切换数据库。

先启动 MySQL：

```bash
brew services start mysql
```

本项目不会创建、重建或导入 `movie`。确认现有库可读：

```bash
export MYSQL_PASSWORD='你的本机数据库密码' # 空密码使用：export MYSQL_PASSWORD=''
MYSQL_PWD="$MYSQL_PASSWORD" mysql --protocol=TCP -h 127.0.0.1 -P 3306 -uroot movie -e "SELECT 1;"
```

Windows PowerShell：

```bash
$env:MYSQL_PASSWORD = '你的本机数据库密码' # 空密码使用：$env:MYSQL_PASSWORD = ''
$env:MYSQL_PWD = $env:MYSQL_PASSWORD
mysql --protocol=TCP --host=127.0.0.1 --port=3306 --user=root --database=movie --execute="SELECT 1;"
```

独立测试库只能显式启用，且库名不能是 `movie`：Bash 使用 `--test-db-url 'jdbc:mysql://127.0.0.1:33306/movie_test?...'`，PowerShell 使用 `-TestDatabaseUrl 'jdbc:mysql://127.0.0.1:33306/movie_test?...'`。测试库的创建和初始化不属于启动流程。旧的 `SPRING_DATASOURCE_DRUID_URL` 与 `MYSQL_TCP_PORT` 覆盖会被启动器移除，不能再隐式改变目标库。

## 3. 安装与构建

前端首次安装依赖：

```bash
(cd gouyan-web/gouyan-user && npm ci)
(cd gouyan-web/gouyan-ui && npm ci)
```

后端测试和打包：

```bash
cd gouyan-cloud
mvn -B install
cd ..
```

## 4. 一键启动

MySQL root 为空密码时：

```bash
MYSQL_PASSWORD='' ./scripts/start-all.sh
```

建议同时为 JWT 设置独立随机密钥（不要提交到仓库）：

```bash
JWT_SECRET='至少32位随机字符串' ./scripts/start-all.sh
```

两个 Vue 项目通过 `VUE_APP_API_BASE_URL` 配置 API 地址，未设置时默认使用
`http://127.0.0.1:8181`。生产构建示例：

```bash
VUE_APP_API_BASE_URL='https://api.example.com' npm run build
```

MySQL root 有密码时，只对当前命令注入密码：

```bash
MYSQL_PASSWORD='你的本机数据库密码' ./scripts/start-all.sh
```

Spring 配置使用 `${MYSQL_PASSWORD}` 读取同名环境变量；`start-all.sh` 会将该值传给每个后端服务。不要把密码写进仓库、Shell 脚本或 `.env` 文件。

可选参数：

- `--backend-only`：不启动两个 Vue 前端。
- `--skip-build`：复用已有构建结果，跳过 Maven 构建。
- `--build`：重新执行 Maven package。
- `--service movie-b`：只启动 Movie-B 及其 Eureka 依赖。
- `--parallel 4`：设置并行启动上限，默认 4。
- `--hystrix-demo`：让一个 Movie 实例延迟响应，并为 Bill 启用熔断演示配置。
- `--test-db-url URL`：显式连接非 `movie` 的隔离测试库；没有此参数时始终连接原始 `movie`。

启动器按 [服务清单](scripts/services.tsv) 调度。Eureka 双节点并行启动，后端等待注册中心，Bill 等待 Movie-A，前端等待 Gateway。后端以 Actuator 和双节点注册表为就绪条件，前端检查 HTTP。首次或源码变化时执行 Maven package，启动阶段直接运行 `*-exec.jar`。全量生命周期包含两个 Eureka、两个 Movie、其余七个后端进程和两个 Vue 前端。

Windows PowerShell 5.1 对应参数为 `-BackendOnly`、`-SkipBuild`、`-Build`、`-Service movie-b`、`-Parallel 4`、`-HystrixDemo`、`-TestDatabaseUrl URL`。

## 5. 状态、日志和停止

```bash
./scripts/status.sh
./scripts/logs.sh bill
./scripts/restart.sh movie-b
./scripts/stop-all.sh
```

```powershell
& ./scripts/start-all.ps1
& ./scripts/status.ps1
& ./scripts/logs.ps1 -Service bill
& ./scripts/restart.ps1 -Service movie-b
& ./scripts/stop-all.ps1 -Service bill,movie-a
& ./scripts/stop-all.ps1
```

Windows 启动和重启时，每个服务从自身进程启动后独立等待就绪，默认 180 秒。等待依赖、排队和该服务启动前的依赖安装不计入它的就绪时间。较慢的电脑可使用 `& ./scripts/start-all.ps1 -ReadyTimeoutSeconds 300` 或 `& ./scripts/restart.ps1 -Service movie-b -ReadyTimeoutSeconds 300`。

启动失败时，脚本会回收本次新启动的进程。遇到 `[TIMEOUT]` 时，按提示检查对应服务的端口、健康检查、Eureka 注册和 `.runtime` 下的日志。`[FORCE]` 表示 Windows 无法通过窗口关闭后台进程，脚本改用强制终止。

关闭前会核对运行记录与进程创建时间，按依赖逆序分批终止。在 macOS/Linux 可用 `bash scripts/stop-all.sh bill movie-a` 指定多个目标。

验收地址：

- Eureka：<http://127.0.0.1:7001>、<http://127.0.0.1:7002>
- Gateway：<http://127.0.0.1:8181>
- 用户前台：<http://127.0.0.1:8080>
- 管理后台：<http://127.0.0.1:8888>
- 课程演示账号：`admin / 123456`

前台支持注册和通过绑定邮箱找回密码，复用现有拼图验证码。真实邮件发送需要配置 SMTP 并重启认证服务，详见 [账号注册与密码找回](gouyan-cloud/gouyan-auth/ACCOUNT_RECOVERY.md)。未配置邮件服务不影响登录或注册。

Windows QQ 邮箱可在项目根目录运行 `powershell -NoProfile -File scripts/configure-mail.ps1` 安全配置；启动器自动加载本机加密凭据。用户资料保存无需输入密码，后台编辑时“新密码”留空会保留原密码。

## 6. 集成回归

正常模式启动后执行：

启动脚本显示完成后，使用 `--wait` 等待注册表、网关登录路由和页面就绪。

```bash
bash scripts/smoke-test.sh --wait
```

请在项目根目录执行。脚本默认使用初始化数据库的课程账号。本机管理员密码已修改时，在 Git Bash 设置当前会话变量。

```bash
read -rsp 'Website admin password: ' GOUYAN_PASSWORD; printf '\n'
export GOUYAN_USERNAME=admin GOUYAN_PASSWORD
bash scripts/smoke-test.sh --wait
```

脚本会验证 Python 是否可用，并以 UTF-8 模式解析接口 JSON，避免 Windows 默认 GBK 编码导致中文订单数据解析失败。

脚本分别验证 Feign 的 `/sysBill/movie/{movieId}` 和 Ribbon 的 `/sysBill/ribbon/movie/{id}`，并检查 `/sysBill/ribbon/instances` 返回的实际策略和实例端口。三个请求均使用 `Token` 请求头。

已有构建时，仅重启 Bill 和 Movie 9010 即可切换 Hystrix 演示模式。下列命令沿用已在当前 Git Bash 设置的数据库及网站账号变量。

```bash
bash scripts/restart.sh --skip-build --hystrix-demo bill movie-a &&
  bash scripts/smoke-test.sh --expect-hystrix --wait
```

```powershell
& ./scripts/restart.ps1 -Service bill,movie-a -SkipBuild -HystrixDemo
```

最后通过用户前台完成一次写链路验收：选择一个仍有空座的场次，创建订单并模拟支付；刷新订单确认状态为已支付，刷新场次确认座位已售出，并在管理后台确认电影票房只增加一次。对同一订单再次提交支付请求时，票房和座位数不应重复增加。

## 7. 常见问题

### MySQL 未运行或认证失败

- 使用 `mysqladmin ping -uroot -p` 检查服务和密码。
- 确认启动命令设置了正确的 `MYSQL_PASSWORD`。
- 空密码环境不要把示例文字或引号作为密码传入。

### 提示数据库 movie 不存在

重新执行“数据库初始化”中的创建和导入命令，并确认 `SHOW TABLES` 有结果。

### 端口已被占用

执行 `./scripts/status.sh`，再用 `lsof -nP -iTCP:端口 -sTCP:LISTEN` 查找占用进程。先确认进程归属，不要直接终止不属于本项目的服务。

### 服务启动超时

检查 `.runtime/服务名.log`。常见原因是数据库认证失败、Eureka 尚未就绪、端口冲突或 Maven 依赖下载失败。

### 图片上传目录

上传图片默认保存在处理上传的服务工作目录下的 `.runtime/uploads/images`。由启动脚本运行时，网关的上传和图片请求统一交给 Auth，默认目录是 `gouyan-cloud/gouyan-auth/.runtime/uploads/images`。可在启动前设置 `GOUYAN_UPLOAD_DIRECTORY` 为自定义目录，重启 Auth 时沿用同一路径。图片 URL 继续以 `/images/` 开头，随 JAR 发布的原有图片仍通过相同 URL 提供。旧版在 IDE 或解包目录中生成的上传图片，可按 `user`、`movie`、`cinema`、`actor` 下的原相对路径迁移到新目录。

### 前端提示缺少 node_modules

分别进入 `gouyan-web/gouyan-user` 和 `gouyan-web/gouyan-ui` 执行 `npm ci`。前端使用锁定的 Webpack 4.47，Windows 实测使用 Node 18.13.0、npm 9.9.4。

### Feign、Ribbon 或 Hystrix 验证失败

- 使用 `smoke-test.sh --wait` 等待 Gateway 发现缓存和路由可用。
- 确认两个 Eureka 页面均能看到全部服务。
- 确认 `GOUYAN-MOVIE` 至少有 9010、9011 两个实例。
- 正常模式验证 Ribbon；只有使用 `--hystrix-demo` 启动时才使用 `--expect-hystrix`。

### 停止后仍有进程

脚本只管理自己记录的 PID 和端口。运行 `./scripts/status.sh` 确认状态，并检查对应 `.runtime` 日志；启动脚本之前已存在的服务需要由其原启动方式停止。

## 管理后台验证记录

后台增删改修复、首页统计口径与回归结果见 [ADMIN_CRUD_VERIFICATION.md](ADMIN_CRUD_VERIFICATION.md)。

### 2026-12-08 工程化实测

同一台 macOS arm64 主机使用 Java 11.0.32.1、Maven 3.9.16 和 Node 20.20.2。旧脚本连本机现有库，功能回归及新版计时用独立 MySQL。构建计时使用已缓存的 Maven 依赖，首次下载环境的耗时会不同。

旧版串行运行 11 个 Maven 启动器，启动阶段每个后端还会额外等待 3 秒，两前端各有 2 秒循环轮询。旧版单次完整启动 160.42 秒，其中 Maven install 日志 9.43 秒。旧版重复启动（跳过构建）1.51 秒、全量关闭 50.98 秒、状态查询 1.35 秒。旧脚本没有单服务重启入口。旧 Windows 路径会为端口轮询反复创建 PowerShell 进程，本轮无法单独测量其耗时。

最终版 Maven package 3.80 秒，构建加全量启动 44.49 秒，已构建全量启动 40.34 秒，重复启动 1.24 秒，状态查询 0.22 秒。Movie-B 的独立重启记录为 13.10 秒。调整前的 Eureka 响应缓存曾使一次已构建启动达到 74.22 秒。最终版日志中 Eureka 就绪约 8 秒，业务 JVM 连同健康和注册检查约 10–12 秒，两个 Vue 就绪约 4 秒。这些阶段会重叠。证据在本机 `.runtime/baseline-*.log`、`.runtime/verified-start.log`、`.runtime/verified-warm-start.log`、`.runtime/verified-repeat-start.log`、`.runtime/verified-warm-status.log` 和 `.runtime/final-restart.log`。

正常模式的独立 Ribbon 六次响应实测为 9011、9010、9011、9010、9011、9010。停止 Movie-B 后，该次运行约 8.73 秒收敛为只剩 9010，随后三次调用均由 9010 返回。Hystrix 实测超时 660 ms、OPEN 短路 2 ms，并在 9011 的 19 ms 成功探测后转为 CLOSED。证据见 `.runtime/optimized-final-smoke.log`、`.runtime/final-failover.log` 和 `.runtime/final-hystrix.log`。

最终版完整关闭 12.81 秒，重复关闭 1.91 秒。服务端口 7001 的外部监听进程在启动冲突和关闭命令后仍可连接。写入一个指向无关进程的过期 PID 记录后，关闭清理了旧记录，进程仍存活。故意传递无效 JVM 参数时，启动在 0.55 秒报告提前退出。日志为 `.runtime/verified-stop.log`、`.runtime/verified-stop-repeat.log`、`.runtime/final-conflict-test.log`、`.runtime/final-stale-pid.log` 和 `.runtime/final-early-exit.log`。

macOS 的正常、熔断和恢复三轮冒烟分别记录在 `.runtime/verified-smoke.log`、`.runtime/verified-demo-smoke.log` 和 `.runtime/verified-restored-smoke.log`。

Windows Server 2022 的原生 Windows PowerShell 5.1 已验证 `start-all.ps1`、网关登录、电影和订单查询、OpenFeign、Ribbon 双实例、临时图片上传读取和删除，以及 `stop-all.ps1` 释放全部七个服务端口。运行器使用独立临时 MySQL，校验确认用户、电影、场次和订单表在冒烟前后未变。原生 PowerShell 执行测试，HTTP 由 `curl.exe` 发出。启动后服务注册与 Gateway 缓存刷新存在时间差，冒烟对只读路由上的短暂 HTTP 503 做了限时重试。 [Windows PowerShell 5.1 运行记录](https://github.com/hanyuye1306-art/cinema-ticketing-microservices/actions/runs/49213351777)

## 现有 Movie 数据库的滚动排片

Movie-A 和 Movie-B 使用同一个可执行 JAR，分别加载 `movie-a` 和 `movie-b` Profile。两者默认使用 `application-druid.yml` 配置的本机 MySQL `movie` 库。自动排片复用服务已有数据源，默认关闭。启用时无需创建数据库或重新导入种子 SQL。

Mac/Linux

```bash
export MYSQL_PASSWORD='现有数据库密码'
export DEMO_SCHEDULE_ENABLED=true
./scripts/start-all.sh
```

Windows PowerShell

```powershell
$env:MYSQL_PASSWORD = '现有数据库密码'
$env:DEMO_SCHEDULE_ENABLED = 'true'
.\scripts\start-all.ps1
```

两个启动器都继承上述环境变量。已运行的 Movie 进程需要重启才能改变开关。启用时在同一终端执行 `./scripts/restart.sh movie-a movie-b` 或 `.\scripts\restart.ps1 -Service movie-a,movie-b`。停用前在 Bash 执行 `unset DEMO_SCHEDULE_ENABLED`，在 PowerShell 执行 `Remove-Item Env:DEMO_SCHEDULE_ENABLED`，然后同样重启两个实例。

开启后，Movie 在启动时和每个北京时间整点检查从今天起共七个自然日。每个符合条件的影院影厅以最近一条正常、非自动生成的场次为模板，并使用真实的影厅座位布局。任意已有场次均占用对应的影院、影厅和日期，包括已停用场次。排片只补足空缺，保持已有场次、座位、订单和关联。两个 Movie 实例使用同一数据库连接级命名锁串行排片，后进入的实例会重新检查场次。上映日期只对本窗口内有有效滚动场次且缺失日期的电影补填，保留已有的历史、当前和未来上映日期。

独立测试库参数 `--test-db-url` 和 `-TestDatabaseUrl` 继续用于隔离测试，与排片开关独立。Movie 默认仅允许在 `movie` 库上启用滚动排片，并用 `SELECT DATABASE()` 检查实际连接。使用其他库做一般测试时保持排片关闭。
