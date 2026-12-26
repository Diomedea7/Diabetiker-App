$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$rawPath = Join-Path $projectRoot 'data/raw'
New-Item -ItemType Directory -Path $rawPath -Force | Out-Null
$downloads = @(
    @{ Url = 'https://fdc.nal.usda.gov/download-datasets/'; File = 'usda-downloads.html' },
    @{ Url = 'https://pcospeach.app/pcos-glycemic-index/'; File = 'peach-gi.html' },
    @{ Url = 'https://pcospeach.app/pcos-glycemic-index/pcos-glycemic-index.csv'; File = 'peach-gi.csv' },
    @{ Url = 'https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip'; File = 'usda-sr-legacy.zip' },
    @{ Url = 'https://fdc.nal.usda.gov/api-guide/'; File = 'usda-license.html' }
)
foreach ($download in $downloads) {
    try {
        $target = Join-Path $rawPath $download.File
        if (Test-Path -LiteralPath $target) { continue }
        Invoke-WebRequest -Uri $download.Url -OutFile $target -TimeoutSec 60
        Write-Output "$($download.File): $((Get-Item -LiteralPath $target).Length) bytes"
    } catch { Write-Output "$($download.File): $($_.Exception.Message)" }
}
$archive = Join-Path $rawPath 'usda-sr-legacy.zip'
$expanded = Join-Path $rawPath 'usda'
if ((Test-Path -LiteralPath $archive) -and !(Test-Path -LiteralPath $expanded)) {
    Expand-Archive -LiteralPath $archive -DestinationPath $expanded
    Write-Output 'USDA CSV archive extracted.'
}
