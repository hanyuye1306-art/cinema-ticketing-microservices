#!/usr/bin/env bash
# 查看所选服务的运行日志。此文件将原参数交给同目录的 manage 入口。
exec bash "$(dirname "$0")/manage.sh" logs "$@"
