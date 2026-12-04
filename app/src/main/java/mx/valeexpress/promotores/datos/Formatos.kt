package mx.valeexpress.promotores.datos

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

/*
 * Fechas, horas y telefonos como los lee el promotor.
 *
 * Con nombres de dia y mes propios y no con el Locale del telefono: el de
 * es-MX abrevia "nov." con punto en unas versiones de Android y sin el en
 * otras, y los datos de ejemplo y Figma escriben sin tildes ("miercoles").
 * Todo recibe el "ahora" de fuera para que las pruebas no dependan del reloj.
 */

private val MESES = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
)

private val DIAS = mapOf(
    DayOfWeek.MONDAY to "lunes",
    DayOfWeek.TUESDAY to "martes",
    DayOfWeek.WEDNESDAY to "miercoles",
    DayOfWeek.THURSDAY to "jueves",
    DayOfWeek.FRIDAY to "viernes",
    DayOfWeek.SATURDAY to "sabado",
    DayOfWeek.SUNDAY to "domingo",
)

/** Un instante ISO 8601 del backend ("2026-12-03T17:42:00.000Z"), o null si no se puede leer. */
fun instanteDe(iso: String?): Instant? =
    iso?.takeIf { it.isNotBlank() }?.let {
        try {
            Instant.parse(it)
        } catch (e: DateTimeParseException) {
            null
        }
    }

/**
 * Una fecha sin hora del backend. Las columnas `date` llegan como medianoche
 * UTC ("1988-03-14T00:00:00.000Z"): se toma el dia tal cual, sin pasarlo a la
 * zona del telefono, o en Mexico saldria el dia anterior.
 */
fun fechaDe(iso: String?): LocalDate? =
    iso?.takeIf { it.length >= 10 }?.let {
        try {
            LocalDate.parse(it.substring(0, 10))
        } catch (e: DateTimeParseException) {
            null
        }
    }

/** "9:58". */
fun horaDe(momento: ZonedDateTime): String = "${momento.hour}:${momento.minute.toString().padStart(2, '0')}"

/** La marca de tiempo de una fila de chat: la hora si es de hoy, "Ayer", o "28 nov". */
fun marcaDeTiempo(instante: Instant?, ahora: ZonedDateTime): String {
    if (instante == null) return ""
    val momento = instante.atZone(ahora.zone)
    val dias = ahora.toLocalDate().toEpochDay() - momento.toLocalDate().toEpochDay()
    return when (dias) {
        0L -> horaDe(momento)
        1L -> "Ayer"
        else -> "${momento.dayOfMonth} ${MESES[momento.monthValue - 1].take(3)}"
    }
}

/** El separador de dia dentro de una conversacion: "Hoy", "Ayer" o "Jueves 4 de diciembre". */
fun diaDeConversacion(fecha: LocalDate, hoy: LocalDate): String = when (hoy.toEpochDay() - fecha.toEpochDay()) {
    0L -> "Hoy"
    1L -> "Ayer"
    else -> diaLargo(fecha, hoy)
}

/** El encabezado de un dia de visitas: "Hoy, jueves 4", "Manana, viernes 5" o "Lunes 8 de diciembre". */
fun diaDeVisita(fecha: LocalDate, hoy: LocalDate): String = when (fecha.toEpochDay() - hoy.toEpochDay()) {
    0L -> "Hoy, ${DIAS.getValue(fecha.dayOfWeek)} ${fecha.dayOfMonth}"
    1L -> "Manana, ${DIAS.getValue(fecha.dayOfWeek)} ${fecha.dayOfMonth}"
    else -> diaLargo(fecha, hoy)
}

/** "Jueves 4 de diciembre", y el ano solo si no es el de hoy. */
private fun diaLargo(fecha: LocalDate, hoy: LocalDate): String {
    val dia = DIAS.getValue(fecha.dayOfWeek).replaceFirstChar { it.uppercaseChar() }
    val ano = if (fecha.year != hoy.year) " de ${fecha.year}" else ""
    return "$dia ${fecha.dayOfMonth} de ${MESES[fecha.monthValue - 1]}$ano"
}

/** "14 mar 1988", como la ficha muestra la fecha de nacimiento. */
fun fechaCorta(fecha: LocalDate): String = "${fecha.dayOfMonth} ${MESES[fecha.monthValue - 1].take(3)} ${fecha.year}"

/**
 * "+52 667 104 2231". El backend guarda el telefono de varias formas (10
 * digitos, con 52, con el 521 de WhatsApp); lo que no se reconoce se deja
 * tal cual en vez de partirlo mal.
 */
fun telefonoLegible(crudo: String?): String {
    if (crudo.isNullOrBlank()) return ""
    val digitos = crudo.filter { it.isDigit() }
    val diez = when {
        digitos.length == 10 -> digitos
        digitos.length == 12 && digitos.startsWith("52") -> digitos.substring(2)
        digitos.length == 13 && digitos.startsWith("521") -> digitos.substring(3)
        else -> return crudo.trim()
    }
    return "+52 ${diez.substring(0, 3)} ${diez.substring(3, 6)} ${diez.substring(6)}"
}

/** Dos iniciales de un nombre: "Maria Rodriguez" da "MR". Sin letras, las vacias. */
fun inicialesDe(nombre: String): String =
    nombre.split(' ')
        .filter { palabra -> palabra.firstOrNull()?.isLetter() == true }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
