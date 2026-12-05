# Sistema de diseño: ValeExpress Promotores

Este archivo manda sobre cualquier decisión visual de la app. Si una pantalla
nueva contradice algo de aquí, se cambia la pantalla, o se cambia este archivo
primero y se dice por qué.

**Base técnica.** Material 3 Expressive, la versión vigente de Material Design.
En código: `androidx.compose.material3:material3:1.5.0` (estable desde el 18 de
noviembre de 2026), que promovió a estables las APIs expresivas de theming,
componentes y movimiento. En diseño: la librería M3 de Figma con los tokens de
`design/tokens.json`.

---

## 1. Las seis reglas

Valen para cada pantalla, cada componente y cada parche de una línea.

1. **Ningún color literal fuera del tema.** Todo sale de `MaterialTheme.colorScheme`
   o de `LocalEstadoColors`. Un `Color(0xFF...)` dentro de una pantalla es un bug.
2. **Ningún tamaño de texto literal.** Todo sale de `MaterialTheme.typography`.
3. **Ningún componente propio que ya exista en M3.** Antes de escribir uno,
   busca en el catálogo. La lista de los que usamos está en la sección 4.
4. **Todo lo tocable mide 48dp o más**, aunque el ícono dibujado sea de 24dp.
5. **El color nunca es la única señal.** Cada estado trae texto, y cuando hace
   falta, ícono. Un promotor daltónico y un promotor bajo el sol leen lo mismo.
6. **Toda pantalla define sus cuatro estados**: con datos, vacía, cargando y con
   error. Una pantalla sin los cuatro no está terminada.

---

## 2. Para quién se diseña

El usuario es un promotor de ValeExpress en campo, y lo que persigue es un
**prospecto a distribuidor**: alguien que va a vender el producto, no alguien
que pide un crédito. No hay catálogo de productos ni tipos de solicitud que
elegir, porque el CRM maneja un solo tipo de prospecto. De ahí salen las
decisiones, no de un gusto estético:

| Realidad de uso | Lo que obliga en el diseño |
|---|---|
| Teléfono al sol, pantalla sucia | Contraste alto, nada de texto gris claro sobre fondo claro |
| Una mano, caminando | Acciones principales en la mitad inferior, objetivos de 48dp |
| Datos móviles intermitentes | Estado de envío visible en cada mensaje, y la app funciona con lo que ya descargó |
| Trabaja entre 20 y 60 conversaciones al día | La lista se escanea en segundos, nada compite por atención |
| Cobra por expediente cerrado | Lo primero que se ve en cada pantalla es qué falta para cerrar |

Consecuencia que atraviesa todo: **la pregunta que la app responde en cada
pantalla es "¿qué me toca hacer ahora?"**, no "¿qué información hay?".

---

## 3. Fundaciones

### 3.1 Color

**La paleta de marca.** Siete colores, y todo lo demás sale de ellos.

| Nombre | HEX | Dónde vive |
|---|---|---|
| Blanco Alabastro | `#FAF8F5` | `surface`: el fondo de toda la app, cálido en vez de blanco clínico |
| Gris Piedra Cálido | `#F0EDE8` | `surfaceContainer`: tarjetas y barra de navegación |
| Azul Petróleo Profundo | `#132A3A` | `primary`: botón flotante, enviar, contadores, y el texto sobre los verdes |
| Verde Salvia Apagado | `#E3EFEA` | `primaryContainer`: avatares, botones tonales, burbuja saliente, filtro activo |
| Terracota / Coral | `#E85D4A` | El ícono de error, y `error` en modo oscuro |
| Ámbar Dorado | `#F2A93B` | El estado "me toca a mí" y la franja de sin conexión |
| Esmeralda Vivo | `#1B9C6E` | El avance del expediente y lo que ya cerró a favor |

**Generación.** `material-color-utilities` construye una paleta tonal por cada
color y de ahí salen los 48 roles que Material necesita, para claro y oscuro.
Después, cada color de marca se coloca tal cual en el rol donde se ve. Los
neutros toman el matiz cálido del alabastro, que es lo que hace que el fondo se
sienta papel y no pantalla.

Valores derivados que conviene conocer:

