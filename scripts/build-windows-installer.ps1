$ErrorActionPreference = "Stop"

Write-Host "Building fat JAR with Maven..."
mvn -B clean package

$pomXml = [xml](Get-Content "pom.xml")
$version = $pomXml.project.version
$artifactId = $pomXml.project.artifactId

$distDir = "target\dist"
$outDir = "target\installer"
New-Item -ItemType Directory -Force -Path $distDir | Out-Null
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$fatJar = "target\$artifactId-$version-jar-with-dependencies.jar"
if (-not (Test-Path $fatJar)) {
    throw "Fat JAR not found: $fatJar"
}

Copy-Item $fatJar "$distDir\dialer.jar" -Force

Write-Host "Packaging Windows EXE installer (version $version)..."
jpackage `
  --type exe `
  --name "SprintBot Dialer" `
  --app-version $version `
  --vendor "Sprint S.A." `
  --description "SprintBot Dialer GUI Client" `
  --input $distDir `
  --dest $outDir `
  --main-jar dialer.jar `
  --main-class pl.sprint.bot.dialer.gui.Login `
  --icon "src\main\resources\dialer.ico" `
  --win-dir-chooser `
  --win-menu `
  --win-shortcut `
  --win-per-user-install

Write-Host "Installer created in $outDir"
