package mx.valeexpress.promotores.datos.remoto.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Los tipos que viajan por la red. Vale para todo `datos/remoto/dto/`:
 *
 * Copian la forma del backend y no la del diseno, con sus nombres de JSON
 * aunque chirrien en Kotlin. Asi, cuando el backend cambie un campo, el error
 * aparece aqui y no tres capas arriba. No salen de `datos/remoto`: los
 * mapeadores los convierten a los modelos de las pantallas.
 *
 * Todo campo es opcional con valor por defecto: el backend agrega campos sin
 * avisar y omite los nulos en unas respuestas y no en otras.
 *
 * Verificado contra apps/backend/src de capitalcontinental (main, 2026-12-03).
 */

/** `POST /api/login`. El backend pide `email`. */
@Serializable
data class PeticionLogin(val email: String, val password: String)

/** `POST /api/2fa/validate`: el `temp_token` del login y el codigo TOTP de 6 digitos. */
@Serializable
data class PeticionValidar2fa(
    @SerialName("temp_token") val tempToken: String,
    val token: String,
)

/**
 * La respuesta del login y de la validacion del 2FA (`auth.controller.ts`).
 *
 * Tiene dos formas: con token y usuario, o con `require_2fa` y `temp_token`.
 * Un solo tipo con todo opcional en vez de dos: quien la lee mira
 * [require2fa] y sabe cual llego.
 */
@Serializable
data class RespuestaLogin(
    val mensaje: String? = null,
    val token: String? = null,
    val usuario: UsuarioDto? = null,
    @SerialName("require_2fa") val require2fa: Boolean = false,
    @SerialName("temp_token") val tempToken: String? = null,
)

/**
 * El usuario, tal como lo mandan el login y `GET /api/usuario/me`.
 *
 * El login manda `name`/`nombre` (los dos con el nombre de pila), `rol` y
 * `role_id`. `usuario/me` manda `first_name`, `last_name`, `email` y
 * `phone`. Cada respuesta trae su mitad.
 */
@Serializable
data class UsuarioDto(
    val id: String? = null,
    val name: String? = null,
    val nombre: String? = null,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    val email: String? = null,
    val phone: String? = null,
    /** El nombre del rol en `cat_roles`: "Promotor", "Gerente_Promotor"... */
    val rol: String? = null,
    @SerialName("role_id") val roleId: Int? = null,
)