| Rol | Claro | Oscuro |
|---|---|---|
| primary | `#132a3a` | `#b1d0ea` |
| onPrimary | `#faf8f5` | `#132a3a` |
| primaryContainer | `#e3efea` | `#2c4a60` |
| surface | `#faf8f5` | `#111410` |
| onSurface | `#191d18` | `#e1e3dc` |
| surfaceContainer | `#f0ede8` | `#1d211c` |
| outline | `#71796f` | `#8a9388` |
| error | `#b33728` | `#e85d4a` |

Los 48 roles de ambos modos están en `design/palette.json` y compilados en
`ui/theme/Color.kt`.

**Los tres acentos.** `acento/esmeralda`, `acento/ambar` y `acento/terracota`
guardan los colores vivos sin diluir. Se usan en trazos, íconos y superficies
grandes, nunca debajo de texto pequeño: a ese tamaño ninguno sostiene 4.5:1.
Cuando un estado necesita llevar texto, usa su contenedor claro.

**Sin color dinámico.** Material You tomaría el color del fondo de pantalla del
promotor. Se descarta por dos razones: la app deja de reconocerse entre las
veinte que trae abiertas, y los colores de estado dejarían de significar lo
mismo en dos teléfonos distintos.

**Contraste.** El generador revisa 40 pares en cada ejecución, cada uno contra
el umbral que le toca: 4.5:1 para texto, 3:1 para bordes y para los acentos que
solo tienen que distinguirse de su fondo. Hoy pasan los 40.

#### Los estados del expediente

El diseño actual pinta las seis etapas del embudo con seis colores. Eso
convierte la lista de chats en un semáforo y obliga a memorizar una leyenda.
La regla nueva: **el color dice de quién depende la siguiente acción, y el
número dice en qué paso va.**

| Situación | Color | Ejemplo de etapa |
|---|---|---|
| Espera algo del promotor | `LocalEstadoColors.accion` (ámbar `#ffddb5`) | Nuevo, Contrato en revisión |
| Espera a un tercero | `secondaryContainer` (piedra) | Esperando buró |
| Cerró a favor | `LocalEstadoColors.completo` (esmeralda `#b2f0cf`) | Con primer pedido |
| Cerrado sin avance | `surfaceContainerHighest` con texto `onSurfaceVariant` | Sin prospecto |

Cuatro colores en vez de seis, y el ámbar deja de ser decorativo: significa "te
toca a ti". El avance (2 de 5) se comunica con el indicador de progreso y el
número del paso.

### 3.2 Tipografía

La escala de M3 Expressive, sin cambios: 15 estilos base más 15 variantes
`Emphasized` que Compose ya trae. Familia: la del sistema, Roboto.

| Uso | Estilo |
|---|---|
| Título de pantalla | `headlineSmall` |
| Título de barra superior | `titleLarge` |
| Nombre en una fila de lista | `titleMedium` |
| Texto de lectura, mensajes | `bodyLarge` |
| Apoyo, previews, marcas de tiempo | `bodyMedium` |
| Botones, pestañas, chips | `labelLarge` |
| Texto de navegación inferior | `labelMedium` |

Los estilos `Emphasized` entran en un solo sitio: cuando un dato cambia y hay
que notarlo (el saldo de documentos que faltan, el resultado de la consulta).
No se usan para decorar.

**Nada de 11sp ni de gris claro para texto que importa.** El mínimo de contenido
real es `bodyMedium` (14sp). `labelSmall` queda para contadores y badges.

### 3.3 Forma

La escala de M3 Expressive, ocho tamaños, verificados en el fuente de androidx:

| Token | dp | Dónde |
|---|---|---|
| extraSmall | 4 | Badges, indicadores |
| small | 8 | Chips de filtro apretados |
| medium | 12 | Campos de texto, celdas |
| large | 16 | Tarjetas, hojas internas |
| largeIncreased | 20 | Tarjetas destacadas |
| extraLarge | 28 | Barra de búsqueda, burbujas, diálogos |
| extraLargeIncreased | 32 | Hoja modal |
| extraExtraLarge | 48 | Contenedores de pantalla completa |

Dos usos expresivos permitidos, y solo dos:

