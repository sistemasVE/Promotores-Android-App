// Pipeline del perfil: el buro entra como paso y la visita sale del embudo.
// Se inyecta despues de design/figma-helpers.js.

await init();

// El embudo real: la visita no es una etapa, es el medio para firmar el
// contrato. El buro si lo es, porque decide si el prospecto sigue.
// "INE" y no "Documentos": el expediente son dos fotos de la credencial, y la
// etiqueta larga dejaba 12px de hueco con su vecina contra los 24 del resto.
const PASOS = ['Contacto', 'INE', 'Buro', 'Contrato', 'Pedido'];
const ACTUAL = 2; // Maria tiene el frente de la INE y le falta el reverso.

/** Un paso del pipeline: marca con sus conectores y etiqueta debajo. */
async function pasoPipeline(indice, etiqueta, medidas) {
  const estado = indice < ACTUAL ? 'hecho' : indice === ACTUAL ? 'actual' : 'pendiente';
  const col = marco('paso ' + indice, { dir: 'VERTICAL', gap: 's', alinearX: 'CENTER', alinearY: 'CENTER' });

  const marca = marco('marca', { alinearY: 'CENTER' });
  mete(col, marca);

  // Un conector se ve verde cuando el tramo ya esta recorrido: el de la
  // izquierda del actual tambien, porque se llego hasta aqui.
  const izquierdoVerde = indice <= ACTUAL;
  const derechoVerde = indice < ACTUAL;

  for (const [lado, verde, visible] of [['izq', izquierdoVerde, indice > 1], ['der', derechoVerde, indice < PASOS.length]]) {
    const linea = marco('conector', { fill: verde ? 'acento/esmeralda' : 'outlineVariant' });
    linea.name = 'conector';
    linea.primaryAxisSizingMode = 'FIXED';
    linea.counterAxisSizingMode = 'FIXED';
    linea.resize(8, medidas.grosor);
    linea.opacity = visible ? 1 : 0;
    if (lado === 'izq') marca.insertChild(0, linea);
    else marca.appendChild(linea);
    linea.layoutGrow = 1;
  }

  const circulo = marco('circulo', {
    radio: 'radio/full', alinearX: 'CENTER',
    fill: estado === 'hecho' ? 'acento/esmeralda' : estado === 'actual' ? 'primary' : null,
    borde: estado === 'pendiente' ? 'outlineVariant' : null, grosor: 2,
  });
  circulo.primaryAxisSizingMode = 'FIXED';
  circulo.counterAxisSizingMode = 'FIXED';
  circulo.resize(medidas.circulo, medidas.circulo);
  if (estado === 'hecho') circulo.appendChild(icono('check', 'surface', 16));
  else circulo.appendChild(await texto(String(indice), 'M3/Label Medium', estado === 'actual' ? 'onPrimary' : 'onSurfaceVariant'));
  marca.insertChild(1, circulo);

  const t = await texto(etiqueta, 'M3/Label Small', estado === 'pendiente' ? 'onSurfaceVariant' : 'onSurface');
  col.appendChild(t);
  t.textAlignHorizontal = 'CENTER';
  return col;
}

const resultado = [];
for (const nombre of ['03 Perfil del prospecto', '03 Perfil del prospecto (oscuro)']) {
  const p = figma.currentPage.findOne((n) => n.name === nombre);
  if (!p) continue;
  const avance = p.findOne((n) => n.name === 'Avance');
  const pipeline = avance.findOne((n) => n.name === 'pipeline');

  // Las medidas salen del pipeline que ya existe: el cambio es de contenido.
  const circuloPrevio = pipeline.findOne((n) => n.name === 'circulo');
  const conectorPrevio = pipeline.findOne((n) => n.name === 'conector');
  const medidas = {
    circulo: Math.round(circuloPrevio.absoluteBoundingBox.height),
    grosor: Math.max(1, Math.round(conectorPrevio.absoluteBoundingBox.height)),
  };

  for (const h of [...pipeline.children]) h.remove();
  for (let i = 0; i < PASOS.length; i++) {
    const col = await pasoPipeline(i + 1, PASOS[i], medidas);
    pipeline.appendChild(col);
    col.layoutGrow = 1;
    col.layoutSizingHorizontal = 'FILL';
  }

  const contador = avance.findOne((n) => n.type === 'TEXT' && /^\d de \d$/.test(n.characters));
  if (contador) contador.characters = ACTUAL + ' de ' + PASOS.length;

  resultado.push({ pantalla: nombre, pasos: PASOS, actual: ACTUAL, medidas });
}

// La franja de la conversacion repite el mismo numero de paso.
for (const t of figma.currentPage.findAll((n) => n.type === 'TEXT')) {
  if (/^Paso 3 de 5$/.test(t.characters)) t.characters = 'Paso ' + ACTUAL + ' de ' + PASOS.length;
}
for (const inst of figma.currentPage.findAll((n) => n.type === 'INSTANCE' && n.componentProperties)) {
  const cambia = {};
  for (const [k, v] of Object.entries(inst.componentProperties)) {
    if (v.type === 'TEXT' && v.value === 'Paso 3 de 5') cambia[k] = 'Paso ' + ACTUAL + ' de ' + PASOS.length;
  }
  if (Object.keys(cambia).length) inst.setProperties(cambia);
}

return resultado;
