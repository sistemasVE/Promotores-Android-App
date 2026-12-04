package mx.valeexpress.promotores.datos.remoto.dto

import kotlinx.serialization.Serializable

/**
 * `GET /api/whatsapp/conversaciones` responde `{ items: [...] }`
 * (`whatsapp-inbox.controller.ts`). El ambito lo pone el backend: un promotor
 * solo recibe los hilos de solicitudes donde es el promotor asignado.
 */
@Serializable
data class ListaDeConversacionesDto(val items: List<ConversacionDto> = emptyList())

/**
 * Un hilo de la bandeja (`ConversacionResumen` en
 * `whatsapp-conversations.service.ts`).
 *
 * [id] es el id del prospecto (applicant) o `tel:<10 digitos>` si el numero
 * no esta dado de alta. La etapa del expediente NO viene: se cruza con la
 * lista de prospectos por [applicationId].
 */
@Serializable
data class ConversacionDto(
    val id: String,
    val applicantId: String? = null,
    val applicationId: String? = null,
    val phone: String = "",
    val nombre: String? = null,
    val ultimoMensaje: String? = null,
    /** ISO 8601 en UTC, como lo serializa Express. */
    val ultimoMensajeAt: String? = null,
    /** "INBOUND" u "OUTBOUND". */
    val ultimaDireccion: String? = null,
    val noLeidos: Int = 0,
    /** Ventana de 24 h de Meta: si esta cerrada, el texto libre rebota. */
    val ventanaAbierta: Boolean = false,
    val opuestoMarketing: Boolean = false,
)

/** `GET /api/whatsapp/conversaciones/:id` responde el hilo en orden cronologico. */
@Serializable
data class HiloDto(
    val conversacion: ConversacionDto? = null,
    val mensajes: List<MensajeDto> = emptyList(),
)

@Serializable
data class MensajeDto(
    val id: String,
    /** "INBOUND" (del prospecto) u "OUTBOUND" (del promotor o de una plantilla). */
    val direction: String = "",
    /** "text", "image", "document", "audio"... */
    val type: String = "text",
    val body: String? = null,
    val mediaMime: String? = null,
    /** El acuse de Meta del saliente: "sent", "delivered", "read", "failed". */
    val status: String? = null,
    val waTimestamp: String? = null,
    val createdAt: String? = null,
)

/** `POST /api/whatsapp/conversaciones/:id/mensajes`. */
@Serializable
data class PeticionMensaje(val mensaje: String)
