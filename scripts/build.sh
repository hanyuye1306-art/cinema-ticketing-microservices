#!/usr/bin/env bash
# 构建后端 Maven 模块并生成可执行 JAR。此文件将原参数交给同目录的 manage 入口。
exec bash "$(dirname "$0")/manage.sh" build "$@"