- **El FAB y los botones de selección cambian de forma al pulsarse**, que es el
  comportamiento por defecto de `ToggleButton` y de los chips con shape morphing
  en 1.5.0. Se deja activo, no se desactiva.
- **El avatar del contacto puede usar una forma de `MaterialShapes`** en la ficha
  del prospecto. Un sitio, no doce. Esa API sigue siendo experimental, así que
  la ficha funciona igual si se retira.

Todo lo demás es rectángulo redondeado. Nada de formas de galleta en listas.

### 3.4 Movimiento

`MotionScheme.expressive()` para toda la app, declarado una vez en
`PromotoresTheme`. Los componentes de M3 ya lo consumen; no se animan a mano.

Cuando haga falta animar algo propio, se toma el spec del tema en vez de
inventar duraciones:

| Qué se mueve | Spec |
|---|---|
| Posición, tamaño, forma | `MaterialTheme.motionScheme.defaultSpatialSpec()` |
| Entradas rápidas, pulsaciones | `fastSpatialSpec()` |
| Transiciones de pantalla completa | `defaultEffectsSpec()` (ver abajo) |
| Color, opacidad | `defaultEffectsSpec()` o `fastEffectsSpec()` |

Las transiciones de pantalla viven en `ui/navegacion/Transiciones.kt` y las
usa el `NavHost`; ninguna pantalla define las suyas:

- Entre pestañas de la píldora: fundido con `fastEffectsSpec()`.
- Al abrir una ficha o una conversación: entra desde la derecha recorriendo un
  décimo del ancho, con fundido; al volver, al revés.
- Van con specs de efectos y no espaciales: los espaciales de `expressive()`
  rebotan, y una pantalla entera que se pasa y regresa deja ver el hueco de
  atrás. `slowSpatialSpec()` además tarda: medido en el ZTE, la navegación se
  sentía lenta (ver el PR de animaciones).
- Sin transiciones propias el `NavHost` usa un fundido de 700 ms. No quitarlas.

Reglas:

1. Ninguna duración literal en milisegundos dentro de una pantalla.
2. El movimiento comunica origen y destino. Un elemento que aparece de la nada
   en el centro no explica de dónde vino.
3. Predictive back activo. La transición de salida la define el sistema.
4. Nada se mueve más de una vez por interacción.

### 3.5 Espacio y tacto

Rejilla de 4dp. Los valores que se usan: 4, 8, 12, 16, 24, 32.

- Margen lateral de pantalla: 16dp.
- Separación entre bloques de una pantalla: 24dp.
- Separación dentro de un bloque: 8dp o 12dp.
- Altura mínima de fila tocable: 56dp. Objetivo táctil mínimo: 48x48dp.
- Edge to edge obligatorio: el contenido va bajo las barras del sistema y se
  protege con los insets, sin colores de barra fijos.

### 3.6 Iconos

Material Symbols, estilo Rounded, peso 400, relleno solo para el elemento
seleccionado de la navegación. Tamaño 24dp dentro de un objetivo de 48dp.

Cada ícono que no es decorativo lleva `contentDescription`. Los que acompañan a
una etiqueta visible lo llevan en `null`, para que el lector de pantalla no diga
el nombre dos veces.

---

## 4. Componentes

### Se usan estos

| Papel en la app | Componente M3 |
|---|---|
| Barra superior con búsqueda | `AppBarWithSearch` (experimental en 1.5.0) o `SearchBar` sobre `TopAppBar` |
| Barra superior de detalle | `TopAppBar`, y `MediumFlexibleTopAppBar` cuando el título necesita dos líneas |
| Navegación principal | Píldora flotante sobre `HorizontalFloatingToolbar` en teléfono, `ModalWideNavigationRail` desde ancho medio |
| Acción principal flotante | `FloatingActionButton`, o `FloatingActionButtonMenu` cuando sean varias |
| Acciones contextuales sobre una lista | `HorizontalFloatingToolbar` |
| Filtros | `FilterChip` con shape morphing |
| Selección de una opción entre pocas | `ToggleButton` dentro de `ButtonGroup` |
| Filas de conversación y de prospecto | `ListItem` |
| Avance del expediente | `LinearWavyProgressIndicator` |
| Carga de pantalla | `ContainedLoadingIndicator` (experimental) o `CircularProgressIndicator` |
| Recarga manual | `PullToRefreshBox` |
| Confirmaciones destructivas | `AlertDialog` |
| Formularios largos y acciones secundarias | `ModalBottomSheet` |
| Aviso de lo que acaba de pasar | `Snackbar` |

