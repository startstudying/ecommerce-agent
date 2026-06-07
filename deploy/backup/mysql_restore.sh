#!/bin/bash
# MySQL 恢复脚本
# 用法: ./mysql_restore.sh <备份文件>

set -euo pipefail

if [ $# -lt 1 ]; then
  echo "用法: $0 <备份文件.sql.gz>"
  echo "示例: $0 /data/backup/mysql/ecommerce_agent_20260529_120000.sql.gz"
  exit 1
fi

BACKUP_FILE="$1"
MYSQL_HOST="${MYSQL_HOST:-localhost}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-}"
MYSQL_DB="${MYSQL_DB:-ecommerce_agent}"

# 检查备份文件是否存在
if [ ! -f "${BACKUP_FILE}" ]; then
  echo "错误: 备份文件不存在: ${BACKUP_FILE}" >&2
  exit 1
fi

# 二次确认
echo "========================================="
echo "警告: 此操作将覆盖数据库 ${MYSQL_DB} 的所有数据!"
echo "备份文件: ${BACKUP_FILE}"
echo "文件大小: $(du -h "${BACKUP_FILE}" | cut -f1)"
echo "========================================="
read -p "确认恢复? (输入 YES 继续): " CONFIRM

if [ "${CONFIRM}" != "YES" ]; then
  echo "操作已取消"
  exit 0
fi

echo "[$(date)] 开始恢复数据库..."

# 执行恢复
gunzip -c "${BACKUP_FILE}" | mysql \
  -h "${MYSQL_HOST}" \
  -P "${MYSQL_PORT}" \
  -u "${MYSQL_USER}" \
  -p"${MYSQL_PASSWORD}" \
  "${MYSQL_DB}"

if [ $? -eq 0 ]; then
  echo "[$(date)] 数据库恢复成功!"
else
  echo "[$(date)] 数据库恢复失败!" >&2
  exit 1
fi
