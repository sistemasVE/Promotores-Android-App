package mx.valeexpress.promotores.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Los tres tamanos del avatar que usa la app. */
enum class TamanoAvatar(val lado: Dp) {
    LISTA(40.dp),
    BARRA(48.dp),
    PERFIL(72.dp),
}

/**
 * Circulo con las iniciales del prospecto.
 *
 * No lee en voz alta las iniciales: el nombre completo ya esta al lado en
 * cada sitio donde aparece, y repetirlo como "eme erre" solo estorba.
 */
@Composable
fun Avatar(
    iniciales: String,
    modifier: Modifier = Modifier,
    tamano: TamanoAvatar = TamanoAvatar.LISTA,
) {
    Box(
        modifier = modifier
            .size(tamano.lado)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = iniciales,
            style = when (tamano) {
                TamanoAvatar.PERFIL -> MaterialTheme.typography.headlineSmall
                else -> MaterialTheme.typography.titleMedium
            },
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