### No se usan

- Componentes propios que dupliquen uno de arriba.
- Tarjeta dentro de tarjeta. Si hay que agrupar dentro de una tarjeta, se usa
  separación y tipografía.
- Sombras para jerarquía. En M3 la jerarquía la da el nivel de superficie
  (`surfaceContainerLow` a `surfaceContainerHighest`). La elevación queda para
  lo que de verdad flota: FAB, hojas y menús.
- Emojis como íconos.
- Mayúsculas espaciadas ni etiquetas tipo "EXPEDIENTE" sobre un título.
- Divisores entre todas las filas. Se separa con espacio; el divisor se reserva
  para el cambio de sección.

---

## 5. Patrones

### Navegación

Cuatro destinos fijos: Chats, Prospectos, Visitas, Perfil. Son cuatro porque
cada uno responde a una pregunta distinta del día del promotor, y porque por
debajo de cinco la barra se lee de un vistazo.

La barra es una **píldora flotante**: no toca los bordes, se apoya 12dp por
encima de la barra de gestos y lleva sombra propia. El contenido pasa por
debajo, así que cada pantalla reserva 72dp al final de su lista.

**Solo el destino activo muestra su etiqueta.** Con cuatro etiquetas a la vez
la píldora ocupaba casi todo el ancho y dejaba de leerse como algo que flota.
Los inactivos conservan su objetivo de 48dp y su nombre en el lector de
pantalla, que es lo que la regla 5 exige: la etiqueta puede faltar en pantalla,
nunca en el árbol de accesibilidad.

- Un toque en el destino activo sube la lista al principio.
- El detalle entra como pantalla nueva, nunca como pestaña dentro de la lista.
- La vuelta siempre devuelve la posición de scroll.
- El botón flotante se apoya 16dp por encima de la píldora, nunca a su lado.

### Listas

Cada fila da tres datos como máximo: quién, qué pasó, cuándo. Todo lo demás vive
en el detalle. La etapa del expediente aparece en la fila solo cuando exige algo
del promotor.

Orden de lectura dentro de una fila: avatar, nombre, última línea, marca de
tiempo a la derecha. El contador de no leídos va bajo la marca de tiempo.

### Formularios

- Una columna, campos a ancho completo.
- `OutlinedTextField` con etiqueta flotante.
- El error aparece debajo del campo, con texto que dice cómo arreglarlo.
- El botón principal queda fijo abajo, separado del contenido, y se deshabilita
  solo cuando falta un dato obligatorio.

### Los cuatro estados de pantalla

| Estado | Qué se muestra |
|---|---|
| Con datos | Lo normal |
| Vacío | Ícono grande en `surfaceVariant`, una frase que dice qué pasará cuando haya datos, y la acción que lo provoca |
| Cargando | Esqueletos con la forma del contenido real para listas; indicador circular solo para pantallas de un dato |
| Error | Qué pasó, en una frase sin tecnicismos, y un botón para reintentar |

Caso aparte, el más frecuente en campo: **sin conexión**. La app muestra lo
último que descargó, marca el mensaje pendiente con su ícono de reloj, y pone
una franja persistente en la parte superior mientras no haya red.

### Feedback

- Lo que se hizo: `Snackbar`, con deshacer cuando la acción se puede revertir.
- Lo que se va a hacer y no se puede deshacer: `AlertDialog`.
- Lo que tarda: el componente mismo muestra su carga, el botón no cambia de
  tamaño mientras ocurre.

---

## 6. Reglas por pantalla

### Entrada a la app

La primera vez, el promotor ve tres pantallas en este orden:

1. **Bienvenida.** Es la pantalla de Chats sin un solo contacto. El promotor
   reconoce dónde está desde el primer segundo, y lo único que puede hacer es
   conectar su número. La barra de búsqueda se queda, apagada: sitúa, pero no
   ofrece una acción que no lleva a ningún lado.
