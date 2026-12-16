#!/usr/bin/env bash
# 解析依赖并启动选中的服务。此文件将原参数交给同目录的 manage 入口。
exec bash "$(dirname "$0")/manage.sh" start-all "$@"
