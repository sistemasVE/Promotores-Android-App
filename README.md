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
instrumentacion de depuracion, no el codigo. El release se firma con la clave
de debug mientras no haya clave de publicacion.

Necesita JDK 21 y la plataforma 37.2 del SDK de Android. El wrapper baja
Gradle 9.9.3 solo.

Las versiones de AGP, Kotlin y Compose están fijadas en
`gradle/libs.versions.toml`, todas estables y comprobadas contra los
metadatos de Maven. Ninguna alpha.

## Cómo está ordenado el código

```
mx.valeexpress.promotores
├── MainActivity.kt      la única Activity
├── datos/               modelo de dominio y repositorio
└── ui/
    ├── theme/           color y tema, generados desde la paleta
    ├── componentes/     avatar, chip de estado, pipeline, píldora
    ├── navegacion/      destinos y rutas
    └── pantallas/       una pantalla por archivo
```

El repositorio es una interfaz desde el primer día aunque solo haya una
implementación en memoria: cuando llegue el backend, las pantallas no se
enteran.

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
