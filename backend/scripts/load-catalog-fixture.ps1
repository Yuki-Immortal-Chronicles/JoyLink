# AI 辅助：本地目录 fixture 加载流程经 Codex 协助整理；密码只由 mysql 客户端交互读取。
$ErrorActionPreference = 'Stop'

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$fixture = Join-Path $projectRoot 'database\fixtures\catalog-demo.sql'
$mysqlCandidates = @(
    $(if ($env:MYSQL_HOME) { Join-Path $env:MYSQL_HOME 'bin\mysql.exe' }),
    'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
) | Where-Object { $_ -and (Test-Path -LiteralPath $_) } | Select-Object -Unique
$mysql = $mysqlCandidates | Select-Object -First 1
$temporaryFixture = Join-Path ([IO.Path]::GetTempPath()) (
    'joylink-catalog-demo-{0}.sql' -f [Guid]::NewGuid().ToString('N')
)

try {
    if (-not (Test-Path -LiteralPath $fixture)) {
        throw "Catalog fixture not found: $fixture"
    }
    if (-not $mysql) {
        throw 'MySQL client was not found. Install MySQL 8 client or set MYSQL_HOME.'
    }

    # MySQL on this Windows setup can misread a SQL file under the Chinese
    # project path. Use an ASCII temporary copy and remove it in finally.
    Copy-Item -LiteralPath $fixture -Destination $temporaryFixture
    $sourcePath = ($temporaryFixture -replace '\\', '/')
    $mysqlArguments = @(
        '--protocol=TCP',
        '--host=localhost',
        '--port=3306',
        '--user=joylink_app',
        '--password',
        '--default-character-set=utf8mb4',
        '--database=joylink',
        "--execute=source $sourcePath"
    )

    Write-Host 'Loading the local catalog fixture. Enter the existing joylink_app password at the MySQL prompt.'
    & $mysql @mysqlArguments
    if ($LASTEXITCODE -ne 0) {
        throw "Catalog fixture loading failed with exit code $LASTEXITCODE."
    }
}
finally {
    Remove-Item -LiteralPath $temporaryFixture -Force -ErrorAction SilentlyContinue
}
