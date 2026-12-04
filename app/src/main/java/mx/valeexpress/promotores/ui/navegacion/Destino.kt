package mx.valeexpress.promotores.ui.navegacion

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat as ChatContorno
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Group
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Los cuatro destinos de la pildora flotante.
 *
 * Son las cuatro cosas que el promotor hace en un dia. Si hiciera falta una
 * quinta, el sitio donde discutirlo es este enum y no la barra: la barra solo
 * recorre [entries].
 */
enum class Destino(
    val ruta: String,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector,
) {
    // El icono de chat va en su version AutoMirrored: la burbuja apunta al
    // otro lado en arabe y en hebreo, y el sistema ya sabe voltearla.
    CHATS("chats", "Chats", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.ChatContorno),
    PROSPECTOS("prospectos", "Prospectos", Icons.Filled.Group, Icons.Outlined.Group),
    VISITAS("visitas", "Visitas", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    PERFIL("perfil", "Perfil", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
}

/**
 * Rutas que no viven en la barra.
 *
 * Los ids van escapados: el de un chat sin prospecto es `tel:<digitos>`, y
 * Navigation los devuelve ya decodificados en los argumentos.
 */
object Rutas {
    const val CONVERSACION = "conversacion/{chatId}"
    const val PERFIL_PROSPECTO = "prospecto/{prospectoId}"
    const val BURO = "buro/{prospectoId}"

    fun conversacion(chatId: String) = "conversacion/${Uri.encode(chatId)}"
    fun perfilProspecto(prospectoId: String) = "prospecto/${Uri.encode(prospectoId)}"
    fun buro(prospectoId: String) = "buro/${Uri.encode(prospectoId)}"
}