2. **Vincular WhatsApp.** El número, el código de ocho dígitos con su vigencia
   y los cuatro pasos dentro de WhatsApp.
3. **WhatsApp vinculado.** Confirma, muestra el número conectado y lleva a los
   chats.

Sin registro, sin contraseña, sin tour de cinco pantallas, sin pantalla de
marca. El promotor ya tiene cuenta en la empresa y lo único que la app necesita
de él es el teléfono.

### Registrar un prospecto

Cuatro pantallas, y dos formas de entrar: el botón flotante de Chats o una
conversación con un número que todavía no tiene expediente.

1. **Menú de nuevo.** El botón flotante abre dos opciones: prospecto nuevo y
   chat nuevo. El resto de la pantalla se oscurece.
2. **Nuevo distribuidor.** Nombre y teléfono son lo único obligatorio, y la
   colonia es opcional. No hay que elegir producto: todo prospecto de este
   CRM es a distribuidor. El botón dice "Guardar y abrir chat" porque eso es
   lo que de verdad pasa.
3. **Guardar desde un chat.** Una hoja sobre la conversación, con el teléfono
   ya resuelto y un solo campo que llenar. Es el camino más frecuente: el
   prospecto escribe primero.
4. **Prospecto creado.** Confirma y encadena la siguiente acción, que siempre
   es la misma: pedirle los documentos.

La regla detrás: el alta nunca pide más de lo que el promotor tiene en la mano
en ese momento. Todo lo demás lo completa el expediente con lo que el prospecto
vaya mandando.

### Chats

La pantalla de trabajo. Encima de todo, la búsqueda. Después los filtros, y la
lista ocupa el resto.

- Los filtros van en una fila que se desplaza, con la primera posición siempre
  visible y el borde derecho cortado a propósito para que se vea que hay más.
- La fila muestra el chip de etapa solo si el expediente espera al promotor.
- El FAB abre un menú con las dos acciones reales: chat nuevo y prospecto nuevo.

### Conversación

- La identidad del contacto y el estado del expediente comparten una sola franja
  bajo la barra superior: etapa, documentos que faltan y barra de avance.
- "Ver ficha" es la única acción secundaria de esa franja.
- Las plantillas rápidas se desplazan en una fila sobre el compositor y se
  ocultan cuando el campo tiene texto.
- Cada burbuja saliente lleva su estado de envío.

### Perfil del prospecto

La pantalla donde el promotor responde a "¿qué me falta con este?".

- Encabezado con avatar, nombre, teléfono y estado.
- Cuatro acciones en fila: Mensaje, Llamar, Agendar, Documentos.
- **Avance a distribuidor en horizontal**, justo debajo de las acciones: cinco
  círculos unidos por una línea, los cumplidos en esmeralda con palomita, el
  actual en el color principal, los que faltan con borde. Debajo, una franja
  ámbar con lo que falta y el botón para pedirlo.
- **Datos personales**, los que vienen en la INE: nombre, apellido paterno,
  apellido materno, fecha de nacimiento, sexo, CURP y domicilio. Dos columnas
  para los cortos, ancho completo para el domicilio.
- **Documentos**: la INE por sus dos caras, frente y reverso, con su contador
  y un botón de pedir junto a la que no ha llegado, porque pedirla es la
  acción que más repite el promotor.
- **Buró de crédito** con su estado y el botón que abre la consulta.
- Próxima visita y notas, cada una como bloque propio.

El avance va en horizontal porque en vertical gastaba media pantalla para
decir una sola cosa: por dónde va. Cada paso es una columna del mismo ancho,
así que los círculos quedan equidistantes y las líneas se estiran solas.

Los cinco pasos del embudo son contacto, documentos, buró, contrato y pedido.
En el pipeline el segundo se etiqueta **INE**, no "Documentos": con las cinco
columnas del mismo ancho, la palabra larga dejaba 12 píxeles de aire con su
vecina contra los 24 del resto, y además "INE" dice exactamente qué falta.
La visita no es un paso: es el medio para firmar el contrato, y por eso vive
como bloque propio y como pantalla, no como etapa. El buró sí lo es, porque
es el punto donde un prospecto deja de avanzar.

