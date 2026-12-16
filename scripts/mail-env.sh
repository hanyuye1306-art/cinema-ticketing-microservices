# 启动认证服务前准备 SMTP 环境，供 Spring 邮件客户端读取。
# Load QQ SMTP credentials from the macOS login keychain for the Auth child only.
load_gouyan_mac_mail() {
  [[ $(uname -s) == Darwin && ${SMTP_ENABLED:-} != false ]] || return 0
  if [[ -n ${SMTP_HOST:-}${SMTP_USERNAME:-}${SMTP_PASSWORD:-} ]]; then
    return 0
  fi

  local service='gouyan-auth-qq-smtp' entry account password
  if ! entry=$(/usr/bin/security find-generic-password -s "$service" 2>/dev/null); then
    echo '[SMTP] No readable Keychain entry for gouyan-auth-qq-smtp'
    return 0
  fi
  account=$(sed -n 's/^[[:space:]]*"acct"<blob>="\([^"]*\)".*$/\1/p' <<< "$entry")
  if [[ ! $account =~ ^[[:alnum:]._%+-]+@qq\.com$ ]] ||
     ! password=$(/usr/bin/security find-generic-password -s "$service" -a "$account" -w 2>/dev/null) ||
     [[ -z $password ]]; then
    echo '[SMTP] Keychain entry is incomplete or access was denied'
    return 0
  fi

  export SMTP_ENABLED=true SMTP_HOST=smtp.qq.com SMTP_PORT=465
  export SMTP_USERNAME="$account" SMTP_FROM="$account" SMTP_PASSWORD="$password"
  export SMTP_AUTH=true SMTP_SSL=true SMTP_STARTTLS=false
  echo '[SMTP] Loaded QQ SMTP settings from macOS Keychain'
}
