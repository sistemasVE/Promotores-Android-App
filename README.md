# Promotores Android App

CRM en Android para los promotores de ValeExpress. Sirve para una sola cosa:
llevar a un prospecto desde el primer mensaje de WhatsApp hasta que es
distribuidor y levanta su primer pedido.

El expediente son dos documentos: la INE por el frente y por el reverso. Nada
de solicitudes ni de buró, que eso es otro negocio.

## Qué hay en el repo

| Carpeta | Qué contiene |
|---|---|
| `DESIGN.md` | El sistema de diseño. Manda sobre cualquier decisión visual |
| `design/` | Generador de la paleta, tokens y capturas de las 26 pantallas |
| `app/` | La app: Compose, Material 3 Expressive, un solo módulo |

## Compilar

```bash
./gradlew assembleRelease         # el APK que se prueba en un telefono
./gradlew testDebugUnitTest       # las pruebas del dominio
./gradlew connectedDebugAndroidTest  # el recorrido, en un telefono conectado
./gradlew lintDebug               # el lint de Android
```

**Para probar en un telefono, usa el APK de release.** El de debug arranca en
3766 ms y pesa 20 MB; el de release arranca en 580 ms y pesa 2,2 MB, medido en
un Android 13 de gama media. La diferencia es R8 y la ausencia de la
instrumentacion de depuracion, no el codigo.

### Variantes y backend

La app habla con la API de ValeExpress (la misma del portal web de
promotores). El servidor lo decide la variante al compilar, no la app:

| Variante | Servidor | Id de la app | Nombre bajo el icono |
|---|---|---|---|
| `debug` | staging (`api.staging.valeexpress.mx`) | `mx.valeexpress.promotores` | Promotores VE |
| `pruebas` | staging | `mx.valeexpress.promotores.pruebas` | Promotores VE pruebas |
| `release` | **produccion** (`api.valeexpress.mx`) | `mx.valeexpress.promotores` | Promotores VE |

`pruebas` es un release de verdad (R8, perfil base, firmado igual que
release) contra staging, y convive en el telefono con la de produccion. Es
la que se reparte para probar:

```powershell
.\gradlew.bat assemblePruebas
.\scripts\instalar.ps1 -Apk app\build\outputs\apk\pruebas\app-pruebas.apk
```

El script saca el paquete del nombre del APK; con otro nombre se le pasa
`-Paquete mx.valeexpress.promotores.pruebas`.

Se entra con la cuenta de ValeExpress (correo y contrasena, y el codigo de
6 digitos si la cuenta tiene 2FA). Entran los roles que ven Promotoria en el
portal. El token dura un dia y no se renueva: al vencer, la app regresa al
login sola. La sesion vive en DataStore; la contrasena no se guarda.

Las pruebas de recorrido y las vistas previas no usan la red: montan la app
con `RepositorioEnMemoria` (los datos de Figma) y sin login.

#### Lo que el backend todavia no tiene para el promotor

La app no lo inventa: lo oculta o lo deja como esta.

- **Plantillas de respuesta rapida.** La fila de plantillas de la
  conversacion no aparece.
- **Notas del prospecto.** El bloque de notas de la ficha no aparece.
- **Aviso de mensajes nuevos** (no hay socket para el promotor). Las listas
  se piden al entrar y al tirar hacia abajo; la conversacion abierta se
  vuelve a pedir cada 15 s. Por lo mismo se quito el interruptor de avisos de
  la cuenta.
- **Telefono de WhatsApp vinculado.** La cuenta muestra el telefono y el
  correo de `/api/usuario/me`, no un WhatsApp vinculado.
- **Plantillas oficiales de WhatsApp.** Con la ventana de 24 h cerrada no se
  puede escribir desde la app; se explica en la conversacion.
- **Primer pedido.** El quinto paso del embudo es "expediente aprobado".
- **Folio y fecha del buro** en la lista de prospectos: la ficha dice
  Aprobado o Rechazado sin ellos.

Y lo que falta conectar del lado de la app (fase 2): la consulta de buro y la
subida de la INE. El flujo de buro sigue siendo la simulacion del diseno.

### Firma del release

