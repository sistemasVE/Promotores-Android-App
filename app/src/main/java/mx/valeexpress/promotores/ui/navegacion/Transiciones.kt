package mx.valeexpress.promotores.ui.navegacion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry

/**
 * Como se pasa de una pantalla a otra.
 *
 * Sin esto el NavHost usa lo de la libreria: un fundido de 700 ms en cada
 * cambio, pestanas incluidas, que en el ZTE se sentia como si la app tardara
 * en contestar al toque.
 *
 *  - Entre pestanas de la pildora: solo un fundido corto. Son hermanas; no
 *    hay un "adelante" que contar.
 *  - Al abrir una ficha o una conversacion: entra desde la derecha con un
 *    desplazamiento corto y un fundido; al volver, al reves. Dice de donde
 *    viene sin cruzar la pantalla entera.
 *
 * Los specs salen del tema (DESIGN.md 3.4). Son los de efectos y no los
 * espaciales a proposito: los espaciales de `expressive()` rebotan, y una
 * pantalla entera que se pasa y regresa deja ver el hueco de atras.
 */
@Stable
class Transiciones internal constructor(
    private val fundidoRapido: FiniteAnimationSpec<Float>,
    private val fundido: FiniteAnimationSpec<Float>,
    private val desplazamiento: FiniteAnimationSpec<IntOffset>,
) {
    private val rutasDePestana = Destino.entries.map { it.ruta }.toSet()

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.entrePestanas(): Boolean =
        initialState.destination.route in rutasDePestana &&
            targetState.destination.route in rutasDePestana

    /** Lo que se recorre de lado: un decimo del ancho, no la pantalla entera. */
    private fun corto(ancho: Int) = ancho / 10

    val entrar: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (entrePestanas()) {
            fadeIn(fundidoRapido)
        } else {
            slideInHorizontally(desplazamiento) { corto(it) } + fadeIn(fundido)
        }
    }

    val salir: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (entrePestanas()) {
            fadeOut(fundidoRapido)
        } else {
            slideOutHorizontally(desplazamiento) { -corto(it) } + fadeOut(fundidoRapido)
        }
    }

    val volverEntrar: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (entrePestanas()) {
            fadeIn(fundidoRapido)
        } else {
            slideInHorizontally(desplazamiento) { -corto(it) } + fadeIn(fundido)
        }
    }

    val volverSalir: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (entrePestanas()) {
            fadeOut(fundidoRapido)
        } else {
            slideOutHorizontally(desplazamiento) { corto(it) } + fadeOut(fundidoRapido)
        }
    }
}

@Composable
fun rememberTransiciones(): Transiciones {
    val movimiento = MaterialTheme.motionScheme
    return remember(movimiento) {
        Transiciones(
            fundidoRapido = movimiento.fastEffectsSpec(),
            fundido = movimiento.defaultEffectsSpec(),
            desplazamiento = movimiento.defaultEffectsSpec(),
        )
    }
}
