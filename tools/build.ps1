param([string[]]$Tasks = @('assembleDebug', 'testDebugUnitTest', 'lintDebug'))
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
Set-Location -LiteralPath $projectRoot
if (!(Test-Path -LiteralPath 'local.properties')) {
    $sdkPath = 'C\:/Users/Micro/AppData/Local/Android/Sdk'
    Set-Content -LiteralPath 'local.properties' -Value "sdk.dir=$sdkPath" -Encoding utf8
}
if (!(Test-Path -LiteralPath 'gradlew.bat')) {
    $installedGradle = 'C:\Users\Micro\.gradle\wrapper\dists\gradle-8.13-all\54h0s9kvb6g2sinako7ub77ku\gradle-8.13\bin\gradle.bat'
    & $installedGradle wrapper --gradle-version 8.13 --distribution-type bin --console=plain
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}
& .\gradlew.bat @Tasks --console=plain
exit $LASTEXITCODE
