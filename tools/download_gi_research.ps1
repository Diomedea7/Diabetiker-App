$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$folder = Join-Path $root 'data/raw/research'
New-Item -ItemType Directory -Path $folder -Force | Out-Null
$sources = @(
    @{ Uri = 'https://www.ncbi.nlm.nih.gov/research/bionlp/RESTful/pmcoa.cgi/BioC_xml/PMC7791047/unicode'; File = 'henry-2021-bioc.xml' },
    @{ Uri = 'https://fattonic.com/data'; File = 'fattonic-discovery.html' },
    @{ Uri = 'https://fattonic.com/data/export/foods.json'; File = 'fattonic-discovery.json' },
    @{ Uri = 'https://epi.grants.cancer.gov/tools/glycemic/'; File = 'nci-gi.html' },
    @{ Uri = 'https://www.cancer.gov/policies/copyright-reuse'; File = 'nci-copyright.html' },
    @{ Uri = 'https://www.ncbi.nlm.nih.gov/research/bionlp/RESTful/pmcoa.cgi/BioC_xml/PMC8465557/unicode'; File = 'pasta-2021-bioc.xml' },
    @{ Uri = 'https://www.ncbi.nlm.nih.gov/research/bionlp/RESTful/pmcoa.cgi/BioC_xml/PMC8886830/unicode'; File = 'juices-2022-bioc.xml' }
)
foreach ($source in $sources) {
    $target = Join-Path $folder $source.File
    if (!(Test-Path -LiteralPath $target)) {
        try { Invoke-WebRequest -Uri $source.Uri -OutFile $target -TimeoutSec 30 }
        catch { Write-Output "$($source.File): download unavailable"; continue }
    }
    Write-Output "$($source.File): $((Get-Item -LiteralPath $target).Length) bytes"
}
