// Fase 1 del flujo de buro: hueco para la seccion nueva, aviso de privacidad
// y los dos pasos de captura de la INE.
// Se inyecta despues de design/figma-helpers.js.

await init();

const GAP_SECCION = 200;
const ALTO_SECCION = 1069;

// La seccion nueva va donde hoy empieza "5 Organizar el dia": el flujo de buro
// sale del expediente, asi que pertenece justo despues de seguirlo.
const Y_NUEVA = 7516;
const EMPUJE = ALTO_SECCION + GAP_SECCION;

const secciones = figma.currentPage.children.filter((n) => n.type === 'SECTION');
const movidas = [];
for (const s of secciones) {
  if (s.absoluteBoundingBox.y >= Y_NUEVA) {
    s.y = s.y + EMPUJE;
    movidas.push(s.name);
  }
}

// Renumerar: el flujo de buro ocupa el 5.
const RENOMBRES = { '5 Organizar el dia': '6 Organizar el dia', '6 Cuenta': '7 Cuenta' };
for (const s of secciones) {
  if (RENOMBRES[s.name]) s.name = RENOMBRES[s.name];
}

const modelo = secciones.find((s) => s.name === '4 Seguir el expediente');
const seccion = figma.createSection();
seccion.name = '5 Consultar el buro';
seccion.x = 0;
seccion.y = Y_NUEVA;
seccion.resizeWithoutConstraints(1940, ALTO_SECCION);
if (modelo) seccion.fills = modelo.fills;

// ── B1 · Aviso de privacidad ──────────────────────────────────────────────
// El prospecto tiene que leerlo entero: el boton de continuar vive al final.
const AVISO = [
  ['ValeExpress S.A. de C.V. protege tus datos', null],
  ['QUIEN LOS TRATA', 'ValeExpress S.A. de C.V., con domicilio en Culiacan, Sinaloa, es responsable del tratamiento de tus datos personales.'],
  ['QUE DATOS RECABAMOS', 'Nombre, CURP, domicilio, telefono y las imagenes de tu credencial para votar. Tambien tu historial crediticio, que consultamos solo con tu autorizacion expresa.'],
  ['PARA QUE LOS USAMOS', 'Para evaluar tu solicitud como distribuidor, integrar tu expediente y darte de alta si resultas aprobado.'],
  ['TUS DERECHOS', 'Puedes acceder, rectificar, cancelar u oponerte al tratamiento escribiendo a privacidad@valeexpress.mx. Tambien puedes revocar esta autorizacion.'],
];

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

const b1 = nuevaPantalla('B1 Aviso de privacidad', 'Aviso de privacidad');
mete(b1.contenido, pasos(1, 4));
const tAviso = tarjeta('Aviso');
mete(b1.contenido, tAviso);
for (const [encabezado, cuerpo] of AVISO) {
  if (cuerpo === null) {
    await parrafo(tAviso, encabezado, 'M3/Title Small', 'onSurface');
    continue;
  }
  const bloque = marco(encabezado, { dir: 'VERTICAL', gap: 'xs', alinearY: 'MIN' });
  mete(tAviso, bloque);
  await parrafo(bloque, encabezado, 'M3/Label Small', 'primary');
  await parrafo(bloque, cuerpo, 'M3/Body Small', 'onSurfaceVariant');
}
const acepta = marco('acepta', { gap: 'm', alinearY: 'MIN' });
mete(b1.contenido, acepta);
acepta.appendChild(casilla(true));
const txtAcepta = await texto('He leido y acepto el Aviso de Privacidad (version 3).', 'M3/Body Medium', 'onSurface');
txtAcepta.textAutoResize = 'HEIGHT';
acepta.appendChild(txtAcepta);
txtAcepta.layoutGrow = 1;

const botones1 = marco('Botones', { gap: 'm', pad: { paddingLeft: 'l', paddingRight: 'l', paddingBottom: 'l' } });
const atras1 = await botonBorde('Atras', { icono: 'arrow_back' });
const seguir1 = await botonLleno('Continuar', { icono: 'arrow_forward' });
botones1.appendChild(atras1);
botones1.appendChild(seguir1);
seguir1.layoutGrow = 1;
b1.pantalla.insertChild(b1.pantalla.children.length - 1, botones1);
botones1.layoutSizingHorizontal = 'FILL';
b1.contenido.layoutGrow = 1;
b1.contenido.clipsContent = true;

repartir(seccion, [b1.pantalla]);

return { seccion: seccion.name, y: Math.round(seccion.absoluteBoundingBox.y), movidas };
