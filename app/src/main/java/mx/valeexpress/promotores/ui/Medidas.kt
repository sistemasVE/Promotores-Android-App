package mx.valeexpress.promotores.ui

import androidx.compose.ui.unit.dp

/**
 * Espacios de la app, el equivalente en codigo de la coleccion `Medida` de
 * Figma. Un `16.dp` escrito a mano dentro de una pantalla es un bug: si
 * manana el ritmo cambia, tiene que cambiar en un solo sitio.
 *
 * Los radios no estan aqui: los pone `MaterialTheme.shapes`, que ya es la
 * escala de ocho formas de M3 Expressive.
 */
object Espacio {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val lPlus = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxlPlus = 40.dp
}
