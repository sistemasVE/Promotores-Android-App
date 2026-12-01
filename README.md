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
| `design/` | Generador de la paleta, tokens y capturas de las 18 pantallas |
| `app/` | Tema de Compose generado desde la paleta |

Todavía no hay proyecto Gradle. Lo que existe de código es el tema:
`Color.kt` y `Theme.kt`, generados, nunca compilados.

## El diseño vive en Figma

[CRM Promotoria VE](https://www.figma.com/design/pvZLKGpGNRwKu18w8z9gqk/CRM-Promotoria-VE),
página `ValeExpress Promotores`. Ahí están las 18 pantallas, los 55 tokens de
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
