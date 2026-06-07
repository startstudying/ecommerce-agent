#!/bin/bash
# MySQL 每日备份脚本
# 用法: ./mysql_backup.sh [保留天数]
# 默认保留 7 天

set -euo pipefail

# 配置
BACKUP_DIR="${BACKUP_DIR:-/data/backup/mysql}"
RETENTION_DAYS="${1:-7}"
DATE=$(date +%Y%m%d_%H%M%S)
MYSQL_HOST="${MYSQL_HOST:-localhost}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-}"
MYSQL_DB="${MYSQL_DB:-ecommerce_agent}"

# 创建备份目录
mkdir -p "${BACKUP_DIR}"

# 备份文件名
BACKUP_FILE="${BACKUP_DIR}/${MYSQL_DB}_${DATE}.sql.gz"

echo "[$(date)] 开始备份 MySQL 数据库: ${MYSQL_DB}"

# 执行备份
mysqldump \
  -h "${MYSQL_HOST}" \
  -P "${MYSQL_PORT}" \
  -u "${MYSQL_USER}" \
  -p"${MYSQL_PASSWORD}" \
  --single-transaction \
  --routines \
  --triggers \
  --events \
  --set-gtid-purged=OFF \
  "${MYSQL_DB}" | gzip > "${BACKUP_FILE}"

# 检查备份是否成功
if [ $? -eq 0 ]; then
  SIZE=$(du -h "${BACKUP_FILE}" | cut -f1)
  echo "[$(date)] 备份成功: ${BACKUP_FILE} (${SIZE})"
else
  echo "[$(date)] 备份失败!" >&2
  exit 1
fi

# 清理旧备份
echo "[$(date)] 清理 ${RETENTION_DAYS} 天前的备份..."
find "${BACKUP_DIR}" -name "*.sql.gz" -mtime +${RETENTION_DAYS} -delete
REMAINING=$(find "${BACKUP_DIR}" -name "*.sql.gz" | wc -l)
echo "[$(date)] 当前备份文件数: ${REMAINING}"

echo "[$(date)] 备份完成"
