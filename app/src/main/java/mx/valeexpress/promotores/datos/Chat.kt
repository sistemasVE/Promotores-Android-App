package mx.valeexpress.promotores.datos

/**
 * Una conversacion de WhatsApp tal como la lista la app.
 *
 * [prospectoId] es nulo cuando el numero escribio pero todavia no esta dado
 * de alta: esa es justo la fila que ofrece guardarlo.
 *
 * [ventanaAbierta] es la ventana de 24 h de WhatsApp: cerrada, el texto libre
 * rebota y solo pasa una plantilla oficial, que la app todavia no manda.
 */
data class Chat(
    val id: String,
    val nombre: String,
    val iniciales: String,
    val ultimoMensaje: String,
    val hora: String,
    val sinLeer: Int,
    val etapa: String?,
    val seguimiento: Seguimiento,
    val prospectoId: String?,
    val ventanaAbierta: Boolean = true,
)

internal object ChatsDeEjemplo {
    val todos: List<Chat> = listOf(
        Chat(
            id = "c-001",
            nombre = "Maria Rodriguez",
            iniciales = "MR",
            ultimoMensaje = "Ya le mande la foto del frente",
            hora = "10:42",
            sinLeer = 2,
            etapa = "Falta INE reverso",
            seguimiento = Seguimiento.ME_TOCA,
            prospectoId = "p-001",
        ),
        Chat(
            id = "c-002",
            nombre = "Jose Luis Perez",
            iniciales = "JL",
            ultimoMensaje = "A que hora pasa manana a la visita?",
            hora = "10:15",
            sinLeer = 2,
            etapa = "Confirmar visita",
            seguimiento = Seguimiento.ME_TOCA,
            prospectoId = "p-002",
        ),
        Chat(
            id = "c-003",
            nombre = "+52 667 213 4490",
            iniciales = "+5",
            ultimoMensaje = "Hola, vi el anuncio de ValeExpress y quiero vender",
            hora = "9:58",
            sinLeer = 2,
            etapa = "Sin prospecto",
            seguimiento = Seguimiento.SIN_AVANCE,
            prospectoId = null,
        ),
        Chat(
            id = "c-004",
            nombre = "Ana Cecilia Gamez",
            iniciales = "AC",
            ultimoMensaje = "Tu: Ya mandamos su solicitud al buro",
            hora = "9:30",
            sinLeer = 0,
            etapa = null,
            seguimiento = Seguimiento.ESPERA_A_OTRO,
            prospectoId = "p-003",
        ),
        Chat(
            id = "c-005",
            nombre = "Ricardo Felix",
            iniciales = "RF",
            ultimoMensaje = "Gracias, quedo al pendiente",
            hora = "Ayer",
            sinLeer = 0,
            etapa = null,
            seguimiento = Seguimiento.ESPERA_A_OTRO,
            prospectoId = "p-004",
        ),
        Chat(
            id = "c-006",
            nombre = "Guadalupe Inzunza",
            iniciales = "GI",
            ultimoMensaje = "Tu: Su expediente quedo aprobado, felicidades",
            hora = "Ayer",
            sinLeer = 0,
            etapa = null,
            seguimiento = Seguimiento.CERRADO,
            prospectoId = "p-005",
        ),
    )
}
