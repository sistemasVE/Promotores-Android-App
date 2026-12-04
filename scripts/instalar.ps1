# Instala la app en los telefonos conectados por cable y la deja compilada.
#
# Por que: fuera de Play el telefono instala la app sin compilar y la
# interpreta hasta que la compila solo, de noche, cargando y sin uso. En el
# ZTE Z2353 eso es ~720 ms de arranque contra ~470 ms, y el doble de cuadros
# con tiron. Este script hace esa compilacion en el momento, con el perfil
# base que trae el APK.
#
# Uso (desde la raiz del repo, telefonos con la depuracion USB activada):
#   .\scripts\instalar.ps1                     # todos los telefonos conectados
#   .\scripts\instalar.ps1 -Dispositivo SERIE  # solo uno (ver: adb devices)
#   .\scripts\instalar.ps1 -Apk ruta\al.apk    # otro APK; el paquete sale del nombre
#   .\scripts\instalar.ps1 -Apk app\build\outputs\apk\pruebas\app-pruebas.apk
#                                              # la de pruebas (staging), que convive
#                                              # con la de produccion
#   .\scripts\instalar.ps1 -Apk x.apk -Paquete mx.valeexpress.promotores.pruebas
#                                              # si el nombre del APK no lo dice
#   .\scripts\instalar.ps1 -Reinstalar         # si el telefono trae la app con
#                                              # otra firma (borra sus datos)
param(
    [string]$Apk = "app\build\outputs\apk\release\app-release.apk",
    [string]$Dispositivo = "",
    [string]$Paquete = "",
    [switch]$Reinstalar
)

$ErrorActionPreference = "Stop"

# El id de la app cambia con la variante (la de pruebas es
# "mx.valeexpress.promotores.pruebas"); la clase de la Activity no. El id sale
# del nombre que Gradle le pone al APK (app-pruebas*.apk) salvo que se pase
# -Paquete.
$actividad = "mx.valeexpress.promotores.MainActivity"
if ($Paquete) {
    $paquete = $Paquete
} elseif ((Split-Path $Apk -Leaf) -like "*pruebas*") {
    $paquete = "mx.valeexpress.promotores.pruebas"
} else {
    $paquete = "mx.valeexpress.promotores"
}
Write-Host "Paquete: $paquete"

if (-not (Test-Path $Apk)) {
    Write-Error "No existe $Apk. Compila antes con: .\gradlew.bat assembleRelease"
}

# Los telefonos listos. "unauthorized" es uno que no acepto la huella de esta
# PC: se avisa para que alguien toque "Permitir" en la pantalla.
$lineas = & adb devices | Select-Object -Skip 1 | Where-Object { $_.Trim() }
$listos = @($lineas | Where-Object { $_ -match "\tdevice$" } | ForEach-Object { ($_ -split "\t")[0] })
$sinPermiso = @($lineas | Where-Object { $_ -match "\tunauthorized$" } | ForEach-Object { ($_ -split "\t")[0] })
foreach ($s in $sinPermiso) {
    Write-Warning "$s no ha autorizado esta PC: en el telefono toca 'Permitir' en el aviso de depuracion USB."
}
if ($Dispositivo) { $listos = @($listos | Where-Object { $_ -eq $Dispositivo }) }
if ($listos.Count -eq 0) {
    Write-Error "No hay telefonos listos. Revisa el cable y que la depuracion USB este activada."
}

function Instalar-EnTelefono([string]$serie) {
    $adb = @("-s", $serie)
    $modelo = (& adb @adb shell getprop ro.product.model).Trim()
    Write-Host ""
    Write-Host "== $modelo ($serie)"

    if ($Reinstalar) {
        Write-Host "Desinstalando la version anterior (se borran sus datos)..."
        & adb @adb uninstall $paquete | Out-Null
    }

    Write-Host "Instalando $Apk..."
    # adb escribe el fallo en stderr; con "Stop" PowerShell cortaria ahi,
    # antes de poder explicar que paso.
    $ErrorActionPreference = "Continue"
    $salida = & adb @adb install -r $Apk 2>&1 | Out-String
    $ErrorActionPreference = "Stop"
    if ($salida -match "INSTALL_FAILED_UPDATE_INCOMPATIBLE") {
        return "FIRMA DISTINTA: trae la app firmada con otra clave. Vuelve a correr con -Reinstalar -Dispositivo $serie (borra sus datos)."
    }
    if ($salida -notmatch "Success") { return "FALLO la instalacion: $($salida.Trim())" }

    # Un primer arranque para que profileinstaller deje el perfil base en su
    # sitio; la compilacion de abajo lo usa.
    Write-Host "Primer arranque (instala el perfil base)..."
    & adb @adb shell am start -W -n "$paquete/$actividad" | Out-Null
    Start-Sleep -Seconds 8
    & adb @adb shell am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE `
        "$paquete/androidx.profileinstaller.ProfileInstallReceiver" | Out-Null
    & adb @adb shell am force-stop $paquete

    Write-Host "Compilando con el perfil (tarda unos segundos)..."
    & adb @adb shell cmd package compile -m speed-profile -f $paquete | Out-Null

    $version = (& adb @adb shell dumpsys package $paquete | Select-String "versionName=" | Select-Object -First 1).Line.Trim()
    $estado = (& adb @adb shell dumpsys package dexopt | Select-String -Context 0,2 "\[$paquete\]" |
        ForEach-Object { $_.Context.PostContext } | Select-String "status=" | Select-Object -First 1).Line.Trim()
    return "OK $version $estado"
}

$resultados = foreach ($serie in $listos) {
    [pscustomobject]@{ Telefono = $serie; Resultado = (Instalar-EnTelefono $serie) }
}

Write-Host ""
$resultados | Format-Table -AutoSize -Wrap | Out-String -Width 160 | Write-Host
# Salida explicita: si no, PowerShell devuelve el codigo del ultimo adb
# (255 en el ZTE aunque todo saliera bien).
if ($resultados | Where-Object { $_.Resultado -notlike "OK*" }) { exit 1 }
exit 0
