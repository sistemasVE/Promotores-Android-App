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

/**
 * Resultado de la consulta al buro.
 *
 * Folio y fecha son opcionales: la lista de prospectos del backend dice en
 * que quedo el buro (por el estado de la solicitud) pero no trae el folio ni
 * la fecha de la consulta, y un dato que no llega no se inventa.
 */
sealed interface Buro {
    data object SinConsultar : Buro

    /** Ya se mando a consultar y mesa todavia no da el dictamen. */
    data object EnConsulta : Buro

    data class Aprobado(val folio: String? = null, val fecha: String? = null) : Buro

    data class Rechazado(
        val folio: String? = null,
        val fecha: String? = null,
        val mesesParaReintentar: Int? = null,
    ) : Buro
}

data class Domicilio(
    val calle: String,
    val numero: String,
    val colonia: String,
    val ciudad: String,
    val estado: String,
) {
    /** Una linea, como se lee en la ficha. Lo que no esta capturado no deja comas sueltas. */
    override fun toString(): String = listOf(
        "$calle $numero".trim(),
        colonia.takeIf { it.isNotBlank() }?.let { "Col. $it" }.orEmpty(),
        ciudad,
        estado,
    ).filter { it.isNotBlank() }.joinToString(", ")
}

/**
 * Un prospecto a distribuidor.
 *
 * Con el backend, [id] es el id de la solicitud (application) y no el del
 * prospecto: es lo que cruza con los chats y con las visitas. Fecha de
 * nacimiento, sexo, CURP y domicilio son opcionales porque la lista no los
 * trae (llegan con el detalle) y porque un prospecto recien dado de alta
 * todavia no los tiene.
 */
data class Prospecto(
    val id: String,
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val telefono: String,
    val fechaNacimiento: String?,
    val sexo: String?,
    val curp: String?,
    val domicilio: Domicilio?,
    val paso: PasoEmbudo,
    val seguimiento: Seguimiento,
    val etapa: String,
    val documentos: List<Documento>,
    val buro: Buro,
    val proximaVisita: String? = null,
    val notas: String? = null,
    /**
     * La siguiente accion tal como la dice el estado del backend ("Esperando
     * el dictamen de mesa"). Nula en los datos de ejemplo, donde la deduce
     * [queSigue] por el paso.
     */
    val siguiente: String? = null,
    /** Ultimo cambio de la solicitud. Con el se cuentan los cerrados del mes. */
    val actualizado: java.time.Instant? = null,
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
        get() = queFalta ?: siguiente ?: when (paso) {
            PasoEmbudo.CONTACTO -> "Escribirle por primera vez"
            PasoEmbudo.INE -> "Pedir la INE"
            PasoEmbudo.BURO -> "Consultar el buro"
            PasoEmbudo.CONTRATO ->
                if (seguimiento == Seguimiento.ME_TOCA) "Entregar el contrato" else "Esperando la firma"
            PasoEmbudo.PEDIDO ->
                if (seguimiento == Seguimiento.CERRADO) "Ya levanto su primer pedido" else "Levantar el primer pedido"
        }
}
