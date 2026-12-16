$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$wrapper = Join-Path $PSScriptRoot 'gradle\wrapper\gradle-wrapper.jar'
$expected = '498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17'
if ((Test-Path $wrapper) -and ((Get-FileHash $wrapper -Algorithm SHA256).Hash.ToLower() -eq $expected)) {
    Write-Host 'Gradle Wrapper is ready.'
    exit 0
}
$urls = @('https://services.gradle.org/distributions/gradle-8.9-wrapper.jar', 'https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar')
$temp = "$wrapper.download"
foreach ($url in $urls) {
    try {
        Invoke-WebRequest -Uri $url -OutFile $temp -UseBasicParsing -TimeoutSec 60
        if ((Get-FileHash $temp -Algorithm SHA256).Hash.ToLower() -ne $expected) { throw 'SHA-256 mismatch' }
        Move-Item -Force $temp $wrapper
        Write-Host 'Gradle Wrapper is ready. Run gradlew.bat assembleDebug.'
        exit 0
    } catch {
        Write-Warning $_.Exception.Message
        Remove-Item $temp -Force -ErrorAction SilentlyContinue
    }
}
throw 'Could not download verified Gradle Wrapper. Check your internet connection and try again.'
