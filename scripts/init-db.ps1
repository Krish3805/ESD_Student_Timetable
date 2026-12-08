param(
    [string]$MySqlUser = "ESD",
    [string]$MySqlPassword = "ESD"
)

$ErrorActionPreference = "Stop"
$MysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$DbDir = Join-Path (Split-Path -Parent $PSScriptRoot) "database"

if (-not (Test-Path $MysqlExe)) {
    throw "MySQL client not found at $MysqlExe. Please verify MySQL Server 8.0 is installed."
}

$scripts = @(
    "create_student_timetable.sql",
    "alter_student_timetable.sql",
    "insert_student_timetable.sql"
)

foreach ($script in $scripts) {
    $path = Join-Path $DbDir $script
    Write-Host "Executing $script..." -ForegroundColor Cyan
    Get-Content $path -Raw | & $MysqlExe -u $MySqlUser "-p$MySqlPassword"
    if ($LASTEXITCODE -ne 0) {
        throw "Failed executing $script. Ensure MySQL user '$MySqlUser' has privileges on academic_erp_student."
    }
}

Write-Host "Database academic_erp_student initialized successfully!" -ForegroundColor Green
