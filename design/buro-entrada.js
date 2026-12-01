// Ajustes finales del flujo de buro y su entrada desde el perfil.
// Se inyecta despues de design/figma-helpers.js.

await init();

const seccion = figma.currentPage.children.find((n) => n.name === '5 Consultar el buro');

// El pie de B4 flota sobre un formulario que sigue abajo: sin fondo propio se
// lee como si el texto cortado fuera parte del boton.
const b4 = seccion.children.find((c) => c.name.startsWith('B4 '));
const pie4 = b4.findOne((n) => n.name === 'Botones');
pie4.fills = [pinta('surface')];
pie4.paddingTop = val('espacio/m');
pie4.setBoundVariable('paddingTop', M['espacio/m']);

// B6 repetia "Analizando el perfil" como titulo y como fase en curso.
const b6 = seccion.children.find((c) => c.name.startsWith('B6 '));
for (const t of b6.findAll((n) => n.type === 'TEXT')) {
  if (t.characters === 'Analizando el perfil' && t.parent.name === 'Contenido') {
    t.characters = 'Consultando el buro';
  }
}

// ── Entrada desde el perfil ───────────────────────────────────────────────
// La consulta necesita la INE, asi que su tarjeta va pegada a Documentos.
const hechas = [];
for (const nombre of ['03 Perfil del prospecto', '03 Perfil del prospecto (oscuro)']) {
  const p = figma.currentPage.findOne((n) => n.name === nombre);
  if (!p) continue;
  const contenido = p.findOne((n) => n.name === 'Contenido');
  const previa = contenido.children.find((c) => c.name === 'Buro');
  if (previa) previa.remove();

  const bloque = tarjeta('Buro');
  const cab = marco('cab', { gap: 'm', alinearX: 'SPACE_BETWEEN' });
  mete(bloque, cab);
  cab.appendChild(await texto('Buro de credito', 'M3/Title Small', 'onSurface'));

  const chipSet = figma.currentPage.findOne((n) => n.type === 'COMPONENT_SET' && n.name === 'Chip de estado');
  const inactivo = chipSet.children.find((c) => c.name === 'Estado=Inactivo');
  const chip = inactivo.createInstance();
  cab.appendChild(chip);
  chip.setProperties({ 'Etiqueta#37:4': 'Sin consultar' });

  await parrafo(
    bloque,
    'Se consulta con la INE y la autorizacion del prospecto, que llega por un NIP a su telefono.',
    'M3/Body Small',
    'onSurfaceVariant',
  );

  const boton = await botonLleno('Consultar buro de credito', { icono: 'assignment' });
  mete(bloque, boton);

  const docs = contenido.children.findIndex((c) => c.name === 'Documentos');
  contenido.insertChild(docs + 1, bloque);
  bloque.layoutSizingHorizontal = 'FILL';
  hechas.push({ pantalla: nombre, posicion: contenido.children.map((c) => c.name) });
}

return hechas;
