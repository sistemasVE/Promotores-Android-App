package mx.valeexpress.promotores.datos.remoto.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `GET /api/coordinacion/visitas?from&to&scope=mias` responde `{ visits }`
 * (`routes/visitasGp.routes.ts`); cada visita sale de `serializeVisit` en
 * `services/visits-serialization.ts`. snake_case, como el portal la recibe
 * antes de su `mapVisit`.
 */
@Serializable
data class ListaDeVisitasDto(val visits: List<VisitaDto> = emptyList())

@Serializable
data class VisitaDto(
    val id: String,
    @SerialName("application_id") val applicationId: String? = null,
    @SerialName("scheduled_date") val scheduledDate: String? = null,
    /** AGENDADA, EN_RUTA, EN_SITIO, COMPLETADA o CANCELADA. */
    @SerialName("visit_status") val visitStatus: String? = null,
    val confirmada: Boolean = false,
    val applicant: PersonaDeVisitaDto? = null,
    val direccion: DireccionDeVisitaDto? = null,
)

@Serializable
data class PersonaDeVisitaDto(
    val id: String? = null,
    val nombre: String? = null,
    val telefono: String? = null,
)

@Serializable
data class DireccionDeVisitaDto(
    val calle: String? = null,
    val numero: String? = null,
    val colonia: String? = null,
    val ciudad: String? = null,
    /** "calle numero, Col. colonia, CP cp, ciudad, estado", armado por el backend. */
    val texto: String? = null,
)
