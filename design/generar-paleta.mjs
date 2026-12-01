/**
 * Genera la paleta de la app desde un solo color semilla.
 *
 * Escribe tres archivos, siempre en la misma ejecución, para que los tokens de
 * Figma y los del código no puedan desincronizarse:
 *
 *   design/palette.json   los 48 roles por modo, más los esquemas de alto contraste
 *   design/tokens.json    lo que se importa a Figma como variables
 *   app/.../ui/theme/Color.kt   lo que consume la app
 *
 * Uso:
 *   cd design && npm install && node generar-paleta.mjs
 */
import {
  argbFromHex, hexFromArgb, Hct,
  SchemeVibrant, MaterialDynamicColors, themeFromSourceColor,
} from "@material/material-color-utilities";
import { writeFileSync, mkdirSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const SEMILLA = "#3b5ba9";
const ESTADOS_FUENTE = { accion: "#F9AB00", completo: "#1E8E3E" };
const PAQUETE = "mx.valeexpress.promotores";

const AQUI = dirname(fileURLToPath(import.meta.url));
const RAIZ = resolve(AQUI, "..");
const DIR_TEMA = resolve(RAIZ, "app/src/main/java", PAQUETE.replaceAll(".", "/"), "ui/theme");

/** Roles del constructor de ColorScheme de Compose, en su orden. */
const ROLES = [
  "primary", "onPrimary", "primaryContainer", "onPrimaryContainer", "inversePrimary",
  "secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer",
  "tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer",
  "background", "onBackground",
  "surface", "onSurface", "surfaceVariant", "onSurfaceVariant", "surfaceTint",
  "inverseSurface", "inverseOnSurface",
  "error", "onError", "errorContainer", "onErrorContainer",
  "outline", "outlineVariant", "scrim",
  "surfaceBright", "surfaceDim", "surfaceContainer",
  "surfaceContainerHigh", "surfaceContainerHighest",
  "surfaceContainerLow", "surfaceContainerLowest",
  "primaryFixed", "primaryFixedDim", "onPrimaryFixed", "onPrimaryFixedVariant",
  "secondaryFixed", "secondaryFixedDim", "onSecondaryFixed", "onSecondaryFixedVariant",
  "tertiaryFixed", "tertiaryFixedDim", "onTertiaryFixed", "onTertiaryFixedVariant",
];

const hct = Hct.fromInt(argbFromHex(SEMILLA));
const esquema = (oscuro, contraste) => {
  const s = new SchemeVibrant(hct, oscuro, contraste);
  return Object.fromEntries(
    ROLES.map(r => [r, hexFromArgb(MaterialDynamicColors[r].getArgb(s))]),
  );
};

const paleta = {
  semilla: SEMILLA,
  light: esquema(false, 0),
  dark: esquema(true, 0),
  lightHc: esquema(false, 1),
  darkHc: esquema(true, 1),
};

const tema = themeFromSourceColor(
  argbFromHex(SEMILLA),
  Object.entries(ESTADOS_FUENTE).map(([name, value]) => ({ name, value: argbFromHex(value), blend: true })),
);
paleta.estados = Object.fromEntries(tema.customColors.map(c => [
  c.color.name,
  {
    light: Object.fromEntries(Object.entries(c.light).map(([k, v]) => [k, hexFromArgb(v)])),
    dark: Object.fromEntries(Object.entries(c.dark).map(([k, v]) => [k, hexFromArgb(v)])),
  },
]));

// ---------- contraste ----------
const canal = h => [1, 3, 5].map(i => parseInt(h.slice(i, i + 2), 16) / 255);
const lineal = c => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
const luz = h => { const [r, g, b] = canal(h).map(lineal); return 0.2126 * r + 0.7152 * g + 0.0722 * b; };
const razon = (a, b) => { const [x, y] = [luz(a), luz(b)].sort((p, q) => q - p); return (x + 0.05) / (y + 0.05); };

const PARES = [
  ["onPrimary", "primary"], ["onPrimaryContainer", "primaryContainer"],
  ["onSecondaryContainer", "secondaryContainer"], ["onTertiaryContainer", "tertiaryContainer"],
  ["onSurface", "surface"], ["onSurfaceVariant", "surface"],
  ["onSurfaceVariant", "surfaceContainerHigh"], ["onSurface", "surfaceContainer"],
  ["onErrorContainer", "errorContainer"], ["outline", "surface"],
  ["primary", "surface"], ["onBackground", "background"],
];

const revision = [];
for (const modo of ["light", "dark"]) {
  for (const [fg, bg] of PARES) {
    revision.push({ modo, par: `${fg}/${bg}`, razon: +razon(paleta[modo][fg], paleta[modo][bg]).toFixed(2) });
  }
  for (const nombre of Object.keys(paleta.estados)) {
    const e = paleta.estados[nombre][modo];
    revision.push({ modo, par: `${nombre} on/container`, razon: +razon(e.onColorContainer, e.colorContainer).toFixed(2) });
  }
}
const bajos = revision.filter(r => r.razon < 4.5);

// ---------- escritura ----------
mkdirSync(DIR_TEMA, { recursive: true });

const mayus = s => s[0].toUpperCase() + s.slice(1);
const color = h => `Color(0xFF${h.slice(1).toUpperCase()})`;
const bloque = (modo, sufijo) => ROLES.map(r => `internal val ${mayus(r)}${sufijo} = ${color(paleta[modo][r])}`).join("\n");
const estado = (nombre, modo, campo) => color(paleta.estados[nombre][modo][campo]);

writeFileSync(resolve(DIR_TEMA, "Color.kt"), `package ${PAQUETE}.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Generado por design/generar-paleta.mjs desde la semilla ${SEMILLA}.
 * No lo edites a mano: vuelve a ejecutar el script.
 */

// ----- Claro -----
${bloque("light", "Claro")}

// ----- Oscuro -----
${bloque("dark", "Oscuro")}

// ----- Estados del expediente -----
// Fuera de ColorScheme a propósito: son vocabulario del negocio, no roles de Material.
internal val AccionClaro = ${estado("accion", "light", "colorContainer")}
internal val OnAccionClaro = ${estado("accion", "light", "onColorContainer")}
internal val AccionOscuro = ${estado("accion", "dark", "colorContainer")}
internal val OnAccionOscuro = ${estado("accion", "dark", "onColorContainer")}

internal val CompletoClaro = ${estado("completo", "light", "colorContainer")}
internal val OnCompletoClaro = ${estado("completo", "light", "onColorContainer")}
internal val CompletoOscuro = ${estado("completo", "dark", "colorContainer")}
internal val OnCompletoOscuro = ${estado("completo", "dark", "onColorContainer")}
`);

writeFileSync(resolve(AQUI, "palette.json"), JSON.stringify(paleta, null, 2));

writeFileSync(resolve(AQUI, "tokens.json"), JSON.stringify({
  descripcion: "Variables de Figma de ValeExpress Promotores. Fuente de verdad: DESIGN.md.",
  semilla: SEMILLA,
  colecciones: {
    color: {
      modos: ["Claro", "Oscuro"],
      variables: Object.fromEntries(ROLES.map(r => [r, { Claro: paleta.light[r], Oscuro: paleta.dark[r] }])),
    },
    estado: {
      modos: ["Claro", "Oscuro"],
      variables: Object.fromEntries(Object.keys(paleta.estados).flatMap(n => [
        [`${n}/container`, { Claro: paleta.estados[n].light.colorContainer, Oscuro: paleta.estados[n].dark.colorContainer }],
        [`${n}/on-container`, { Claro: paleta.estados[n].light.onColorContainer, Oscuro: paleta.estados[n].dark.onColorContainer }],
      ])),
    },
    forma: {
      modos: ["Único"],
      variables: { extraSmall: 4, small: 8, medium: 12, large: 16, largeIncreased: 20, extraLarge: 28, extraLargeIncreased: 32, extraExtraLarge: 48 },
    },
    espacio: {
      modos: ["Único"],
      variables: { xs: 4, s: 8, m: 12, l: 16, xl: 24, xxl: 32 },
    },
  },
  contraste: { pares: revision.length, bajo_aa: bajos },
}, null, 2));

console.log(`paleta: ${ROLES.length} roles x 4 esquemas`);
console.log(`contraste: ${revision.length} pares revisados, ${bajos.length} por debajo de 4.5`);
for (const b of bajos) console.log(`  ${b.modo} ${b.par} = ${b.razon}`);
