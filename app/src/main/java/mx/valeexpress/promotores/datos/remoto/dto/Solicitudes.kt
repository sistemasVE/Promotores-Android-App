package mx.valeexpress.promotores.datos.remoto.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Una solicitud de `GET /api/applications/status/TODOS`, que responde un
 * arreglo plano (`applications.controller.ts`, getApplicationsByStatus).
 *
 * `TODOS` es la union de las columnas del pipeline de promotoria
 * (`constants/promotoriaPipeline.ts`): un estado que no esta en ninguna
 * columna no llega. El ambito (solo las del promotor) lo pone el backend.
 *
 * Se leen solo los campos que la app usa; el resto (historial, score,
 * progreso de la etapa 2) se ignora.
 */
@Serializable
data class SolicitudDto(
    val id: String,
    val folio: String? = null,
    @SerialName("internal_status_id") val internalStatusId: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("has_active_visit") val tieneVisitaActiva: Boolean = false,
    val applicant: SolicitanteDto? = null,
    val documents: List<DocumentoDto> = emptyList(),
)

/**
 * El prospecto. La lista trae nombre, telefono y domicilio; el detalle
 * (`/solicitud/:id/detalle-completo`) agrega segundo nombre, segundo
 * apellido, nacimiento, CURP y genero.
 */
@Serializable
data class SolicitanteDto(
    val id: String? = null,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("second_name") val secondName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    @SerialName("second_last_name") val secondLastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    /** Fecha en ISO ("1988-03-14T00:00:00.000Z"): la columna es `date`. */
    @SerialName("birth_date") val birthDate: String? = null,
    val curp: String? = null,
    @SerialName("cat_applicant_gender") val genero: GeneroDto? = null,
    val addresses: List<DireccionDto> = emptyList(),
)

@Serializable
data class GeneroDto(val description: String? = null)

@Serializable
data class DireccionDto(
    val type: String? = null,
    val calle: String? = null,
    val numero: String? = null,
    @SerialName("calle_numero") val calleNumero: String? = null,
    val colonia: String? = null,
    val ciudad: String? = null,
    val estado: String? = null,
    val cp: String? = null,
    @SerialName("deleted_at") val deletedAt: String? = null,
)

/**
 * Un documento como lo resume la lista: `doc_type` crudo del catalogo
 * ("INE_FRENTE", "INE_REVERSO"...) y `status` ya reducido a ok/pending/error.
 */
@Serializable
data class DocumentoDto(
    @SerialName("doc_type") val docType: String? = null,
    val status: String? = null,
)

/** `GET /api/solicitud/:id/detalle-completo`: la solicitud con todo el prospecto. */
@Serializable
data class DetalleDeSolicitudDto(
    val id: String,
    val applicant: SolicitanteDto? = null,
)
