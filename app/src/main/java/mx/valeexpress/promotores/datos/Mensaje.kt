package mx.valeexpress.promotores.datos

/** Quien escribio un mensaje. */
enum class Autor {
    /** El promotor. */
    PROMOTOR,

    /** El prospecto. */
    PROSPECTO,

    /** La app, para dejar constancia de algo que paso. */
    SISTEMA,
}

data class Mensaje(
    val id: String,
    val autor: Autor,
    val texto: String,
    val hora: String,
    val leido: Boolean = false,
    /** Saliente que todavia no confirma el servidor: lleva el reloj y no la palomita. */
    val pendiente: Boolean = false,
)

/** Respuesta de un toque, para no teclear lo mismo cada dia. */
data class Plantilla(val etiqueta: String, val texto: String)

internal object ConversacionDeEjemplo {

    val plantillas = listOf(
        Plantilla("Pedir INE", "Para avanzar necesito su INE: una foto del frente y otra del reverso."),
        Plantilla("Agendar visita", "Le propongo pasar el jueves a las 11. Le queda bien?"),
        Plantilla("Avisar resultado", "Ya tengo noticias de su solicitud. Le marco en un momento."),
    )

    /** Hilo de Maria, el mismo que esta dibujado en Figma. */
    val deMaria = listOf(
        Mensaje("m-1", Autor.SISTEMA, "Hoy", ""),
        Mensaje(
            "m-2",
            Autor.PROMOTOR,
            "Hola Maria, soy Laura de ValeExpress. Le escribo por la distribucion que le interesa.",
            "10:31",
            leido = true,
        ),
        Mensaje("m-3", Autor.PROSPECTO, "Hola, si, buenos dias", "10:33"),
        Mensaje(
            "m-4",
            Autor.PROMOTOR,
            "Para avanzar necesito su INE: una foto del frente y otra del reverso.",
            "10:34",
            leido = true,
        ),
        Mensaje("m-5", Autor.PROSPECTO, "Ya le mande la foto del frente", "10:42"),
        Mensaje("m-6", Autor.SISTEMA, "INE frente guardada", ""),
        Mensaje("m-7", Autor.PROSPECTO, "El reverso se lo mando en la tarde", "10:44"),
    )
}
