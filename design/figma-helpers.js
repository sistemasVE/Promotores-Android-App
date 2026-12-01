// Helpers para construir pantallas en el archivo de Figma del CRM.
//
// Este archivo NO se ejecuta en Node: su texto se inyecta dentro del `code`
// que recibe la herramienta use_figma, que corre en el sandbox del plugin.
// Por eso no tiene imports ni exports: define funciones en el ambito global
// del script que lo incluye.
//
// Uso:
//   const helpers = fs.readFileSync('design/figma-helpers.js', 'utf8');
//   use_figma({ code: helpers + '\n' + miCodigo });

/* global figma */

let V = {};
let M = {};
let ESTILOS = {};
let MODO_MEDIDA = null;
let TARJETA_BASE = null;

/** Carga variables, estilos y fuentes. Obligatorio antes de todo lo demas. */
async function init() {
  const cols = await figma.variables.getLocalVariableCollectionsAsync();
  const col = cols.find((c) => c.name === 'ValeExpress');
  const med = cols.find((c) => c.name === 'Medida');
  MODO_MEDIDA = med.modes[0].modeId;
  for (const id of col.variableIds) {
    const v = await figma.variables.getVariableByIdAsync(id);
    V[v.name] = v;
  }
  for (const id of med.variableIds) {
    const v = await figma.variables.getVariableByIdAsync(id);
    M[v.name] = v;
  }
  for (const s of await figma.getLocalTextStylesAsync()) ESTILOS[s.name] = s;
  await Promise.all([
    figma.loadFontAsync({ family: 'Roboto', style: 'Regular' }),
    figma.loadFontAsync({ family: 'Roboto', style: 'Medium' }),
    figma.loadFontAsync({ family: 'Roboto', style: 'Bold' }),
  ]);
  // Las tarjetas nuevas copian las medidas de una que ya existe, para no
  // inventar un padding distinto al del resto de la app.
  const ref = figma.currentPage.findOne(
    (n) => n.type === 'FRAME' && n.name === 'Datos personales',
  );
  if (ref) {
    TARJETA_BASE = {
      pad: [ref.paddingLeft, ref.paddingTop, ref.paddingRight, ref.paddingBottom],
      radio: ref.topLeftRadius,
      gap: ref.itemSpacing,
    };
  }
}

/** Relleno solido ligado a una variable de color. */
function pinta(nombre) {
  if (!V[nombre]) throw new Error('no existe el color ' + nombre);
  return figma.variables.setBoundVariableForPaint(
    { type: 'SOLID', color: { r: 0, g: 0, b: 0 } },
    'color',
    V[nombre],
  );
}

/** Valor numerico de una medida (para asignar antes de ligarla). */
function val(token) {
  if (!M[token]) throw new Error('no existe la medida ' + token);
  return M[token].valuesByMode[MODO_MEDIDA];
}

/** Texto con estilo de la libreria y color ligado a variable. */
async function texto(contenido, estilo, color) {
  if (!ESTILOS[estilo]) throw new Error('no existe el estilo ' + estilo);
  const t = figma.createText();
  t.characters = contenido;
  await t.setTextStyleIdAsync(ESTILOS[estilo].id);
  t.fills = [pinta(color)];
  return t;
}

/**
 * Marco con auto layout. Toda medida sale de la coleccion Medida: `gap` y los
 * valores de `pad` son sufijos de espacio/, `radio` es el nombre completo.
 */
function marco(nombre, o) {
  const opt = o || {};
  const f = figma.createFrame();
  f.name = nombre;
  f.layoutMode = opt.dir || 'HORIZONTAL';
  f.primaryAxisSizingMode = 'AUTO';
  f.counterAxisSizingMode = 'AUTO';
  f.counterAxisAlignItems = opt.alinearY || 'CENTER';
  f.primaryAxisAlignItems = opt.alinearX || 'MIN';
  f.fills = opt.fill ? [pinta(opt.fill)] : [];
  f.clipsContent = opt.recorta === true;
  if (opt.gap) {
    f.itemSpacing = val('espacio/' + opt.gap);
    f.setBoundVariable('itemSpacing', M['espacio/' + opt.gap]);
  }
  if (opt.pad) {
    for (const lado of Object.keys(opt.pad)) {
      const token = 'espacio/' + opt.pad[lado];
      f[lado] = val(token);
      f.setBoundVariable(lado, M[token]);
    }
  }
  if (opt.radio) {
    for (const esquina of ['topLeftRadius', 'topRightRadius', 'bottomLeftRadius', 'bottomRightRadius']) {
      f.setBoundVariable(esquina, M[opt.radio]);
    }
  }
  if (opt.borde) {
    f.strokes = [pinta(opt.borde)];
    f.strokeWeight = opt.grosor || 1;
  }
  return f;
}

/** Instancia de un icono de la seccion Iconos, recoloreada y redimensionada. */
function icono(nombre, color, tam) {
  const c = figma.currentPage.findOne(
    (n) => n.type === 'COMPONENT' && n.name === 'icon/' + nombre,
  );
  if (!c) throw new Error('no existe el icono ' + nombre);
  const i = c.createInstance();
  i.resize(tam, tam);
  for (const h of i.findAll((n) => n.type === 'VECTOR' || n.type === 'BOOLEAN_OPERATION')) {
    h.fills = [pinta(color)];
  }
  return i;
}

/** Mete un hijo y lo estira al ancho del padre (appendChild primero, siempre). */
function mete(padre, hijo) {
  padre.appendChild(hijo);
  hijo.layoutSizingHorizontal = 'FILL';
  return hijo;
}

