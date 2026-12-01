package mx.valeexpress.promotores.datos

/**
 * El embudo de un prospecto a distribuidor.
 *
 * Son cinco pasos y en este orden. La visita no es uno: es el medio para
 * firmar el contrato, asi que vive en la agenda y no en el embudo.
 */
enum class PasoEmbudo(val numero: Int, val etiqueta: String) {
    CONTACTO(1, "Contacto"),
    INE(2, "INE"),
    BURO(3, "Buro"),
    CONTRATO(4, "Contrato"),
    PEDIDO(5, "Pedido");

    companion object {
        val total: Int = entries.size
    }
}

/**
 * De quien depende el siguiente movimiento.
 *
 * El color lo decide esto y no la etapa: el promotor necesita saber si la
 * pelota es suya antes que en que paso va.
 */
enum class Seguimiento {
    /** Espera algo del promotor. */
    ME_TOCA,

    /** Espera a un tercero: el prospecto, el buro, la mesa. */
    ESPERA_A_OTRO,

    /** Cerro a favor. */
    CERRADO,

    /** Se cerro sin avanzar. */
    SIN_AVANCE,
}

/** Las dos caras de la credencial. El expediente no pide nada mas. */
enum class TipoDocumento(val etiqueta: String, val falta: String) {
    INE_FRENTE("INE frente", "el frente de la INE"),
    INE_REVERSO("INE reverso", "el reverso de la INE"),
}

data class Documento(val tipo: TipoDocumento, val entregado: Boolean)

/** Resultado de la consulta al buro. */
sealed interface Buro {
    data object SinConsultar : Buro

    data class Aprobado(val folio: String, val fecha: String) : Buro

    data class Rechazado(
        val folio: String,
        val fecha: String,
        val mesesParaReintentar: Int,
    ) : Buro
}

data class Domicilio(
    val calle: String,
    val numero: String,
    val colonia: String,
    val ciudad: String,
    val estado: String,
) {
    /** Una linea, como se lee en la ficha. */
    override fun toString(): String = "$calle $numero, Col. $colonia, $ciudad, $estado"
}

data class Prospecto(
    val id: String,
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val telefono: String,
    val fechaNacimiento: String,
    val sexo: String,
    val curp: String,
    val domicilio: Domicilio,
    val paso: PasoEmbudo,
    val seguimiento: Seguimiento,
    val etapa: String,
    val documentos: List<Documento>,
    val buro: Buro,
    val proximaVisita: String? = null,
    val notas: String? = null,
) {
    /**
     * Nombre corto: el primero de pila y el apellido paterno. Es como lo
     * guarda el promotor en el telefono y como aparece en las listas.
     */
    val nombreCorto: String get() = "${nombres.substringBefore(' ')} $apellidoPaterno"

    val nombreCompleto: String
        get() = listOf(nombres, apellidoPaterno, apellidoMaterno)
            .filter { it.isNotBlank() }
            .joinToString(" ")

    /** Iniciales del avatar: una del nombre y una del apellido paterno. */
    val iniciales: String
        get() = buildString {
            nombres.firstOrNull()?.let { append(it.uppercaseChar()) }
            apellidoPaterno.firstOrNull()?.let { append(it.uppercaseChar()) }
        }

    val documentosEntregados: Int get() = documentos.count { it.entregado }

    /**
     * Que falta para pasar al siguiente escalon, en la frase que lee el
     * promotor en la franja ambar. `null` cuando no falta nada.
     */
    val queFalta: String?
        get() {
            val pendientes = documentos.filterNot { it.entregado }
            return when {
                pendientes.size == documentos.size && documentos.isNotEmpty() ->
                    "Falta la INE por los dos lados"
                pendientes.isNotEmpty() ->
                    "Falta " + pendientes.joinToString(" y ") { it.tipo.falta }
                buro is Buro.SinConsultar && paso.numero <= PasoEmbudo.BURO.numero ->
                    "Falta consultar el buro"
                else -> null
            }
        }

    /**
     * La siguiente accion concreta, para el renglon de la lista.
     *
     * Nunca repite la etapa: el chip de al lado ya la dice, y dos veces lo
     * mismo en la misma tarjeta no informa de nada.
     */
    val queSigue: String
        get() = queFalta ?: when (paso) {
            PasoEmbudo.CONTACTO -> "Escribirle por primera vez"
            PasoEmbudo.INE -> "Pedir la INE"
            PasoEmbudo.BURO -> "Consultar el buro"
            PasoEmbudo.CONTRATO ->
                if (seguimiento == Seguimiento.ME_TOCA) "Entregar el contrato" else "Esperando la firma"
            PasoEmbudo.PEDIDO ->
                if (seguimiento == Seguimiento.CERRADO) "Ya levanto su primer pedido" else "Levantar el primer pedido"
        }
}