El APK que se reparte a los promotores se firma con la clave de publicacion
(alias `promotores`, RSA 4096, creada el 2026-12-03, SHA-256 del certificado
`04:09:D8:B7:…:C6:A7:EE`). **No esta en el repo.** Gradle la toma de las
propiedades del usuario, en `~/.gradle/gradle.properties`:

```properties
promotores.firma.archivo=C:/ruta/a/promotores-release.jks
promotores.firma.alias=promotores
promotores.firma.clave=...
```

Sin esas propiedades el release sale firmado con la clave de debug: sirve
para compilar y medir, **no para repartir**, porque Android no deja actualizar
una app con otra firma. Si se pierde el `.jks` o su clave, no hay forma de
actualizar la app ya instalada: hay que desinstalarla en cada telefono. Por
eso el `.jks` y la clave viven respaldados fuera del repo.

Un telefono que trae una version de prueba firmada con la de debug necesita
`.\scripts\instalar.ps1 -Reinstalar` una vez (borra los datos de la app).

### Quien hace que

Somos dos programando. Para que la clave no estorbe:

- **Desarrollo, pruebas y PRs: cualquiera, sin la clave.** Cada PC compila y
  prueba con su propia clave de debug. El aviso `Sin promotores.firma.*` es
  solo informativo; no hay que configurar nada.
- **Repartir la app a los telefonos de los promotores: solo la PC de Hiram**,
  que tiene la clave de publicacion. Desde `main` actualizado:

  ```powershell
  git pull
  .\gradlew.bat assembleRelease
  .\scripts\instalar.ps1      # todos los telefonos conectados a la vez
  ```

  Nadie mas compila el APK que se reparte. Una version para promotores
  firmada con otra clave no se podria actualizar despues.
