#!/usr/bin/env bash
# 按依赖逆序停止所选服务。此文件将原参数交给同目录的 manage 入口。
exec bash "$(dirname "$0")/manage.sh" stop-all "$@"