El expediente son dos documentos y nada más: la INE por el frente y por el
reverso. Sin comprobante de domicilio ni RFC. Eso cambia el tono de toda la
app: pedir el expediente es pedir dos fotos, no reunir una carpeta, y por eso
el mensaje de la plantilla cabe en una línea.

Los datos personales van justo bajo el avance porque son la ficha del
prospecto. Eso deja la tarjeta de Documentos abajo del pliegue, así que la
acción sube a la franja ámbar: ahí se lee qué falta y se pide sin bajar.

Debajo de Documentos va la tarjeta del buró, con su estado y el botón que
abre el flujo. Esa posición no es estética: la consulta necesita la INE, así
que el promotor ve primero si ya la tiene.

### Consultar el buró de crédito

Ocho pantallas en fila, portadas del portal web de Capital Continental, que
ya corre este flujo en producción. Lo que se trajo es la secuencia y las
reglas legales; el aspecto es el de esta app.

| Paso | Pantalla | Lo que decide |
|---|---|---|
| 1 | Aviso de privacidad | El aviso completo en una tarjeta que se desplaza, con la casilla al final |
| 2 | INE frente | Visor con marco de credencial sobre fondo oscuro |
| 3 | INE reverso | La foto ya tomada, con repetir o usarla |
| 4 | Datos del prospecto | Identidad bloqueada por el OCR, domicilio editable y las dos autorizaciones |
| 5 | Autorizar con NIP | Seis casillas, el número al que llegó y la espera para pedir otro |
| 6 | Consultando | Tres fases con la actual marcada |
| 7 | Aprobado | Folio, fecha y la invitación a agendar la visita |
| 8 | Rechazado | Folio, resultado y la ventana para volver a intentarlo |

Dos decisiones de esas pantallas vienen del flujo real y no se tocaron. La
primera: el botón de continuar del aviso vive al final del texto, no en una
barra fija, así que para llegar a él hay que recorrer el aviso entero. La
segunda: los campos que salieron del OCR de la INE no se editan, van sobre
fondo lleno y con la marca de su origen, porque un dato leído de la
credencial no debería poder corregirse a mano sin dejar rastro.

Lo que sí cambió es el idioma del dominio. Donde el portal habla de
solicitud de crédito, aquí se habla de pasar a distribuidor, y el responsable
de los datos es ValeExpress.

### Vincular WhatsApp

- Un solo objetivo por pantalla y el botón principal fijo abajo.
- El código se muestra en bloques grandes, legibles a un brazo de distancia.
- La vigencia se ve siempre; al expirar, el botón cambia a "Pedir otro código".

### Las tres que faltaban

| Pantalla | Qué responde | Contenido |
|---|---|---|
| Prospectos | ¿A quién le toca seguimiento hoy? | Tarjetas ordenadas por quién espera al promotor, con el paso del expediente y acceso al chat |
| Visitas | ¿Dónde tengo que estar y cuándo? | Agenda por día con hora, dirección, estado de confirmación, mapa y chat |
| Perfil | ¿Cómo voy y cómo configuro esto? | Cifras del mes, estado de vinculación de WhatsApp, notificaciones y cerrar sesión |

---

## 7. Qué hay en el archivo de Figma

Las pantallas se agrupan por lo que el promotor está intentando hacer, no por
el orden en que se dibujaron. Cada sección es una tarea suya.

| Sección | Pantallas |
|---|---|
| Iconos | 48 componentes de Material Symbols Rounded |
| Componentes | Los once del sistema, con sus variantes |
| 1 Entrar y vincular | Bienvenida, Vincular WhatsApp, WhatsApp vinculado |
| 2 Atender un chat | Chats, Conversación |
| 3 Registrar un prospecto | Menú de nuevo, Nuevo distribuidor, Guardar desde un chat, Prospecto creado |
| 4 Seguir el expediente | Prospectos, Perfil del prospecto |
| 5 Consultar el buró | Aviso, INE frente, INE reverso, Datos, NIP, Consultando, Aprobado, Rechazado |
| 6 Organizar el día | Visitas |
| 7 Cuenta | Perfil |
| Estados de pantalla | Vacía, cargando, con error, sin conexión |
| Modo oscuro | Chats, Conversación y Perfil con el modo Oscuro aplicado |

