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
  alabastro: "#FAF8F5", // Blanco Alabastro
  piedra: "#F0EDE8",    // Gris Piedra Cálido
  petroleo: "#132A3A",  // Azul Petróleo Profundo
  salvia: "#E3EFEA",    // Verde Salvia Apagado
  terracota: "#E85D4A", // Terracota / Coral
  ambar: "#F2A93B",     // Ámbar Dorado
  esmeralda: "#1B9C6E", // Esmeralda Vivo
};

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
const petroleo = hct(MARCA.petroleo);
const salvia = hct(MARCA.salvia);
const esmeralda = hct(MARCA.esmeralda);
const terracota = hct(MARCA.terracota);
const ambar = hct(MARCA.ambar);
const alabastro = hct(MARCA.alabastro);

/**
 * Cada color de marca aporta su matiz; la croma se sube donde el color es
 * demasiado apagado para sostener una escala tonal entera.
 *
 * Los neutros toman el matiz cálido del alabastro, que es lo que hace que el
 * fondo se sienta papel y no pantalla.
 */
const paletas = {
  primary: TonalPalette.fromHueAndChroma(petroleo.hue, Math.max(petroleo.chroma, 24)),
  secondary: TonalPalette.fromHueAndChroma(salvia.hue, 14),
  tertiary: TonalPalette.fromHueAndChroma(esmeralda.hue, 32),
  neutral: TonalPalette.fromHueAndChroma(alabastro.hue, 5),
  neutralVariant: TonalPalette.fromHueAndChroma(alabastro.hue, 9),
  error: TonalPalette.fromHueAndChroma(terracota.hue, Math.max(terracota.chroma, 56)),
  ambar: TonalPalette.fromHueAndChroma(ambar.hue, Math.max(ambar.chroma, 56)),
};

const esquema = (oscuro, contraste) => {
  const s = new DynamicScheme({
    sourceColorHct: petroleo,
    variant: Variant.VIBRANT,
    contrastLevel: contraste,
    isDark: oscuro,
    primaryPalette: paletas.primary,
    secondaryPalette: paletas.secondary,
    tertiaryPalette: paletas.tertiary,
    neutralPalette: paletas.neutral,
    neutralVariantPalette: paletas.neutralVariant,
    errorPalette: paletas.error,
  });
  return Object.fromEntries(ROLES.map(r => [r, hexFromArgb(MaterialDynamicColors[r].getArgb(s))]));
};

const tono = (pal, t) => hexFromArgb(paletas[pal].tone(t));

// ------------------------------------------------- los colores de marca
// Cada override pone un color de la paleta del cliente donde de verdad se ve.
const fijaClaro = {
  primary: MARCA.petroleo,
  onPrimary: MARCA.alabastro,
  primaryContainer: MARCA.salvia,
  onPrimaryContainer: MARCA.petroleo,
  secondaryContainer: MARCA.piedra,
  onSecondaryContainer: MARCA.petroleo,
  surface: MARCA.alabastro,
  background: MARCA.alabastro,
  surfaceBright: MARCA.alabastro,
  surfaceContainerLowest: "#ffffff",
  surfaceContainerLow: "#f7f4f0",
  surfaceContainer: MARCA.piedra,
  tertiary: tono("tertiary", 38),
  tertiaryContainer: tono("tertiary", 90),
  onTertiaryContainer: tono("tertiary", 25),
  error: tono("error", 42),
};

const fijaOscuro = {
  primary: tono("primary", 82),
  onPrimary: MARCA.petroleo,
  primaryContainer: tono("primary", 30),
  onPrimaryContainer: MARCA.salvia,
  inversePrimary: MARCA.petroleo,
  tertiary: tono("tertiary", 72),
  error: MARCA.terracota,
};

const paleta = {
  marca: MARCA,
  light: { ...esquema(false, 0), ...fijaClaro },
  dark: { ...esquema(true, 0), ...fijaOscuro },
  lightHc: esquema(false, 1),
  darkHc: esquema(true, 1),
};

// Los estados del expediente y los acentos.
//
// Los chips llevan contenedor claro y texto oscuro, que es lo único que
// sostiene 4.5:1 con texto de 12sp. Los colores vivos de la marca viven en
// los acentos, donde se usan en superficies grandes o en trazos, y ahí basta
// con 3:1.
paleta.estados = {
  accion: {
    light: { colorContainer: tono("ambar", 90), onColorContainer: tono("ambar", 28) },
    dark: { colorContainer: tono("ambar", 30), onColorContainer: tono("ambar", 90) },
  },
  completo: {
    light: { colorContainer: tono("tertiary", 90), onColorContainer: tono("tertiary", 25) },
    dark: { colorContainer: tono("tertiary", 30), onColorContainer: tono("tertiary", 90) },
  },
};

