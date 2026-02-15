$ErrorActionPreference = "Stop"

$mavenVersion = "3.9.6"
$mavenUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$mavenVersion/apache-maven-$mavenVersion-bin.zip"
$zipFile = "maven.zip"
$extractPath = "tools"
$mavenHome = "$extractPath\apache-maven-$mavenVersion"
$mvnCmd = "$mavenHome\bin\mvn.cmd"

if (-not (Test-Path $mvnCmd)) {
    Write-Host "Maven not found locally. Downloading version $mavenVersion..."
    Invoke-WebRequest -Uri $mavenUrl -OutFile $zipFile
    
    Write-Host "Extracting Maven..."
    if (-not (Test-Path $extractPath)) { New-Item -ItemType Directory -Path $extractPath | Out-Null }
    Expand-Archive -Path $zipFile -DestinationPath $extractPath -Force
    
    # Clean up zip
    Remove-Item $zipFile
    Write-Host "Maven installed to $mavenHome"
}
else {
    Write-Host "Using existing local Maven at $mavenHome"
}

Write-Host "Starting Spring Boot Application..."
& $mvnCmd clean spring-boot:run
