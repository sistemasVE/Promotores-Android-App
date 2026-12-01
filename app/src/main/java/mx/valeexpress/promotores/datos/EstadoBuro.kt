package mx.valeexpress.promotores.datos

/**
 * Los pasos del flujo de consulta de buro, en el orden que exige la ley y
 * que ya corre el portal web: primero el aviso, luego la credencial, luego
 * los datos y al final la autorizacion por NIP.
 */
enum class PasoBuro(val numero: Int, val titulo: String) {
    AVISO(1, "Aviso de privacidad"),
    INE_FRENTE(2, "INE · Frente"),
    INE_REVERSO(3, "INE · Reverso"),
    DATOS(4, "Datos del prospecto");

    companion object {
        val total: Int = entries.size
    }
}

/**
 * Donde esta el flujo en un momento dado.
 *
 * Es una interfaz sellada y no un enum con banderas: [Termino] lleva el
 * resultado dentro, asi que no existe el estado "termino pero sin
 * resultado" que habria que comprobar en cada pantalla.
 */
sealed interface EstadoBuro {
    /** Recorriendo los cuatro pasos de captura. */
    data class Capturando(val paso: PasoBuro) : EstadoBuro

    /** El prospecto tiene que teclear el NIP que le llego por mensaje. */
    data class Autorizando(val telefono: String, val digitos: String) : EstadoBuro

    /** Mandado a consultar; esperando el dictamen. */
    data object Consultando : EstadoBuro

    /** Hay dictamen. */
    data class Termino(val resultado: Buro) : EstadoBuro
}

/** Cuantos digitos tiene el NIP que llega por mensaje. */
const val DIGITOS_DEL_NIP = 6

/**
 * Las fases de la espera, con el texto que se le muestra al promotor.
 *
 * Son tres y no una barra sola porque el dictamen tarda, y una espera sin
 * detalle se siente colgada.
 */
enum class FaseDeEspera(val titulo: String) {
    ENVIANDO("Mandamos el expediente"),
    ANALIZANDO("Analizando el perfil"),
    ESPERANDO("Esperando el resultado"),
}
