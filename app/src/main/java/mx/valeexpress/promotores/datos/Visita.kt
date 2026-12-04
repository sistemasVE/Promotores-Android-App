package mx.valeexpress.promotores.datos

/** Estado de una visita agendada. */
enum class EstadoVisita(val etiqueta: String, val seguimiento: Seguimiento) {
    POR_CONFIRMAR("Por confirmar", Seguimiento.ME_TOCA),
    CONFIRMADA("Confirmada", Seguimiento.CERRADO),
    HECHA("Hecha", Seguimiento.CERRADO),
}

data class Visita(
    val id: String,
    /** La solicitud de la visita. Nula en una visita que no cuelga de un prospecto. */
    val prospectoId: String?,
    val nombre: String,
    val iniciales: String,
    val dia: String,
    val hora: String,
    val direccion: String,
    val estado: EstadoVisita,
    /** Cuando es, para ordenarlas. Nulo en los datos de ejemplo, que ya vienen en orden. */
    val momento: java.time.Instant? = null,
)

internal object VisitasDeEjemplo {
    val todas: List<Visita> = listOf(
        Visita(
            id = "v-001",
            prospectoId = "p-002",
            nombre = "Jose Luis Perez",
            iniciales = "JL",
            dia = "Manana, miercoles 2",
            hora = "9:30",
            direccion = "Calle Rosales 87, Centro",
            estado = EstadoVisita.POR_CONFIRMAR,
        ),
        Visita(
            id = "v-002",
            prospectoId = "p-001",
            nombre = "Maria Rodriguez",
            iniciales = "MR",
            dia = "Jueves 4 de diciembre",
            hora = "11:00",
            direccion = "Av. Alvaro Obregon 1245, Las Quintas",
            estado = EstadoVisita.CONFIRMADA,
        ),
        Visita(
            id = "v-003",
            prospectoId = "p-004",
            nombre = "Ricardo Felix",
            iniciales = "RF",
            dia = "Viernes 5 de diciembre",
            hora = "17:00",
            direccion = "Calle Juan Carrasco 15, Lomas",
            estado = EstadoVisita.CONFIRMADA,
        ),
    )
}
