#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DB_USER="${1:-ESD}"
DB_PASS="${2:-ESD}"
CLIENT_BIN="$(command -v mariadb || command -v mysql || true)"

if [[ -z "$CLIENT_BIN" ]]; then
  echo "Error: Neither 'mariadb' nor 'mysql' client was found in PATH." >&2
  exit 1
fi

for script in create_student_timetable.sql alter_student_timetable.sql insert_student_timetable.sql; do
  echo "Executing $script..."
  "$CLIENT_BIN" -u "$DB_USER" "-p$DB_PASS" < "$ROOT_DIR/database/$script"
done

echo "Database academic_erp_student initialized successfully!"