Todo el color sale de la colección `ValeExpress` (55 variables, modos Claro y
Oscuro) y toda medida de la colección `Medida` (17 variables). Cambiar un token
en Figma cambia todas las secciones a la vez, y el mismo cambio en
`design/generar-paleta.mjs` lo lleva al código.

### Cómo está construida la librería

Lo que hace que el archivo sirva para implementar y no solo para mirar:

- **Cada variable lleva su sintaxis de código.** El panel de Figma muestra
  `MaterialTheme.colorScheme.primary` o `ShapeDefaults.Large` junto al token, y
  `var(--color-primary)` para web. Lo que promete existe en `ui/theme/`.
- **Cero valores literales.** Color, radio, separación y relleno salen de un
  token en los 16 marcos de pantalla y en los componentes. Lo circular usa
  `radio/full`, no un número a medida.
- **Los componentes exponen propiedades.** El texto de avatar, chip, chip de
  filtro, burbuja y fila de chat se edita desde el panel, sin bucear en capas.
- **Cada componente lleva descripción** con su propósito y cuándo usarlo.
- **Las pantallas usan instancias**, no copias sueltas. Cambiar el componente
  cambia las nueve pantallas que lo llevan.

Dos límites conocidos: el icono del botón flotante no es intercambiable desde
el panel porque la API rechaza la clave del componente local, y la escala
tipográfica vive como estilos de texto en vez de variables, que es lo que
Figma soporta hoy.

### Por qué no se usa el Material 3 Design Kit

El archivo tiene suscrito el kit de la comunidad. No se usa porque sus
componentes traen sus propias variables y su propia tipografía: mezclarlos
obligaría a desvincular y revincular cada token, y los tres componentes que más
se repiten aquí (fila de chat, burbuja, píldora de navegación) no existen en el
kit. Los componentes propios siguen la especificación de M3 y están atados a
los tokens del proyecto.

### Lo que cambió respecto al diseño anterior

| Cambio | Por qué |
|---|---|
| Paleta de marca aplicada sobre el sistema | Los 55 tokens cambiaron de valor y las 14 pantallas se recolorearon solas |
| Navegación inferior a píldora flotante | Despega del borde, deja respirar la lista y el activo se nombra |
| El chip de etapa sale de la fila salvo que haya acción pendiente | La lista deja de ser un semáforo de seis colores |
| Seis colores de etapa pasan a cuatro de estado | El color dice de quién depende la siguiente acción |
| La búsqueda es la barra superior de Chats | Es lo primero que hace el promotor al abrir |
| La franja CRM se compacta a una fila con progreso ondulado | Devuelve altura a los mensajes |
| Tres pantallas nuevas: Prospectos, Visitas, Perfil | La barra las ofrecía y no existían |
| Cuatro estados de pantalla | No existía ninguno |

---

## 8. Antes de dar una pantalla por terminada

1. Ningún color ni tamaño de texto literal en el archivo.
2. Los cuatro estados existen y se ven.
3. Se ve en claro y en oscuro.
4. Se ve con el tamaño de fuente del sistema al 200% sin texto cortado.
5. TalkBack recorre la pantalla en orden y nombra cada control.
6. Todo lo tocable llega a 48dp.
7. Funciona en 360dp de ancho y en 600dp.
8. Predictive back muestra la pantalla anterior durante el gesto.

---

## 9. Cómo se regeneran los tokens

La paleta sale de un script, no de una decisión manual. Para cambiar un color de
marca:

```bash
cd design
npm install            # instala la dependencia y le aplica el arreglo de imports
node generar-paleta.mjs
```

Los siete colores de marca están en las primeras líneas de
`design/generar-paleta.mjs`. Cambiar uno y volver a ejecutar actualiza los tres
archivos a la vez, y el script vuelve a revisar los 40 pares de contraste antes
de escribir nada.

`design/tokens.json` es lo que se importa a Figma como variables.
`ui/theme/Color.kt` es lo que consume la app. Los dos salen de la misma
ejecución, así que no se pueden desincronizar.