- **Telefono de pruebas compartido:** cada PC firma con una clave de debug
  distinta, asi que Android rechaza la version del otro
  (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Se instala con
  `.\scripts\instalar.ps1 -Reinstalar` (o `-Apk` con la ruta del APK de debug),
  que desinstala primero. Hoy la app no guarda datos en el telefono, asi que no
  se pierde nada. Lo mas comodo es que cada quien pruebe en su telefono.
- **Pruebas de recorrido en un telefono con la version de publicacion:**
  `connectedDebugAndroidTest` instala el APK de debug y Android lo rechaza
  por firma. Antes: `adb uninstall mx.valeexpress.promotores`; despues,
  `.\scripts\instalar.ps1` para dejar otra vez la de publicacion.
- **Telefonos en el MDM (los S21):** tienen bloqueado el modo desarrollador,
  asi que no se instala por cable: se sube el APK de release al MDM como app
  empresarial y se distribuye al dispositivo (no al grupo, si es una prueba).
- **Si la PC de Hiram no esta disponible:** la clave esta respaldada fuera de
  ella. Quien vaya a repartir pone el `.jks` fuera del repo y agrega las tres
  propiedades de arriba a su `~/.gradle/gradle.properties`.

### Instalar por cable o por MDM: compilar despues

Fuera de Play el telefono instala la app **sin compilar** y la interpreta hasta
que la compila solo, de noche, cargando y sin uso. En el ZTE Z2353 (Android 13,
4 GB) eso se nota: medido el 3-dic-2026 con el mismo APK,

| | Recien instalada | Compilada con el perfil |
|---|---|---|
| Arranque en frio | ~720 ms | ~470 ms |
| Cuadros con tiron | ~10 % | ~5 % |

Para no esperar a la noche, instala con el script, que instala, deja el perfil
base y compila:

```powershell
.\scripts\instalar.ps1
```

O a mano:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell cmd package compile -m speed-profile -f mx.valeexpress.promotores
```

La RAM no es el problema: la app ocupa ~32 MB (PSS) despues de recorrer las
cuatro pestanas.

### Perfil base

`app/src/release/generated/baselineProfiles/` es la lista de metodos que ART
compila por adelantado; `profileinstaller` la instala en el primer arranque.
Con ella, ya compilada, los cuadros con tiron bajan a la mitad frente al APK sin
perfil propio (9,5 % contra 4,8 % en el Z2353). Lo genera el modulo
`:baselineprofile` recorriendo la app en un telefono conectado:

```bash
./gradlew :app:generateReleaseBaselineProfile
```

Si el plugin no logra instalar el APK de prueba (en el ZTE falla con
`DELETE_FAILED_INTERNAL_ERROR`), se instala y se corre a mano:

```bash
./gradlew :baselineprofile:assembleNonMinifiedRelease
adb install -r -t app/build/outputs/apk/nonMinifiedRelease/app-nonMinifiedRelease.apk
adb install -r -t baselineprofile/build/outputs/apk/nonMinifiedRelease/baselineprofile-nonMinifiedRelease.apk
adb shell am instrument -w -e class mx.valeexpress.promotores.baselineprofile.GeneradorDePerfil \
  -e androidx.benchmark.enabledRules BaselineProfile \
  mx.valeexpress.promotores.baselineprofile/androidx.test.runner.AndroidJUnitRunner
# y se baja Android/media/mx.valeexpress.promotores.baselineprofile/GeneradorDePerfil_generar-startup-prof.txt
# como baseline-prof.txt y startup-prof.txt en esa carpeta
```

Regenerarlo cuando cambien las pantallas.

La app arranca en el login. Sin credenciales, el recorrido perfila solo el
arranque y el login. Para que entre y recorra las cuatro pestanas, se le pasa
una cuenta por argumentos de instrumentacion (nunca en el codigo), igual que
en Coordinadores: `-e usuario correo@... -e contrasenia ...` con
`am instrument`, o `-Pandroid.testInstrumentationRunnerArguments.usuario=...`
con Gradle. Una cuenta con 2FA no pasa del login. Ojo: la variante `release`
habla con **produccion**; con credenciales, mejor una cuenta de prueba en la
variante `pruebas` (`assembleNonMinifiedPruebas`, staging).

Necesita JDK 21 y la plataforma 37.2 del SDK de Android. El wrapper baja
Gradle 9.9.3 solo.

Las versiones de AGP, Kotlin y Compose están fijadas en
`gradle/libs.versions.toml`, todas estables y comprobadas contra los
metadatos de Maven. Ninguna alpha.

## Cómo está ordenado el código

```
mx.valeexpress.promotores
├── MainActivity.kt      la única Activity
├── Dependencias.kt      sesion, red y repositorios, armados a mano (sin Hilt)
├── datos/               modelo de dominio y repositorio
│   ├── red/             Retrofit/OkHttp: token, 401, errores tipados
│   ├── remoto/          la API, sus DTO y los mapeadores a los modelos
│   └── sesion/          el token en DataStore
└── ui/
    ├── theme/           color y tema, generados desde la paleta
    ├── componentes/     avatar, chip de estado, pipeline, píldora
    ├── navegacion/      destinos y rutas
    ├── acceso/          login y codigo de 2FA
    └── pantallas/       una pantalla por archivo
```

`RepositorioCrm` es una interfaz con dos implementaciones: `RepositorioRemoto`
(la API) y `RepositorioEnMemoria` (los datos de Figma, para vistas previas y
pruebas de recorrido). Las pantallas no saben cual les toco. El paso del
embudo sale del estado de la solicitud en una sola funcion,
`datos/EmbudoDelBackend.kt`, con su tabla y su fuente en el comentario.

## El diseño vive en Figma

[CRM Promotoria VE](https://www.figma.com/design/pvZLKGpGNRwKu18w8z9gqk/CRM-Promotoria-VE),
página `ValeExpress Promotores`. Ahí están las 26 pantallas, los 55 tokens de
color con sus modos claro y oscuro, las 17 medidas y los 48 iconos.

Las capturas de `design/capturas/` son un espejo de ese archivo, no la fuente.
Cuando algo no cuadre, manda Figma.

## Regenerar la paleta

```bash
cd design
npm install
node generar-paleta.mjs
```

Una sola ejecución escribe los tres destinos: `palette.json`, `tokens.json` y
`app/src/main/java/mx/valeexpress/promotores/ui/theme/Color.kt`. El script
comprueba 40 pares de contraste contra su umbral real (4.5 para texto, 3 para
bordes y acentos) y falla si alguno no pasa.

## Antes de tocar nada

Lee `DESIGN.md`. Sus seis reglas se aplican también a un parche de una línea:
un `Color(0xFF...)` suelto en una pantalla es un bug, igual que un padding
escrito a mano en vez de salir de la colección `Medida`.
