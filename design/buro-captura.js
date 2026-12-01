// Pasos de captura de la INE del flujo de buro: visor de camara y revision
// de la foto tomada. Se inyecta despues de design/figma-helpers.js.

await init();

const seccion = figma.currentPage.children.find((n) => n.name === '5 Consultar el buro');
for (const h of [...seccion.children]) {
  if (h.name.startsWith('B2 ') || h.name.startsWith('B3 ')) h.remove();
}

function pasos(actual, total) {
  const f = marco('pasos', { gap: 'xs' });
  for (let i = 0; i < total; i++) {
    const s = marco('paso', { radio: 'radio/full', fill: i < actual ? 'primary' : 'surfaceContainerHighest' });
    f.appendChild(s);
    s.layoutGrow = 1;
    s.counterAxisSizingMode = 'FIXED';
    s.resize(40, 4);
  }
  return f;
}

// ── B2 · INE frente (visor) ───────────────────────────────────────────────
function visor(nombre) {
  const v = marco(nombre, {
    dir: 'VERTICAL', gap: 'xl', alinearX: 'CENTER', alinearY: 'CENTER',
    fill: 'inverseSurface', pad: { paddingTop: 'xxl', paddingBottom: 'xxl', paddingLeft: 'l', paddingRight: 'l' },
    recorta: true,
  });
  return v;
}

/** Marco de encuadre con la proporcion de una credencial. */
function encuadre(conFoto) {
  const m = marco('encuadre', {
    radio: 'radio/m', alinearX: 'CENTER', alinearY: 'CENTER',
    borde: conFoto ? 'acento/esmeralda' : 'inverseOnSurface', grosor: 3,
    fill: conFoto ? 'surfaceVariant' : null,
  });
  m.primaryAxisSizingMode = 'FIXED';
  m.counterAxisSizingMode = 'FIXED';
  m.resize(320, 202);
  if (conFoto) m.appendChild(icono('check_circle_fill', 'acento/esmeralda', 48));
  return m;
}

const b2 = nuevaPantalla('B2 INE frente', 'INE · Frente');
mete(b2.contenido, pasos(2, 4));
// El contenido fija su alto antes de que el visor pida llenarlo: sin esto el
// padre sigue en AUTO y el hijo con layoutGrow colapsa a su minimo.
b2.contenido.layoutGrow = 1;
b2.contenido.paddingLeft = 0;
b2.contenido.paddingRight = 0;
b2.contenido.paddingBottom = 0;
const v2 = visor('visor');
mete(b2.contenido, v2);
v2.layoutGrow = 1;
await parrafo(v2, 'Centra el frente de la INE en el marco', 'M3/Title Medium', 'inverseOnSurface');
v2.children[0].textAlignHorizontal = 'CENTER';
v2.appendChild(encuadre(false));
const hint2 = marco('hint', { gap: 's', pad: { paddingTop: 's', paddingBottom: 's', paddingLeft: 'l', paddingRight: 'l' }, radio: 'radio/full', fill: 'inverseOnSurface' });
hint2.appendChild(icono('description', 'onSurface', 16));
hint2.appendChild(await texto('Lado con la fotografia', 'M3/Label Medium', 'onSurface'));
v2.appendChild(hint2);
const hueco2 = marco('hueco', { dir: 'VERTICAL' });
v2.appendChild(hueco2);
hueco2.layoutGrow = 1;
hueco2.resize(1, 1);

const obturador = marco('obturador', { radio: 'radio/full', alinearX: 'CENTER', fill: 'inverseOnSurface', borde: 'outlineVariant', grosor: 4 });
obturador.primaryAxisSizingMode = 'FIXED';
obturador.counterAxisSizingMode = 'FIXED';
obturador.resize(72, 72);
obturador.appendChild(icono('photo_camera', 'onSurface', 32));
v2.appendChild(obturador);
b2.contenido.clipsContent = true;

// ── B3 · INE reverso (foto tomada) ────────────────────────────────────────
const b3 = nuevaPantalla('B3 INE reverso', 'INE · Reverso');
mete(b3.contenido, pasos(3, 4));
b3.contenido.layoutGrow = 1;
b3.contenido.paddingLeft = 0;
b3.contenido.paddingRight = 0;
b3.contenido.paddingBottom = 0;
const v3 = visor('visor');
mete(b3.contenido, v3);
v3.layoutGrow = 1;
await parrafo(v3, 'Se ve el codigo de barras completo', 'M3/Title Medium', 'inverseOnSurface');
v3.children[0].textAlignHorizontal = 'CENTER';
v3.appendChild(encuadre(true));
const acciones3 = marco('acciones', { gap: 'm', alinearX: 'CENTER' });
mete(v3, acciones3);
const repetir = await botonBorde('Repetir', { icono: 'refresh', color: 'inverseOnSurface' });
repetir.strokes = [pinta('inverseOnSurface')];
const usar = await botonLleno('Usar esta foto', { icono: 'check' });
acciones3.appendChild(repetir);
acciones3.appendChild(usar);
usar.layoutGrow = 1;
b3.contenido.clipsContent = true;


const b1 = seccion.children.find((c) => c.name.startsWith('B1 '));
repartir(seccion, [b1, b2.pantalla, b3.pantalla]);

return seccion.children.map((c) => ({ n: c.name, x: Math.round(c.absoluteBoundingBox.x) }));