paleta.acentos = {
  esmeralda: { light: MARCA.esmeralda, dark: tono("tertiary", 72) },
  ambar: { light: MARCA.ambar, dark: tono("ambar", 72) },
  terracota: { light: MARCA.terracota, dark: tono("error", 72) },
};

// ------------------------------------------------------------ contraste
const canal = h => [1, 3, 5].map(i => parseInt(h.slice(i, i + 2), 16) / 255);
const lineal = c => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
const luz = h => { const [r, g, b] = canal(h).map(lineal); return 0.2126 * r + 0.7152 * g + 0.0722 * b; };
const razon = (a, b) => { const [x, y] = [luz(a), luz(b)].sort((p, q) => q - p); return (x + 0.05) / (y + 0.05); };

/**
 * Cada par con el minimo que le toca: 4.5 para texto, 3 para bordes y para
 * cualquier cosa que solo tiene que distinguirse de su fondo.
 */
const PARES = [
  ["onPrimary", "primary", 4.5], ["onPrimaryContainer", "primaryContainer", 4.5],
  ["onSecondaryContainer", "secondaryContainer", 4.5], ["onTertiaryContainer", "tertiaryContainer", 4.5],
  ["onSurface", "surface", 4.5], ["onSurfaceVariant", "surface", 4.5],
  ["onSurfaceVariant", "surfaceContainerHigh", 4.5], ["onSurface", "surfaceContainer", 4.5],
  ["onErrorContainer", "errorContainer", 4.5], ["outline", "surface", 3],
  ["primary", "surface", 4.5], ["onBackground", "background", 4.5],
  ["primary", "surfaceContainer", 4.5], ["onSurfaceVariant", "surfaceContainerLow", 4.5],
  ["outlineVariant", "surface", 1.5],
];

const revision = [];
for (const modo of ["light", "dark"]) {
  for (const [fg, bg, minimo] of PARES) {
    revision.push({ modo, par: `${fg}/${bg}`, razon: +razon(paleta[modo][fg], paleta[modo][bg]).toFixed(2), minimo });
  }
  for (const nombre of Object.keys(paleta.estados)) {
    const e = paleta.estados[nombre][modo];
    revision.push({ modo, par: `${nombre} on/container`, razon: +razon(e.onColorContainer, e.colorContainer).toFixed(2), minimo: 4.5 });
  }
  // Los acentos se miden en su uso real. El ambar es fondo, nunca trazo: se
  // comprueba contra el texto que lleva encima.
  for (const [nombre, v] of Object.entries(paleta.acentos)) {
    const sobreFondo = nombre === "ambar";
    revision.push({
      modo,
      par: sobreFondo ? `texto sobre acento ${nombre}` : `acento ${nombre}/surface`,
      razon: +razon(sobreFondo ? MARCA.petroleo : v[modo], sobreFondo ? v[modo] : paleta[modo].surface).toFixed(2),
      minimo: sobreFondo ? 4.5 : 3,
    });
  }
}
const bajos = revision.filter(r => r.razon < r.minimo);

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
${Object.entries(MARCA).map(([n, h]) => ` * ${n.padEnd(10)} ${h}`).join("\n")}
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

// ----- Acentos -----
// Los colores vivos de la marca. Para trazos, iconos y superficies grandes:
// no sostienen 4.5:1 con texto pequeno encima.
${Object.entries(paleta.acentos).map(([n, v]) => `internal val ${mayus(n)}Claro = ${color(v.light)}\ninternal val ${mayus(n)}Oscuro = ${color(v.dark)}`).join("\n")}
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
      variables: {
        ...Object.fromEntries(Object.keys(paleta.estados).flatMap(n => [
          [`${n}/container`, { Claro: paleta.estados[n].light.colorContainer, Oscuro: paleta.estados[n].dark.colorContainer }],
          [`${n}/on-container`, { Claro: paleta.estados[n].light.onColorContainer, Oscuro: paleta.estados[n].dark.onColorContainer }],
        ])),
        ...Object.fromEntries(Object.entries(paleta.acentos).map(([n, v]) => [`acento/${n}`, { Claro: v.light, Oscuro: v.dark }])),
      },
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

console.log(`marca: ${Object.entries(MARCA).map(([n, h]) => n + " " + h).join(", ")}`);
console.log(`paleta: ${ROLES.length} roles x 4 esquemas, ${Object.keys(paleta.acentos).length} acentos`);
console.log(`contraste: ${revision.length} pares revisados, ${bajos.length} por debajo del minimo`);
for (const b of bajos) console.log(`  ${b.modo} ${b.par} = ${b.razon} (minimo ${b.minimo})`);
