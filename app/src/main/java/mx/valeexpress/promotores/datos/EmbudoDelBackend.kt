package mx.valeexpress.promotores.datos

/**
 * Donde va un prospecto segun el estado de su solicitud en el backend.
 *
 * [siguiente] es la frase de "que sigue" para la lista; [buro] lo que se sabe
 * del buro por el estado, sin folio ni fecha.
 */
data class EstadoEnElEmbudo(
    val paso: PasoEmbudo,
    val seguimiento: Seguimiento,
    val etapa: String,
    val siguiente: String,
    val buro: Buro,
)

/**
 * Traduce el `internal_status_id` de la solicitud al embudo de cinco pasos de
 * la app. Es la UNICA funcion que conoce los numeros del backend.
 *
 * Fuente: `apps/backend/src/constants/status.ts` (el catalogo
 * `cat_applicant_internal_status`) y `apps/backend/src/constants/promotoriaPipeline.ts`
 * (las columnas del tablero de promotoria), en capitalcontinental main del
 * 2026-12-03. El portal web tiene el mismo catalogo en
 * `apps/promotores/src/constants/status.ts`.
 *
 * Como se reparte, columna por columna del tablero web:
 *
 *  - NUEVOS: el 1 es Contacto (todavia no hay nada). La carga de la etapa 1
 *    (33-35, y los 4-10 de la liga que sube el propio prospecto) es INE. 36 y
 *    37 son los datos y la autorizacion de la consulta: ya es Buro.
 *  - CONSULTANDO_CC (38, 53): Buro, esperando a mesa.
 *  - RESULTADO_CC: 39 rechazado y 61 en revision se quedan en Buro. 13 y 40
 *    (devuelto para corregir) regresan a INE: lo que se corrige son los
 *    documentos de la etapa 1. 41 (buro aprobado), la visita (30, 21) y la
 *    carga del expediente completo (42-51) son Contrato.
 *  - REVISANDO_EXPEDIENTE (52) y RESULTADO_EXPEDIENTE: el dictamen del
 *    expediente es Contrato (52, 59, 62 y los rechazos 60, 64 y el
 *    desistimiento 65). El expediente aprobado (57, 58, 63) y el ciclo del
 *    coordinador que sigue (66-70) son Pedido: para el promotor el
 *    expediente ya cerro. 71 y 72 son la visita del coordinador rechazada.
 *
 * El backend no tiene "primer pedido": Pedido significa expediente aprobado.
 * Un estado que no esta aqui (uno nuevo del backend) cae en Contacto con la
 * etapa "Estado N" y esperando a otro: se ve, no se esconde, y no se le pide
 * nada al promotor que no se sabe si le toca.
 */
fun estadoEnElEmbudo(internalStatusId: Int?): EstadoEnElEmbudo = when (internalStatusId) {
    1 -> EstadoEnElEmbudo(PasoEmbudo.CONTACTO, Seguimiento.ME_TOCA, "Nuevo", "Pedir la INE", Buro.SinConsultar)
    2 -> EstadoEnElEmbudo(PasoEmbudo.INE, Seguimiento.ESPERA_A_OTRO, "Liga enviada", "Esperando que suba su INE", Buro.SinConsultar)
    3, 4, 5, 6, 7, 8, 9 ->
        EstadoEnElEmbudo(PasoEmbudo.INE, Seguimiento.ESPERA_A_OTRO, "Subiendo documentos", "Esperando sus documentos", Buro.SinConsultar)
    10 -> EstadoEnElEmbudo(PasoEmbudo.BURO, Seguimiento.ME_TOCA, "Documentos completos", "Consultar el buro", Buro.SinConsultar)
    33, 34, 35 -> EstadoEnElEmbudo(PasoEmbudo.INE, Seguimiento.ME_TOCA, "Capturando INE", "Capturar la INE", Buro.SinConsultar)
    36, 37 -> EstadoEnElEmbudo(PasoEmbudo.BURO, Seguimiento.ME_TOCA, "Datos para buro", "Terminar la consulta de buro", Buro.SinConsultar)
    13, 40 -> EstadoEnElEmbudo(PasoEmbudo.INE, Seguimiento.ME_TOCA, "Corregir documentos", "Corregir lo que pidio mesa", Buro.SinConsultar)
    38, 53 -> EstadoEnElEmbudo(PasoEmbudo.BURO, Seguimiento.ESPERA_A_OTRO, "Esperando buro", "Esperando el dictamen de buro", Buro.EnConsulta)
    61 -> EstadoEnElEmbudo(PasoEmbudo.BURO, Seguimiento.ESPERA_A_OTRO, "Buro en revision", "Mesa revisa el buro", Buro.EnConsulta)
    39 -> EstadoEnElEmbudo(PasoEmbudo.BURO, Seguimiento.SIN_AVANCE, "Buro rechazado", "No paso el buro", Buro.Rechazado())
    41 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ME_TOCA, "Buro aprobado", "Capturar el expediente", Buro.Aprobado())
    30 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ME_TOCA, "Visita agendada", "Ir a la visita", Buro.Aprobado())
    21 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ME_TOCA, "En visita", "Terminar la visita", Buro.Aprobado())
    in 42..51 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ME_TOCA, "Capturando expediente", "Terminar el expediente", Buro.Aprobado())
    52 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ESPERA_A_OTRO, "Expediente en revision", "Esperando el dictamen de mesa", Buro.Aprobado())
    59 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ME_TOCA, "Corregir expediente", "Corregir lo que pidio mesa", Buro.Aprobado())
    62 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.ESPERA_A_OTRO, "En comite", "Esperando al comite", Buro.Aprobado())
    60, 64 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.SIN_AVANCE, "Expediente rechazado", "Mesa rechazo el expediente", Buro.Aprobado())
    65 -> EstadoEnElEmbudo(PasoEmbudo.CONTRATO, Seguimiento.SIN_AVANCE, "Desistio", "El prospecto se retiro", Buro.Aprobado())
    57, 58, 63 -> EstadoEnElEmbudo(PasoEmbudo.PEDIDO, Seguimiento.CERRADO, "Expediente aprobado", "Expediente aprobado", Buro.Aprobado())
    in 66..70 -> EstadoEnElEmbudo(PasoEmbudo.PEDIDO, Seguimiento.CERRADO, "Visita del coordinador", "El coordinador da el alta", Buro.Aprobado())
    71, 72 -> EstadoEnElEmbudo(PasoEmbudo.PEDIDO, Seguimiento.SIN_AVANCE, "Alta rechazada", "El coordinador no dio el alta", Buro.Aprobado())
    else -> EstadoEnElEmbudo(
        PasoEmbudo.CONTACTO,
        Seguimiento.ESPERA_A_OTRO,
        if (internalStatusId == null) "Sin estado" else "Estado $internalStatusId",
        "Revisar en el portal",
        Buro.SinConsultar,
    )
}
