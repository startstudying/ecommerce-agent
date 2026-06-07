#!/bin/bash
# Redis RDB 备份脚本
# 用法: ./redis_backup.sh

set -euo pipefail

BACKUP_DIR="${BACKUP_DIR:-/data/backup/redis}"
DATE=$(date +%Y%m%d_%H%M%S)
REDIS_HOST="${REDIS_HOST:-localhost}"
REDIS_PORT="${REDIS_PORT:-6379}"
REDIS_PASSWORD="${REDIS_PASSWORD:-}"

mkdir -p "${BACKUP_DIR}"

echo "[$(date)] 开始备份 Redis..."

# 触发 BGSAVE
if [ -n "${REDIS_PASSWORD}" ]; then
  redis-cli -h "${REDIS_HOST}" -p "${REDIS_PORT}" -a "${REDIS_PASSWORD}" BGSAVE
else
  redis-cli -h "${REDIS_HOST}" -p "${REDIS_PORT}" BGSAVE
fi

# 等待备份完成
sleep 5

# 复制 RDB 文件
RDB_FILE="${BACKUP_DIR}/dump_${DATE}.rdb"
if [ -n "${REDIS_PASSWORD}" ]; then
  redis-cli -h "${REDIS_HOST}" -p "${REDIS_PORT}" -a "${REDIS_PASSWORD}" --rdb "${RDB_FILE}"
else
  redis-cli -h "${REDIS_HOST}" -p "${REDIS_PORT}" --rdb "${RDB_FILE}"
fi

if [ $? -eq 0 ]; then
  SIZE=$(du -h "${RDB_FILE}" | cut -f1)
  echo "[$(date)] Redis 备份成功: ${RDB_FILE} (${SIZE})"
else
  echo "[$(date)] Redis 备份失败!" >&2
  exit 1
fi

# 清理 7 天前的备份
find "${BACKUP_DIR}" -name "*.rdb" -mtime +7 -delete
echo "[$(date)] Redis 备份完成"
