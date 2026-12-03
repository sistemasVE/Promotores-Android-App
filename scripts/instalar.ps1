# Instala la app en el telefono conectado por cable y la deja compilada.
#
# Por que: fuera de Play el telefono instala la app sin compilar y la
# interpreta hasta que la compila solo, de noche, cargando y sin uso. En el
# ZTE Z2353 eso es ~720 ms de arranque contra ~470 ms, y el doble de cuadros
# con tiron. Este script hace esa compilacion en el momento, con el perfil
# base que trae el APK.
#
# Uso (desde la raiz del repo, con el telefono conectado y la depuracion USB):
#   .\scripts\instalar.ps1                   # el APK de release ya compilado
#   .\scripts\instalar.ps1 -Apk ruta\al.apk  # otro APK
#   .\scripts\instalar.ps1 -Dispositivo SERIE  # si hay varios conectados
#   .\scripts\instalar.ps1 -Reinstalar       # si el telefono trae la app con
#                                            # otra firma (borra sus datos)
param(
    [string]$Apk = "app\build\outputs\apk\release\app-release.apk",
    [string]$Dispositivo = "",
    [switch]$Reinstalar
)

$ErrorActionPreference = "Stop"
$paquete = "mx.valeexpress.promotores"
$adb = @()
if ($Dispositivo) { $adb = @("-s", $Dispositivo) }

if (-not (Test-Path $Apk)) {
    Write-Error "No existe $Apk. Compila antes con: .\gradlew.bat assembleRelease"
}

if ($Reinstalar) {
    Write-Host "Desinstalando la version anterior (se borran sus datos)..."
    & adb @adb uninstall $paquete | Out-Null
}

Write-Host "Instalando $Apk..."
# adb escribe el fallo en stderr; con "Stop" PowerShell cortaria ahi, antes
# de poder explicar que paso.
$ErrorActionPreference = "Continue"
$salida = & adb @adb install -r $Apk 2>&1 | Out-String
$ErrorActionPreference = "Stop"
Write-Host $salida.Trim()
if ($salida -match "INSTALL_FAILED_UPDATE_INCOMPATIBLE") {
    Write-Error ("El telefono tiene la app firmada con otra clave (por ejemplo, una de prueba " +
        "con la de debug). Android no deja actualizarla: vuelve a correr con -Reinstalar, " +
        "que la desinstala primero y borra sus datos.")
}
if ($LASTEXITCODE -ne 0 -or $salida -notmatch "Success") { Write-Error "adb install fallo." }

# Un primer arranque para que profileinstaller deje el perfil base en su
# sitio; la compilacion de abajo lo usa.
Write-Host "Primer arranque (instala el perfil base)..."
& adb @adb shell am start -W -n "$paquete/.MainActivity" | Out-Null
Start-Sleep -Seconds 8
& adb @adb shell am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE `
    "$paquete/androidx.profileinstaller.ProfileInstallReceiver" | Out-Null
& adb @adb shell am force-stop $paquete

Write-Host "Compilando con el perfil (tarda unos segundos)..."
& adb @adb shell cmd package compile -m speed-profile -f $paquete
if ($LASTEXITCODE -ne 0) { Write-Error "La compilacion fallo (codigo $LASTEXITCODE)." }

$estado = & adb @adb shell dumpsys package dexopt | Select-String -Context 0,2 "\[$paquete\]" |
    ForEach-Object { $_.Context.PostContext } | Select-String "status="
Write-Host "Listo: $estado"
