package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.valeexpress.promotores.datos.EstadoDeCarga
import mx.valeexpress.promotores.ui.Espacio
import mx.valeexpress.promotores.ui.theme.LocalAcentos

/**
 * Los cuatro estados de una pantalla de lista (DESIGN.md, regla 6): con
 * datos, vacia, cargando y con error. Y el caso aparte de campo: con datos
 * viejos y sin red, se siguen viendo con una franja arriba.
 *
 * Tirar hacia abajo recarga en los cuatro. El indicador de recarga solo sale
 * cuando el promotor tiro: la recarga al entrar a la pantalla no lo pinta,
 * porque lo que ya se ve sigue siendo valido.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoConCarga(
    carga: EstadoDeCarga,
    hayDatos: Boolean,
    alRecargar: () -> Unit,
    vacio: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit,
) {
    var tirando by remember { mutableStateOf(false) }
    LaunchedEffect(carga) { if (carga !is EstadoDeCarga.Cargando) tirando = false }

    PullToRefreshBox(
        isRefreshing = tirando && carga is EstadoDeCarga.Cargando,
        onRefresh = {
            tirando = true
            alRecargar()
        },
        modifier = modifier.fillMaxSize(),
    ) {
        when {
            hayDatos -> Column(modifier = Modifier.fillMaxSize()) {
                if (carga is EstadoDeCarga.ConError) {
                    FranjaAccion(
                        mensaje = carga.mensaje,
                        accion = "Reintentar",
                        alPulsar = alRecargar,
                        modifier = Modifier.padding(horizontal = Espacio.l, vertical = Espacio.xs),
                    )
                }
                contenido()
            }
            carga is EstadoDeCarga.Cargando -> Esqueletos()
            carga is EstadoDeCarga.ConError -> Desplazable { PantallaDeError(carga.mensaje, alRecargar) }
            else -> Desplazable { vacio() }
        }
    }
}

/** Tirar para recargar necesita algo que se desplace, aunque sea un mensaje solo. */
@Composable
private fun Desplazable(contenido: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) { contenido() }
}

/**
 * Filas grises con la forma de una fila real: avatar y dos lineas. Dice
 * "cargando" sin mover la pantalla cuando llega el contenido.
 */
@Composable
fun Esqueletos(filas: Int = 6) {
    val gris = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(horizontal = Espacio.l, vertical = Espacio.s))
            .semantics { contentDescription = "Cargando" },
        verticalArrangement = Arrangement.spacedBy(Espacio.l),
    ) {
        repeat(filas) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Espacio.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(TamanoAvatar.LISTA.lado)
                        .clip(CircleShape)
                        .background(gris),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Espacio.s),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.6f)
                            .height(14.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(gris),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth(0.9f)
                            .height(12.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(gris),
                    )
                }
            }
        }
    }
}

/** Que paso, en una frase, y el boton para reintentar. */
@Composable
fun PantallaDeError(mensaje: String, alReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Espacio.xl, vertical = Espacio.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Espacio.l),
    ) {
        Icon(
            imageVector = Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = LocalAcentos.current.terracota,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Button(onClick = alReintentar) { Text("Reintentar") }
    }
}

/** Icono grande y la frase que dice que pasara cuando haya datos. */
@Composable
fun PantallaVacia(icono: ImageVector, mensaje: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Espacio.xl, vertical = Espacio.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Espacio.l),
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(64.dp),
        )
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
