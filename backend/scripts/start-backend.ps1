# AI 辅助：本地启动流程经 Codex 协助整理；密码由项目使用者输入且不写入项目文件。
$ErrorActionPreference = 'Stop'

$backendDirectory = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$jarRelativePath = '.\target\joylink-backend-0.0.1-SNAPSHOT.jar'
$jar = Join-Path $backendDirectory 'target\joylink-backend-0.0.1-SNAPSHOT.jar'
$previousJavaHome = $env:JAVA_HOME
$previousPath = $env:Path
$hadDatabasePassword = Test-Path Env:\JOYLINK_DB_PASSWORD
$previousDatabasePassword = $env:JOYLINK_DB_PASSWORD
$hadDatabaseUrl = Test-Path Env:\JOYLINK_DB_URL
$previousDatabaseUrl = $env:JOYLINK_DB_URL
$hadDatabaseUsername = Test-Path Env:\JOYLINK_DB_USERNAME
$previousDatabaseUsername = $env:JOYLINK_DB_USERNAME
$passwordPointer = [IntPtr]::Zero
$plainPassword = $null
$javaExitCode = 0

function Test-Jdk17 {
    param([string]$Candidate)

    if ([string]::IsNullOrWhiteSpace($Candidate)) {
        return $false
    }
    $java = Join-Path $Candidate 'bin\java.exe'
    if (-not (Test-Path -LiteralPath $java)) {
        return $false
    }
    # Java deliberately writes -version to stderr. Invoke it through cmd so
    # PowerShell's Stop error policy does not treat normal version output as a failure.
    $versionOutput = (& cmd.exe /c "`"$java`" -version 2>&1" | Out-String)
    return $LASTEXITCODE -eq 0 -and $versionOutput -match 'version "17\.'
}

try {
    if (-not (Test-Path -LiteralPath $jar)) {
        throw "Executable JAR not found: $jar. Run .\mvnw.cmd -DskipTests package in the backend directory first."
    }

    $jdkCandidates = @($env:JAVA_HOME, 'C:\Program Files\Java\jdk-17') |
        Where-Object { -not [string]::IsNullOrWhiteSpace($_) } |
        Select-Object -Unique
    $jdk17 = $jdkCandidates | Where-Object { Test-Jdk17 $_ } | Select-Object -First 1
    if (-not $jdk17) {
        throw 'JDK 17 was not found. Set JAVA_HOME to a JDK 17 installation and retry.'
    }

    $securePassword = Read-Host 'Enter the joylink_app password' -AsSecureString
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    $securePassword.Dispose()

    $env:JOYLINK_DB_PASSWORD = $plainPassword
    $env:JOYLINK_DB_URL = 'jdbc:mysql://localhost:3306/joylink'
    $env:JOYLINK_DB_USERNAME = 'joylink_app'
    $env:JAVA_HOME = $jdk17
    $env:Path = "$jdk17\bin;$previousPath"

    Push-Location $backendDirectory
    try {
        Write-Host 'Starting JoyLink backend from the executable JAR. Press Ctrl+C to stop it.'
        # Keep the JAR argument relative. Java on this Windows setup can
        # garble the Chinese absolute project path when it crosses a process
        # boundary, while the relative path works from the current directory.
        & (Join-Path $jdk17 'bin\java.exe') '-jar' $jarRelativePath
        $javaExitCode = $LASTEXITCODE
    }
    finally {
        Pop-Location
    }
}
finally {
    $plainPassword = $null
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
    if ($hadDatabasePassword) {
        $env:JOYLINK_DB_PASSWORD = $previousDatabasePassword
    }
    else {
        Remove-Item Env:\JOYLINK_DB_PASSWORD -ErrorAction SilentlyContinue
    }
    if ($hadDatabaseUrl) {
        $env:JOYLINK_DB_URL = $previousDatabaseUrl
    }
    else {
        Remove-Item Env:\JOYLINK_DB_URL -ErrorAction SilentlyContinue
    }
    if ($hadDatabaseUsername) {
        $env:JOYLINK_DB_USERNAME = $previousDatabaseUsername
    }
    else {
        Remove-Item Env:\JOYLINK_DB_USERNAME -ErrorAction SilentlyContinue
    }
    if ([string]::IsNullOrEmpty($previousJavaHome)) {
        Remove-Item Env:\JAVA_HOME -ErrorAction SilentlyContinue
    }
    else {
        $env:JAVA_HOME = $previousJavaHome
    }
    $env:Path = $previousPath
    $previousDatabasePassword = $null
}

if ($javaExitCode -ne 0) {
    throw "Backend process exited with code $javaExitCode."
}
