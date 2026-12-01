/**
 * @material/material-color-utilities 0.4.0 se publica con imports relativos sin
 * extension (`from './hct/hct'`), que TypeScript acepta y el ESM de Node no.
 * Importarlo tal cual falla con ERR_MODULE_NOT_FOUND.
 *
 * Este script anade la extension `.js` a esos imports. Corre solo como
 * postinstall; es idempotente, asi que volver a ejecutarlo no rompe nada.
 */
import { readdirSync, readFileSync, writeFileSync, statSync, existsSync } from "node:fs";
import { join, dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const PAQUETE = resolve(
  dirname(fileURLToPath(import.meta.url)),
  "node_modules/@material/material-color-utilities",
);

if (!existsSync(PAQUETE)) {
  console.error(`No encuentro ${PAQUETE}. Corre npm install primero.`);
  process.exit(1);
}

const SIN_EXTENSION = /(from\s+'\.{1,2}\/[^']*?)(')/g;

function* archivosJs(dir) {
  for (const nombre of readdirSync(dir)) {
    const ruta = join(dir, nombre);
    if (statSync(ruta).isDirectory()) yield* archivosJs(ruta);
    else if (nombre.endsWith(".js")) yield ruta;
  }
}

let tocados = 0;
for (const ruta of archivosJs(PAQUETE)) {
  const antes = readFileSync(ruta, "utf8");
  const despues = antes.replace(SIN_EXTENSION, (todo, inicio, cierre) =>
    inicio.endsWith(".js") ? todo : `${inicio}.js${cierre}`,
  );
  if (despues !== antes) {
    writeFileSync(ruta, despues);
    tocados++;
  }
}

console.log(`imports arreglados en ${tocados} archivos`);
