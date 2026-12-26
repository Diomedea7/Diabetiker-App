$ErrorActionPreference = 'Stop'
$folder = Join-Path (Split-Path -Parent $PSScriptRoot) 'data/raw/research'
$papers = @(
    @{ Id='PMC8465557'; Name='pasta-2021' },
    @{ Id='PMC7911001'; Name='pasta-2021-alt' },
    @{ Id='PMC3208016'; Name='fruits-2011' },
    @{ Id='PMC6471337'; Name='millet-2019' },
    @{ Id='PMC8886830'; Name='juices-2022' }
)
foreach ($paper in $papers) {
    $biocTarget = Join-Path $folder "$($paper.Name)-bioc.xml"
    $jatsTarget = Join-Path $folder "$($paper.Name)-jats.xml"
    if ((Test-Path -LiteralPath $biocTarget) -or (Test-Path -LiteralPath $jatsTarget)) { continue }
    $endpoints = @(
        @{ Uri="https://www.ncbi.nlm.nih.gov/research/bionlp/RESTful/pmcoa.cgi/BioC_xml/$($paper.Id)/ascii"; Target=$biocTarget },
        @{ Uri="https://www.ebi.ac.uk/europepmc/webservices/rest/$($paper.Id)/fullTextXML"; Target=$jatsTarget }
    )
    foreach ($endpoint in $endpoints) {
        try {
            Invoke-WebRequest -Uri $endpoint.Uri -OutFile $endpoint.Target -TimeoutSec 20
            Write-Output "$($paper.Name): $((Get-Item -LiteralPath $endpoint.Target).Length) bytes"
            break
        } catch { Write-Output "$($paper.Name): HTTP $([int]$_.Exception.Response.StatusCode) from $(([uri]$endpoint.Uri).Host)" }
    }
}
