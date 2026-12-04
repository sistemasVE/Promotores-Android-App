package mx.valeexpress.promotores.datos.remoto.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * El cuerpo de error del backend (`middleware/errorHandler.ts`):
 * `{ error, codigo, reintentable, requestId }`, o `{ message, codigo, campos }`
 * en los 400 de validacion de Zod.
 *
 * Se aceptan `error`, `message` y `mensaje` porque cada camino usa uno. El
 * `codigo` va como JsonElement: un endpoint viejo que mande otro tipo no debe
 * hacer que se pierda tambien el mensaje.
 */
@Serializable
data class ErrorDto(
    val error: String? = null,
    val message: String? = null,
    val mensaje: String? = null,
    val codigo: JsonElement? = null,
    val requestId: String? = null,
) {
    val texto: String? get() = (error ?: message ?: mensaje)?.takeIf { it.isNotBlank() }

    val clave: String? get() = (codigo as? JsonPrimitive)?.takeIf { it.isString }?.content
}
