#!/usr/bin/env bash
#
# backup_verify.sh - Verify MySQL backup integrity
#
# Usage:
#   ./backup_verify.sh <backup_file.sql.gz>
#   ./backup_verify.sh /backups/ecommerce_agent_2024-01-01.sql.gz
#
# Checks performed:
#   1. File exists and is non-empty
#   2. Gzip integrity
#   3. SQL structure validation (contains expected tables)
#   4. Row count spot-checks on critical tables
#   5. Optional: restore to a temporary database and verify

set -euo pipefail

BACKUP_FILE="${1:?Usage: $0 <backup_file.sql.gz>}"
MYSQL_USER="${VERIFY_MYSQL_USER:-root}"
MYSQL_PASS="${VERIFY_MYSQL_PASSWORD:-}"
MYSQL_HOST="${VERIFY_MYSQL_HOST:-localhost}"
MYSQL_PORT="${VERIFY_MYSQL_PORT:-3306}"
TEMP_DB="_backup_verify_$(date +%s)"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info()  { echo -e "${GREEN}[PASS]${NC} $1"; }
log_warn()  { echo -e "${YELLOW}[WARN]${NC} $1"; }
log_error() { echo -e "${RED}[FAIL]${NC} $1"; }

PASS_COUNT=0
FAIL_COUNT=0

pass() { log_info "$1"; ((PASS_COUNT++)); }
fail() { log_error "$1"; ((FAIL_COUNT++)); }

cleanup() {
    if mysql -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" ${MYSQL_PASS:+-p"$MYSQL_PASS"} -e "DROP DATABASE IF EXISTS \`$TEMP_DB\`" 2>/dev/null; then
        echo "Cleaned up temporary database: $TEMP_DB"
    fi
}
trap cleanup EXIT

echo "============================================"
echo "  Backup Verification: $(basename "$BACKUP_FILE")"
echo "  Date: $(date '+%Y-%m-%d %H:%M:%S')"
echo "============================================"
echo ""

# --- Check 1: File exists and non-empty ---
if [[ ! -f "$BACKUP_FILE" ]]; then
    fail "File not found: $BACKUP_FILE"
    exit 1
fi

FILE_SIZE=$(stat -c%s "$BACKUP_FILE" 2>/dev/null || stat -f%z "$BACKUP_FILE" 2>/dev/null || echo 0)
if [[ "$FILE_SIZE" -eq 0 ]]; then
    fail "Backup file is empty (0 bytes)"
    exit 1
fi
pass "File exists and is non-empty ($(( FILE_SIZE / 1024 / 1024 )) MB)"

# --- Check 2: Gzip integrity ---
if ! gzip -t "$BACKUP_FILE" 2>/dev/null; then
    fail "Gzip integrity check failed - file may be corrupted"
    exit 1
fi
pass "Gzip integrity OK"

# --- Check 3: SQL structure validation ---
TEMP_SQL="/tmp/backup_verify_$$.sql"
gunzip -c "$BACKUP_FILE" > "$TEMP_SQL" 2>/dev/null || { fail "Failed to decompress backup"; exit 1; }

EXPECTED_TABLES=("product" "product_sku" "inventory" "tenant" "shop" "knowledge_item" "ai_request_trace" "ai_model_call_log")
MISSING_TABLES=()

for table in "${EXPECTED_TABLES[@]}"; do
    if ! grep -qi "CREATE TABLE.*\`$table\`\|INSERT INTO.*\`$table\`" "$TEMP_SQL"; then
        MISSING_TABLES+=("$table")
    fi
done

if [[ ${#MISSING_TABLES[@]} -gt 0 ]]; then
    fail "Missing expected tables: ${MISSING_TABLES[*]}"
else
    pass "All expected tables found in backup"
fi

# --- Check 4: SQL syntax spot-check ---
if grep -qi "CREATE TABLE" "$TEMP_SQL" || grep -qi "INSERT INTO" "$TEMP_SQL"; then
    pass "Backup contains CREATE TABLE and/or INSERT statements"
else
    fail "Backup does not contain expected SQL statements"
fi

# --- Check 5: Restore to temporary database ---
echo ""
echo "Attempting restore to temporary database: $TEMP_DB"

MYSQL_CMD="mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER"
if [[ -n "$MYSQL_PASS" ]]; then
    MYSQL_CMD="$MYSQL_CMD -p$MYSQL_PASS"
fi

# Create temp database
if ! $MYSQL_CMD -e "CREATE DATABASE \`$TEMP_DB\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci" 2>/dev/null; then
    log_warn "Could not create temporary database - skipping restore verification"
    log_warn "Set VERIFY_MYSQL_USER / VERIFY_MYSQL_PASSWORD / VERIFY_MYSQL_HOST to enable restore check"
    rm -f "$TEMP_SQL"
    echo ""
    echo "============================================"
    echo "  Results: $PASS_COUNT passed, $FAIL_COUNT failed"
    echo "============================================"
    if [[ $FAIL_COUNT -gt 0 ]]; then
        exit 1
    fi
    exit 0
fi

# Restore
if $MYSQL_CMD "$TEMP_DB" < "$TEMP_SQL" 2>/dev/null; then
    pass "Backup restored successfully to temporary database"
else
    fail "Restore to temporary database failed"
    rm -f "$TEMP_SQL"
    exit 1
fi

# Row count checks on critical tables
CRITICAL_TABLES=("product" "tenant" "shop")
for table in "${CRITICAL_TABLES[@]}"; do
    COUNT=$($MYSQL_CMD -N -e "SELECT COUNT(*) FROM \`$table\`" "$TEMP_DB" 2>/dev/null || echo "-1")
    if [[ "$COUNT" -ge 0 ]]; then
        pass "Table '$table': $COUNT rows"
    else
        fail "Table '$table': could not count rows"
    fi
done

# Clean up temp SQL
rm -f "$TEMP_SQL"

echo ""
echo "============================================"
echo "  Results: $PASS_COUNT passed, $FAIL_COUNT failed"
echo "============================================"

if [[ $FAIL_COUNT -gt 0 ]]; then
    exit 1
fi
exit 0
