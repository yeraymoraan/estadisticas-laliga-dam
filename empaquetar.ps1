# LaLiga Stats · Crea el ejecutable para Windows con jpackage (viene con el JDK 21).
#
# Resultado: target\dist\LaLigaStats\LaLigaStats.exe y target\dist\LaLigaStats.zip para entregarlo.
# La carpeta lleva su propio Java dentro, así que el ordenador donde se use no necesita tener Java instalado.
# Se hace una "imagen de aplicación" (carpeta) y no un instalador .exe porque el instalador necesita
# el programa WiX Toolset, que no viene con el JDK.
#
# Uso, desde la carpeta del proyecto:   powershell -ExecutionPolicy Bypass -File empaquetar.ps1

$ErrorActionPreference = "Stop"

$version = "1.0.0"
# Se busca jpackage en JAVA_HOME y, si no está definida, en la carpeta donde se instala el JDK 21 por defecto
$jpackage = "C:\Program Files\Java\jdk-21\bin\jpackage.exe"
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\jpackage.exe"))) {
    $jpackage = Join-Path $env:JAVA_HOME "bin\jpackage.exe"
}
if (-not (Test-Path $jpackage)) {
    throw "No se encuentra jpackage.exe. Define JAVA_HOME con la carpeta del JDK 21."
}

$entrada = "target\paquete"
$destino = "target\dist"
$carpetaApp = Join-Path $destino "LaLigaStats"

# 1. Compilar, pasar las pruebas y crear el JAR del programa (target\laliga-dam-*.jar)
Write-Host "1/4 Compilando y pasando las pruebas..."
& .\mvnw.cmd -q clean package
if ($LASTEXITCODE -ne 0) { throw "Han fallado la compilación o las pruebas" }

# 2. Copiar el JAR y todas las librerías que necesita (JavaFX, MySQL, Commons CSV, org.json) a una carpeta
Write-Host "2/4 Reuniendo las librerías..."
New-Item -ItemType Directory -Force $entrada | Out-Null
& .\mvnw.cmd -q dependency:copy-dependencies -DincludeScope=runtime "-DoutputDirectory=$entrada"
if ($LASTEXITCODE -ne 0) { throw "No se han podido copiar las librerías" }
$jar = Get-ChildItem "target" -Filter "laliga-dam-*.jar" | Select-Object -First 1
Copy-Item $jar.FullName $entrada

# 3. jpackage crea la carpeta con LaLigaStats.exe y un Java propio (runtime)
Write-Host "3/4 Creando el ejecutable con jpackage..."
if (Test-Path $carpetaApp) { Remove-Item -Recurse -Force $carpetaApp }
& $jpackage --type app-image `
    --name LaLigaStats `
    --app-version $version `
    --vendor "Yeray Morán Martín" `
    --description "Estadísticas y predicciones de LaLiga (TFC DAM)" `
    --input $entrada `
    --main-jar $jar.Name `
    --main-class es.fraydiegotadeo.laliga.Launcher `
    --java-options "-Dfile.encoding=UTF-8" `
    --dest $destino
if ($LASTEXITCODE -ne 0) { throw "jpackage ha fallado" }

# 4. Añadir lo que necesita quien lo instala y comprimirlo todo en un ZIP
Write-Host "4/4 Preparando el ZIP..."
Copy-Item "laliga.properties.example" $carpetaApp
Copy-Item "sql\schema.sql" $carpetaApp
# Las sentencias del usuario de la aplicación, para abrirlas en Workbench en vez de escribirlas a mano (prueba beta)
Copy-Item "sql\crear_usuario.sql" $carpetaApp
$zip = Join-Path $destino "LaLigaStats.zip"
if (Test-Path $zip) { Remove-Item -Force $zip }
Compress-Archive -Path $carpetaApp -DestinationPath $zip

$tamano = [math]::Round((Get-Item $zip).Length / 1MB, 1)
Write-Host "Listo: $carpetaApp\LaLigaStats.exe y $zip ($tamano MB)"
