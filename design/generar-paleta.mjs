/**
 * Genera la paleta de la app desde los colores de marca.
 *
 * Los cinco colores de MARCA mandan: se colocan tal cual en los roles donde
 * se ven, y el resto de los 48 roles de Material se derivan de sus paletas
 * tonales. Así la app tiene el color del cliente y, a la vez, los roles que
 * los componentes de Material necesitan.
 *
 * Escribe tres archivos en la misma ejecución, para que los tokens de Figma y
 * los del código no puedan desincronizarse:
 *
 *   design/palette.json          los 48 roles por modo
 *   design/tokens.json           lo que se importa a Figma como variables
 *   app/.../ui/theme/Color.kt    lo que consume la app
 *
 * Uso:
 *   cd design && npm install && node generar-paleta.mjs
 */
import {
  argbFromHex, hexFromArgb, Hct, TonalPalette,
  DynamicScheme, Variant, MaterialDynamicColors,
} from "@material/material-color-utilities";
import { writeFileSync, mkdirSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

// ---------------------------------------------------------------- marca
const MARCA = {
  bosque: "#114232",  // Verde Bosque Profundo
  lima: "#68D358",    // Verde Lima Vibrante
  menta: "#D5EFE5",   // Verde Menta Claro
  blanco: "#FFFFFF",  // Blanco Puro
  pizarra: "#4A5568", // Gris Pizarra
};

/** Color de aviso. Fuera de la gama verde a propósito: marca "te toca a ti". */
const AVISO = "#B86E00";

const PAQUETE = "mx.valeexpress.promotores";
const AQUI = dirname(fileURLToPath(import.meta.url));
const DIR_TEMA = resolve(AQUI, "..", "app/src/main/java", PAQUETE.replaceAll(".", "/"), "ui/theme");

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

// -------------------------------------------------------------- paletas
const hct = (hex) => Hct.fromInt(argbFromHex(hex));
const bosque = hct(MARCA.bosque);
const lima = hct(MARCA.lima);
const pizarra = hct(MARCA.pizarra);

/**
 * El bosque es muy oscuro y poco saturado (tono 24, croma 21). Su paleta tonal
 * se construye con su matiz y una croma algo mayor, para que los tonos claros
 * no salgan lavados.
 */
const paletas = {
  primary: TonalPalette.fromHueAndChroma(bosque.hue, Math.max(bosque.chroma, 36)),
  secondary: TonalPalette.fromHueAndChroma(bosque.hue, 16),
  tertiary: TonalPalette.fromHueAndChroma(lima.hue, Math.max(lima.chroma, 48)),
  neutral: TonalPalette.fromHueAndChroma(bosque.hue, 5),
  neutralVariant: TonalPalette.fromHueAndChroma(pizarra.hue, 10),
};

const esquema = (oscuro, contraste) => {
  const s = new DynamicScheme({
    sourceColorHct: bosque,
    variant: Variant.VIBRANT,
    contrastLevel: contraste,
    isDark: oscuro,
    primaryPalette: paletas.primary,
    secondaryPalette: paletas.secondary,
    tertiaryPalette: paletas.tertiary,
    neutralPalette: paletas.neutral,
    neutralVariantPalette: paletas.neutralVariant,
  });
  return Object.fromEntries(ROLES.map(r => [r, hexFromArgb(MaterialDynamicColors[r].getArgb(s))]));
};

// ------------------------------------------------- los colores de marca
// Cada override pone un color de la paleta del cliente donde de verdad se ve.
const fijaClaro = {
  primary: MARCA.bosque,
  onPrimary: MARCA.blanco,
  primaryContainer: MARCA.menta,
  onPrimaryContainer: MARCA.bosque,
  secondaryContainer: MARCA.menta,
  onSecondaryContainer: MARCA.bosque,
  onSurfaceVariant: MARCA.pizarra,
  surfaceContainerLowest: MARCA.blanco,
  tertiary: hexFromArgb(paletas.tertiary.tone(35)),
  tertiaryContainer: MARCA.lima,
  onTertiaryContainer: MARCA.bosque,
};

const fijaOscuro = {
  primary: MARCA.lima,
  onPrimary: MARCA.bosque,
  primaryContainer: hexFromArgb(paletas.primary.tone(28)),
  onPrimaryContainer: MARCA.menta,
  inversePrimary: MARCA.bosque,
  tertiaryContainer: hexFromArgb(paletas.tertiary.tone(30)),
  onTertiaryContainer: MARCA.lima,
};

const paleta = {
  marca: MARCA,
  light: { ...esquema(false, 0), ...fijaClaro },
  dark: { ...esquema(true, 0), ...fijaOscuro },
  lightHc: esquema(false, 1),
  darkHc: esquema(true, 1),
};

// Los estados del expediente. El de aviso no se armoniza con el verde: su
// trabajo es destacar sobre él.
const avisoHct = hct(AVISO);
const avisoPal = TonalPalette.fromHueAndChroma(avisoHct.hue, Math.max(avisoHct.chroma, 60));
paleta.estados = {
  accion: {
    light: { colorContainer: hexFromArgb(avisoPal.tone(90)), onColorContainer: hexFromArgb(avisoPal.tone(25)) },
    dark: { colorContainer: hexFromArgb(avisoPal.tone(30)), onColorContainer: hexFromArgb(avisoPal.tone(90)) },
  },
  completo: {
    light: { colorContainer: MARCA.lima, onColorContainer: MARCA.bosque },
    dark: { colorContainer: hexFromArgb(paletas.tertiary.tone(30)), onColorContainer: MARCA.lima },
  },
};

// ------------------------------------------------------------ contraste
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
  ["primary", "surfaceContainer"], ["onSurfaceVariant", "surfaceContainerLow"],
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

// ------------------------------------------------------------ escritura
mkdirSync(DIR_TEMA, { recursive: true });

const mayus = s => s[0].toUpperCase() + s.slice(1);
const color = h => `Color(0xFF${h.slice(1).toUpperCase()})`;
const bloque = (modo, sufijo) => ROLES.map(r => `internal val ${mayus(r)}${sufijo} = ${color(paleta[modo][r])}`).join("\n");
const estado = (n, modo, campo) => color(paleta.estados[n][modo][campo]);

writeFileSync(resolve(DIR_TEMA, "Color.kt"), `package ${PAQUETE}.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Generado por design/generar-paleta.mjs desde los colores de marca.
 * No lo edites a mano: vuelve a ejecutar el script.
 *
 * Verde Bosque Profundo ${MARCA.bosque} - Verde Lima Vibrante ${MARCA.lima}
 * Verde Menta Claro ${MARCA.menta} - Blanco Puro ${MARCA.blanco} - Gris Pizarra ${MARCA.pizarra}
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
  marca: MARCA,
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
      modos: ["Unico"],
      variables: { extraSmall: 4, small: 8, medium: 12, large: 16, largeIncreased: 20, extraLarge: 28, extraLargeIncreased: 32, extraExtraLarge: 48 },
    },
    espacio: {
      modos: ["Unico"],
      variables: { xs: 4, s: 8, m: 12, l: 16, xl: 24, xxl: 32 },
    },
  },
  contraste: { pares: revision.length, bajo_aa: bajos },
}, null, 2));

console.log(`marca: ${Object.values(MARCA).join(" ")}`);
console.log(`paleta: ${ROLES.length} roles x 4 esquemas`);
console.log(`contraste: ${revision.length} pares revisados, ${bajos.length} por debajo de 4.5`);
for (const b of bajos) console.log(`  ${b.modo} ${b.par} = ${b.razon}`);
