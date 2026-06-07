#!/bin/bash
# 一键备份所有服务
# 用法: ./backup_all.sh

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
BACKUP_DIR="${BACKUP_DIR:-/data/backup}"
DATE=$(date +%Y%m%d_%H%M%S)

echo "========================================="
echo "  电商 Agent 系统 - 全量备份"
echo "  时间: $(date)"
echo "========================================="

# 备份 MySQL
echo ""
echo "[1/2] 备份 MySQL..."
BACKUP_DIR="${BACKUP_DIR}/mysql" "${SCRIPT_DIR}/mysql_backup.sh"

# 备份 Redis
echo ""
echo "[2/2] 备份 Redis..."
BACKUP_DIR="${BACKUP_DIR}/redis" "${SCRIPT_DIR}/redis_backup.sh"

echo ""
echo "========================================="
echo "  全量备份完成!"
echo "  备份目录: ${BACKUP_DIR}"
echo "========================================="
