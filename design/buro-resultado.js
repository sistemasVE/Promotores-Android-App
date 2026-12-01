// Resto del flujo de buro: datos, autorizacion por NIP, espera y resultado.
// Se inyecta despues de design/figma-helpers.js.

await init();

const seccion = figma.currentPage.children.find((n) => n.name === '5 Consultar el buro');
for (const h of [...seccion.children]) {
  if (/^B[45678] /.test(h.name)) h.remove();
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

/**
 * Campo de formulario. Los que vienen del OCR de la INE no se editan: van sin
 * borde, sobre fondo lleno y con la marca de su origen.
 */
async function campo(etiqueta, valor, origen) {
  const c = marco(etiqueta, { dir: 'VERTICAL', gap: 'xs', alinearY: 'MIN' });
  await parrafo(c, etiqueta, 'M3/Label Small', 'onSurfaceVariant');
  const caja = marco('caja', {
    radio: 'radio/s',
    pad: { paddingTop: 'm', paddingBottom: 'm', paddingLeft: 'm', paddingRight: 'm' },
    alinearX: 'SPACE_BETWEEN',
    fill: origen ? 'surfaceContainerHighest' : null,
    borde: origen ? null : 'outline',
  });
  mete(c, caja);
  const t = await texto(valor, 'M3/Body Medium', origen ? 'onSurfaceVariant' : 'onSurface');
  caja.appendChild(t);
  if (origen) caja.appendChild(await texto(origen, 'M3/Label Small', 'primary'));
  return c;
}

/** Fila de dos campos del mismo ancho. */
function pareja(padre) {
  const f = marco('fila', { gap: 'm', alinearY: 'MIN' });
  mete(padre, f);
  return f;
}

async function mitad(fila, campoNodo) {
  fila.appendChild(campoNodo);
  campoNodo.layoutGrow = 1;
  campoNodo.layoutSizingHorizontal = 'FILL';
  return campoNodo;
}

/** Casilla con su leyenda legal al lado. */
async function consentimiento(padre, marcada, leyenda) {
  const f = marco('consentimiento', { gap: 'm', alinearY: 'MIN' });
  mete(padre, f);
  f.appendChild(casilla(marcada));
  const t = await texto(leyenda, 'M3/Body Small', 'onSurfaceVariant');
  t.textAutoResize = 'HEIGHT';
  f.appendChild(t);
  t.layoutGrow = 1;
  return f;
}

// ── B4 · Datos del prospecto ──────────────────────────────────────────────
const b4 = nuevaPantalla('B4 Datos del prospecto', 'Datos del prospecto');
mete(b4.contenido, pasos(4, 4));

const identidad = tarjeta('Identidad');
mete(b4.contenido, identidad);
await parrafo(identidad, 'Identidad', 'M3/Title Small', 'onSurface');
mete(identidad, await campo('Nombre(s)', 'Maria Guadalupe', 'INE'));
const fila1 = pareja(identidad);
await mitad(fila1, await campo('Apellido paterno', 'Rodriguez', 'INE'));
await mitad(fila1, await campo('Apellido materno', 'Sanchez', 'INE'));
mete(identidad, await campo('CURP', 'ROSM880314MSLDNR09', 'INE'));

const domicilio = tarjeta('Domicilio');
mete(b4.contenido, domicilio);
await parrafo(domicilio, 'Domicilio', 'M3/Title Small', 'onSurface');
const fila2 = pareja(domicilio);
await mitad(fila2, await campo('Codigo postal', '80145', null));
await mitad(fila2, await campo('Colonia', 'Las Quintas', null));
const fila3 = pareja(domicilio);
await mitad(fila3, await campo('Calle', 'Av. Alvaro Obregon', null));
await mitad(fila3, await campo('Numero', '1245', null));
mete(domicilio, await campo('Telefono', '667 104 2231', null));

const permisos = tarjeta('Permisos');
mete(b4.contenido, permisos);
await consentimiento(permisos, true, 'Acepto los terminos y condiciones y que ValeExpress me contacte por medios electronicos, incluido el NIP que llega por mensaje.');
await consentimiento(permisos, true, 'Autorizo a ValeExpress S.A. de C.V. a consultar mi historial crediticio en las Sociedades de Informacion Crediticia. La autorizacion dura un ano.');

const pie4 = marco('Botones', { pad: { paddingLeft: 'l', paddingRight: 'l', paddingBottom: 'l' } });
const enviar = await botonLleno('Enviar NIP por mensaje', { icono: 'send_fill' });
pie4.appendChild(enviar);
enviar.layoutGrow = 1;
b4.pantalla.insertChild(b4.pantalla.children.length - 1, pie4);
pie4.layoutSizingHorizontal = 'FILL';
b4.contenido.layoutGrow = 1;
b4.contenido.clipsContent = true;

// ── B5 · Autorizar con NIP ────────────────────────────────────────────────
const b5 = nuevaPantalla('B5 Autorizar con NIP', 'Autorizacion');

/** Paso del indicador del NIP: hecho, en curso o pendiente. */
async function pasoNip(estado, numero, etiqueta) {
  const f = marco(etiqueta, { gap: 's' });
  const punto = marco('punto', {
    radio: 'radio/full', alinearX: 'CENTER',
    fill: estado === 'hecho' ? 'acento/esmeralda' : estado === 'activo' ? 'primary' : null,
    borde: estado === 'pendiente' ? 'outlineVariant' : null, grosor: 2,
  });
  punto.primaryAxisSizingMode = 'FIXED';
  punto.counterAxisSizingMode = 'FIXED';
  punto.resize(24, 24);
  if (estado === 'hecho') punto.appendChild(icono('check', 'surface', 14));
  else punto.appendChild(await texto(String(numero), 'M3/Label Small', estado === 'activo' ? 'onPrimary' : 'onSurfaceVariant'));
  f.appendChild(punto);
  f.appendChild(await texto(etiqueta, 'M3/Label Medium', estado === 'pendiente' ? 'onSurfaceVariant' : 'onSurface'));
  return f;
}

const stepper = marco('stepper', { gap: 's', alinearX: 'CENTER' });
mete(b5.contenido, stepper);
stepper.appendChild(await pasoNip('hecho', 1, 'Enviado'));
const guion = marco('guion', { fill: 'outlineVariant' });
stepper.appendChild(guion);
guion.primaryAxisSizingMode = 'FIXED';
guion.counterAxisSizingMode = 'FIXED';
guion.resize(16, 1);
stepper.appendChild(await pasoNip('activo', 2, 'Captura el NIP'));
const guion2 = marco('guion', { fill: 'outlineVariant' });
stepper.appendChild(guion2);
guion2.primaryAxisSizingMode = 'FIXED';
guion2.counterAxisSizingMode = 'FIXED';
guion2.resize(16, 1);
stepper.appendChild(await pasoNip('pendiente', 3, 'Listo'));

const destino = marco('destino', { dir: 'VERTICAL', gap: 'xs', alinearX: 'CENTER', alinearY: 'CENTER' });
mete(b5.contenido, destino);
const lineaEnvio = marco('linea', { gap: 'xs' });
lineaEnvio.appendChild(await texto('Mandamos el codigo al', 'M3/Body Medium', 'onSurfaceVariant'));
lineaEnvio.appendChild(await texto('667 104 2231', 'M3/Body Medium Emphasized', 'onSurface'));
destino.appendChild(lineaEnvio);
destino.appendChild(await texto('Ese no es mi numero', 'M3/Label Medium', 'primary'));

const otp = marco('otp', { gap: 's', alinearX: 'CENTER' });
mete(b5.contenido, otp);
const DIGITOS = ['4', '8', '1', '', '', ''];
DIGITOS.forEach((d, i) => {
  const caja = marco('digito', {
    radio: 'radio/m', alinearX: 'CENTER',
    fill: d ? 'surfaceContainerHighest' : null,
    borde: d ? null : (i === 3 ? 'primary' : 'outlineVariant'),
    grosor: i === 3 ? 2 : 1,
  });
  caja.primaryAxisSizingMode = 'FIXED';
  caja.counterAxisSizingMode = 'FIXED';
  caja.resize(48, 56);
  otp.appendChild(caja);
});
for (let i = 0; i < DIGITOS.length; i++) {
  if (!DIGITOS[i]) continue;
  otp.children[i].appendChild(await texto(DIGITOS[i], 'M3/Headline Small', 'onSurface'));
}

const reenvio = marco('reenvio', { gap: 'xs', alinearX: 'CENTER' });
mete(b5.contenido, reenvio);
reenvio.appendChild(icono('schedule', 'onSurfaceVariant', 16));
reenvio.appendChild(await texto('Puedes pedir otro codigo en 0:45', 'M3/Body Small', 'onSurfaceVariant'));

const pie5 = marco('Botones', { pad: { paddingLeft: 'l', paddingRight: 'l', paddingBottom: 'l' } });
const confirmar = await botonLleno('Confirmar', { icono: 'check' });
pie5.appendChild(confirmar);
confirmar.layoutGrow = 1;
b5.pantalla.insertChild(b5.pantalla.children.length - 1, pie5);
pie5.layoutSizingHorizontal = 'FILL';
b5.contenido.layoutGrow = 1;
b5.contenido.primaryAxisAlignItems = 'CENTER';
b5.contenido.itemSpacing = val('espacio/xxl');
b5.contenido.setBoundVariable('itemSpacing', M['espacio/xxl']);
b5.contenido.clipsContent = true;

// ── B6 · Consultando ──────────────────────────────────────────────────────
const b6 = nuevaPantalla('B6 Consultando', 'Consulta de buro');
b6.barra.visible = false;
b6.contenido.layoutGrow = 1;
b6.contenido.primaryAxisAlignItems = 'CENTER';
b6.contenido.counterAxisAlignItems = 'CENTER';
b6.contenido.itemSpacing = val('espacio/xl');
b6.contenido.setBoundVariable('itemSpacing', M['espacio/xl']);

const tituloEspera = await texto('Analizando el perfil', 'M3/Headline Small', 'onSurface');
b6.contenido.appendChild(tituloEspera);
b6.contenido.appendChild(await texto('Esto tarda menos de un minuto', 'M3/Body Medium', 'onSurfaceVariant'));

const ondulado = figma.currentPage.findOne((n) => n.type === 'COMPONENT' && n.name === 'Progreso ondulado');
if (ondulado) {
  const inst = ondulado.createInstance();
  b6.contenido.appendChild(inst);
  inst.layoutSizingHorizontal = 'FILL';
}

const fases = tarjeta('Fases');
mete(b6.contenido, fases);
const FASES = [
  ['hecho', 'Mandamos el expediente'],
  ['activo', 'Analizando el perfil'],
  ['pendiente', 'Esperando el resultado'],
];
for (const [estado, etiqueta] of FASES) {
  const f = marco(etiqueta, { gap: 'm' });
  mete(fases, f);
  if (estado === 'hecho') f.appendChild(icono('check_circle_fill', 'acento/esmeralda', 20));
  else if (estado === 'activo') f.appendChild(icono('sync', 'primary', 20));
  else f.appendChild(icono('schedule', 'outlineVariant', 20));
  f.appendChild(await texto(etiqueta, 'M3/Body Medium', estado === 'pendiente' ? 'onSurfaceVariant' : 'onSurface'));
}

// ── B7 y B8 · Resultado ───────────────────────────────────────────────────
async function pantallaResultado(nombre, spec) {
  const r = nuevaPantalla(nombre, 'Resultado');
  r.barra.visible = false;
  r.contenido.layoutGrow = 1;
  r.contenido.primaryAxisAlignItems = 'CENTER';
  r.contenido.counterAxisAlignItems = 'CENTER';
  r.contenido.itemSpacing = val('espacio/xl');
  r.contenido.setBoundVariable('itemSpacing', M['espacio/xl']);
  r.contenido.paddingLeft = val('espacio/xxl');
  r.contenido.setBoundVariable('paddingLeft', M['espacio/xxl']);
  r.contenido.paddingRight = val('espacio/xxl');
  r.contenido.setBoundVariable('paddingRight', M['espacio/xxl']);

  r.contenido.appendChild(icono(spec.icono, spec.color, 72));
  r.contenido.appendChild(await texto(spec.titulo, 'M3/Headline Medium', 'onSurface'));

  const datos = tarjeta('Datos');
  mete(r.contenido, datos);
  for (const [etiqueta, valorTexto, colorValor] of spec.filas) {
    const f = marco(etiqueta, { alinearX: 'SPACE_BETWEEN' });
    mete(datos, f);
    f.appendChild(await texto(etiqueta, 'M3/Body Small', 'onSurfaceVariant'));
    f.appendChild(await texto(valorTexto, 'M3/Body Medium Emphasized', colorValor || 'onSurface'));
  }

  const nota = await texto(spec.nota, 'M3/Body Medium', 'onSurfaceVariant');
  nota.textAutoResize = 'HEIGHT';
  r.contenido.appendChild(nota);
  nota.layoutSizingHorizontal = 'FILL';
  nota.textAlignHorizontal = 'CENTER';

  const pie = marco('Botones', { dir: 'VERTICAL', gap: 's', pad: { paddingLeft: 'l', paddingRight: 'l', paddingBottom: 'l' } });
  const principal = await botonLleno(spec.cta, { icono: spec.ctaIcono });
  mete(pie, principal);
  if (spec.secundario) {
    const sec = marco('Text button', { pad: { paddingTop: 'm', paddingBottom: 'm' }, alinearX: 'CENTER' });
    sec.appendChild(await texto(spec.secundario, 'M3/Label Large', 'primary'));
    mete(pie, sec);
  }
  r.pantalla.insertChild(r.pantalla.children.length - 1, pie);
  pie.layoutSizingHorizontal = 'FILL';
  r.contenido.clipsContent = true;
  return r;
}

const b7 = await pantallaResultado('B7 Buro aprobado', {
  icono: 'check_circle_fill',
  color: 'acento/esmeralda',
  titulo: 'Aprobado',
  filas: [['Folio', 'VE-2026-0418'], ['Fecha', '1 de diciembre de 2026']],
  nota: 'Maria Guadalupe pasa a contrato. Agenda la visita para firmarlo.',
  cta: 'Agendar visita',
  ctaIcono: 'event',
  secundario: 'Volver al perfil',
});

const b8 = await pantallaResultado('B8 Buro rechazado', {
  icono: 'error',
  color: 'acento/terracota',
  titulo: 'Rechazado',
  filas: [['Folio', 'VE-2026-0419'], ['Resultado', 'Rechazado', 'acento/terracota'], ['Fecha', '1 de diciembre de 2026']],
  nota: 'El historial no alcanza por ahora. Se puede volver a consultar dentro de 4 meses.',
  cta: 'Volver al perfil',
  ctaIcono: 'arrow_back',
  secundario: null,
});

const previas = seccion.children.filter((c) => /^B[123] /.test(c.name)).sort((a, b) => a.x - b.x);
repartir(seccion, [...previas, b4.pantalla, b5.pantalla, b6.pantalla, b7.pantalla, b8.pantalla]);

return seccion.children.map((c) => ({
  n: c.name,
  x: Math.round(c.absoluteBoundingBox.x),
  h: Math.round(c.absoluteBoundingBox.height),
}));
