#!/usr/bin/env bash
# 查看端口、进程和健康状态。此文件将原参数交给同目录的 manage 入口。
exec bash "$(dirname "$0")/manage.sh" status "$@"