/** Parrafo que envuelve: ocupa el ancho del padre y crece de alto. */
async function parrafo(padre, contenido, estilo, color) {
  const t = await texto(contenido, estilo, color);
  t.textAutoResize = 'HEIGHT';
  mete(padre, t);
  return t;
}

/** Tarjeta con las medidas de las que ya existen en la app. */
function tarjeta(nombre) {
  const f = marco(nombre, { dir: 'VERTICAL', fill: 'surfaceContainer', alinearY: 'MIN' });
  const b = TARJETA_BASE || { pad: [16, 16, 16, 16], radio: 20, gap: 16 };
  f.paddingLeft = b.pad[0];
  f.paddingTop = b.pad[1];
  f.paddingRight = b.pad[2];
  f.paddingBottom = b.pad[3];
  f.itemSpacing = b.gap;
  const tokenRadio = Object.keys(M).find((k) => k.startsWith('radio/') && val(k) === b.radio);
  if (tokenRadio) {
    for (const esquina of ['topLeftRadius', 'topRightRadius', 'bottomLeftRadius', 'bottomRightRadius']) {
      f.setBoundVariable(esquina, M[tokenRadio]);
    }
  }
  const tokenGap = Object.keys(M).find((k) => k.startsWith('espacio/') && val(k) === b.gap);
  if (tokenGap) f.setBoundVariable('itemSpacing', M[tokenGap]);
  for (const lado of ['paddingLeft', 'paddingTop', 'paddingRight', 'paddingBottom']) {
    const token = Object.keys(M).find((k) => k.startsWith('espacio/') && val(k) === f[lado]);
    if (token) f.setBoundVariable(lado, M[token]);
  }
  return f;
}

/** Boton principal, de ancho completo. */
async function botonLleno(etiqueta, opciones) {
  const o = opciones || {};
  const b = marco('Filled button', {
    gap: 's',
    pad: { paddingTop: 'l', paddingBottom: 'l', paddingLeft: 'xl', paddingRight: 'xl' },
    fill: o.fondo || 'primary',
    radio: 'radio/full',
    alinearX: 'CENTER',
  });
  if (o.icono) b.appendChild(icono(o.icono, o.color || 'onPrimary', 18));
  b.appendChild(await texto(etiqueta, 'M3/Label Large', o.color || 'onPrimary'));
  return b;
}

/** Boton secundario de borde, de ancho completo. */
async function botonBorde(etiqueta, opciones) {
  const o = opciones || {};
  const b = marco('Outlined button', {
    gap: 's',
    pad: { paddingTop: 'l', paddingBottom: 'l', paddingLeft: 'xl', paddingRight: 'xl' },
    radio: 'radio/full',
    alinearX: 'CENTER',
    borde: 'outline',
  });
  if (o.icono) b.appendChild(icono(o.icono, o.color || 'primary', 18));
  b.appendChild(await texto(etiqueta, 'M3/Label Large', o.color || 'primary'));
  return b;
}

/** Casilla de verificacion marcada o vacia. */
function casilla(marcada) {
  const c = marco('casilla', {
    radio: 'radio/xs',
    alinearX: 'CENTER',
    fill: marcada ? 'acento/esmeralda' : null,
    borde: marcada ? null : 'outline',
    grosor: 2,
  });
  c.layoutSizingHorizontal = 'FIXED';
  c.resize(20, 20);
  c.primaryAxisSizingMode = 'FIXED';
  c.counterAxisSizingMode = 'FIXED';
  if (marcada) c.appendChild(icono('check', 'surface', 14));
  return c;
}

/**
 * Barra de pasos del wizard: un segmento por paso, los recorridos en color.
 * El orden importa: `resize` fija el ancho y pisa el `layoutGrow`, asi que el
 * grow va despues o los segmentos se quedan en 40 y la barra no llena.
 */
function barraPasos(actual, total) {
  const f = marco('pasos', { gap: 'xs' });
  for (let i = 0; i < total; i++) {
    const s = marco('paso', {
      radio: 'radio/full',
      fill: i < actual ? 'primary' : 'surfaceContainerHighest',
    });
    f.appendChild(s);
    s.counterAxisSizingMode = 'FIXED';
    s.resize(40, 4);
    s.layoutGrow = 1;
  }
  return f;
}

/**
 * Pantalla nueva clonada de una existente: hereda barra de estado, barra
 * superior y barra de gestos, que son identicas en toda la app.
 */
function nuevaPantalla(nombre, titulo) {
  const base = figma.currentPage.findOne((n) => n.name === '07 Vincular WhatsApp');
  const p = base.clone();
  p.name = nombre;
  for (const h of p.findAll((n) => n.name === 'relleno' || n.name === 'Botones')) h.remove();
  const bar = p.findOne((n) => n.name === 'Top app bar');
  const t = bar.children.find((c) => c.type === 'TEXT');
  if (t) t.characters = titulo;
  const cont = p.findOne((n) => n.name === 'Contenido');
  for (const h of [...cont.children]) h.remove();
  return { pantalla: p, contenido: cont, barra: bar };
}

/** Coloca pantallas dentro de una seccion, repartidas con el paso habitual. */
function repartir(seccion, pantallas, pad, gap) {
  const sb = seccion.absoluteBoundingBox;
  const p = pad === undefined ? 56 : pad;
  const g = gap === undefined ? 60 : gap;
  pantallas.forEach((pan, i) => {
    seccion.appendChild(pan);
    // Los hijos de una SECTION usan coordenadas relativas a la seccion.
    pan.x = p + i * (412 + g);
    pan.y = p;
  });
  seccion.resizeWithoutConstraints(
    p * 2 + pantallas.length * 412 + (pantallas.length - 1) * g,
    Math.max(sb.height, p * 2 + 917),
  );
}
