package mx.valeexpress.promotores.datos

import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * El promotor que tiene la sesion.
 *
 * [telefono] es el de su cuenta (`/api/usuario/me`), no un WhatsApp
 * vinculado: el backend no tiene vinculacion de WhatsApp para promotores.
 */
data class Cuenta(
    val nombre: String,
    val telefono: String? = null,
    val correo: String? = null,
)

/** Las dos cifras de la tarjeta "Este mes" de la cuenta. */
data class CifrasDelMes(val cerrados: Int, val enProceso: Int)

/**
 * Cuenta los cerrados del mes y los que siguen en proceso, desde la lista de
 * prospectos: el backend no tiene un endpoint de metricas del promotor.
 *
 * - Cerrado: llego a Pedido (expediente aprobado) sin cerrarse en contra, y
 *   su ultimo cambio cae en el mes en curso. Es una aproximacion: la fecha es
 *   la del ultimo cambio de la solicitud, no la del dictamen, que la lista no
 *   trae. Sin fecha (datos de ejemplo) cuenta.
 * - En proceso: todavia no llega a Pedido y no se cerro en contra. No depende
 *   del mes: es lo que el promotor trae entre manos hoy.
 */
fun cifrasDelMes(
    prospectos: List<Prospecto>,
    ahora: ZonedDateTime = ZonedDateTime.now(),
): CifrasDelMes {
    val zona: ZoneId = ahora.zone
    val cerrados = prospectos.count { p ->
        p.paso == PasoEmbudo.PEDIDO &&
            p.seguimiento != Seguimiento.SIN_AVANCE &&
            (p.actualizado?.atZone(zona)?.let { it.year == ahora.year && it.month == ahora.month } ?: true)
    }
    val enProceso = prospectos.count { it.paso != PasoEmbudo.PEDIDO && it.seguimiento != Seguimiento.SIN_AVANCE }
    return CifrasDelMes(cerrados, enProceso)
}

/** Texto de un dato opcional en la ficha: lo que no se ha capturado se dice. */
fun String?.oSinCapturar(): String = this?.takeIf { it.isNotBlank() } ?: "Sin capturar"
