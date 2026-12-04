package mx.valeexpress.promotores.datos.remoto

import java.time.ZonedDateTime
import mx.valeexpress.promotores.datos.Autor
import mx.valeexpress.promotores.datos.Chat
import mx.valeexpress.promotores.datos.Cuenta
import mx.valeexpress.promotores.datos.Documento
import mx.valeexpress.promotores.datos.Domicilio
import mx.valeexpress.promotores.datos.EstadoVisita
import mx.valeexpress.promotores.datos.Mensaje
import mx.valeexpress.promotores.datos.Prospecto
import mx.valeexpress.promotores.datos.Seguimiento
import mx.valeexpress.promotores.datos.TipoDocumento
import mx.valeexpress.promotores.datos.Visita
import mx.valeexpress.promotores.datos.diaDeConversacion
import mx.valeexpress.promotores.datos.diaDeVisita
import mx.valeexpress.promotores.datos.estadoEnElEmbudo
import mx.valeexpress.promotores.datos.fechaCorta
import mx.valeexpress.promotores.datos.fechaDe
import mx.valeexpress.promotores.datos.horaDe
import mx.valeexpress.promotores.datos.inicialesDe
import mx.valeexpress.promotores.datos.instanteDe
import mx.valeexpress.promotores.datos.marcaDeTiempo
import mx.valeexpress.promotores.datos.remoto.dto.ConversacionDto
import mx.valeexpress.promotores.datos.remoto.dto.DireccionDto
import mx.valeexpress.promotores.datos.remoto.dto.HiloDto
import mx.valeexpress.promotores.datos.remoto.dto.SolicitanteDto
import mx.valeexpress.promotores.datos.remoto.dto.SolicitudDto
import mx.valeexpress.promotores.datos.remoto.dto.UsuarioDto
import mx.valeexpress.promotores.datos.remoto.dto.VisitaDto
import mx.valeexpress.promotores.datos.telefonoLegible

/*
 * De la forma del backend a la de las pantallas. Funciones puras, sin red ni
 * reloj propio: el "ahora" entra de fuera y las pruebas las corren con JSON
 * de ejemplo.
 *
 * Regla: un dato que el backend no manda queda vacio o nulo, nunca inventado.
 */

/** Una solicitud de la lista como prospecto. */
fun SolicitudDto.aProspecto(): Prospecto {
    val estado = estadoEnElEmbudo(internalStatusId)
    val persona = applicant
    return Prospecto(
        id = id,
        nombres = persona?.nombres().orEmpty(),
        apellidoPaterno = persona?.lastName?.trim().orEmpty(),
        apellidoMaterno = persona?.secondLastName?.trim().orEmpty(),
        telefono = telefonoLegible(persona?.phone),
        fechaNacimiento = fechaDe(persona?.birthDate)?.let(::fechaCorta),
        sexo = persona?.genero?.description?.let(::sexoLegible),
        curp = persona?.curp?.takeIf { it.isNotBlank() },
        domicilio = persona?.addresses?.domicilioVigente(),
        paso = estado.paso,
        seguimiento = estado.seguimiento,
        etapa = estado.etapa,
        documentos = documentosDeIne(),
        buro = estado.buro,
        siguiente = estado.siguiente,
        actualizado = instanteDe(updatedAt) ?: instanteDe(createdAt),
    )
}

/**
 * Completa un prospecto con su detalle. Solo pisa lo que el detalle trae: si
 * el detalle no manda algo, se queda lo que ya habia.
 */
fun Prospecto.completadoCon(persona: SolicitanteDto?): Prospecto {
    if (persona == null) return this
    return copy(
        nombres = persona.nombres().ifBlank { nombres },
        apellidoPaterno = persona.lastName?.trim()?.ifBlank { null } ?: apellidoPaterno,
        apellidoMaterno = persona.secondLastName?.trim()?.ifBlank { null } ?: apellidoMaterno,
        telefono = telefonoLegible(persona.phone).ifBlank { telefono },
        fechaNacimiento = fechaDe(persona.birthDate)?.let(::fechaCorta) ?: fechaNacimiento,
        sexo = persona.genero?.description?.let(::sexoLegible) ?: sexo,
        curp = persona.curp?.takeIf { it.isNotBlank() } ?: curp,
        domicilio = persona.addresses.domicilioVigente() ?: domicilio,
    )
}

private fun SolicitanteDto.nombres(): String =
    listOfNotNull(firstName, secondName).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")

/** El catalogo dice "FEMENINO"/"MASCULINO"; la ficha, "Mujer"/"Hombre". */
private fun sexoLegible(descripcion: String): String = when (descripcion.trim().uppercase()) {
    "FEMENINO", "MUJER", "F" -> "Mujer"
    "MASCULINO", "HOMBRE", "M" -> "Hombre"
    else -> descripcion.trim().lowercase().replaceFirstChar { it.uppercaseChar() }
}

/** El domicilio de casa vigente, o el primero que haya. */
private fun List<DireccionDto>.domicilioVigente(): Domicilio? {
    val vigentes = filter { it.deletedAt == null }
    val d = vigentes.firstOrNull { it.type.equals("HOME", ignoreCase = true) } ?: vigentes.firstOrNull() ?: return null
    return Domicilio(
        calle = (d.calle ?: d.calleNumero).orEmpty().trim(),
        numero = d.numero.orEmpty().trim(),
        colonia = d.colonia.orEmpty().trim(),
        ciudad = d.ciudad.orEmpty().trim(),
        estado = d.estado.orEmpty().trim(),
    )
}

/**
 * Las dos caras de la INE. Entregada es que hay documento de ese tipo y mesa
 * no lo rechazo: "pending" (en revision) cuenta como entregado, "error" no,
 * porque hay que volver a pedirlo.
 */
private fun SolicitudDto.documentosDeIne(): List<Documento> = TipoDocumento.entries.map { tipo ->
    val delTipo = documents.filter { it.docType?.trim()?.uppercase() == tipo.name }
    Documento(tipo, entregado = delTipo.any { it.status != "error" })
}

/**
 * Un hilo de la bandeja como fila de la lista de chats.
 *
 * La etapa sale del prospecto con el mismo id de solicitud; se muestra solo
 * cuando le toca al promotor, como pide DESIGN.md para las filas.
 */
fun ConversacionDto.aChat(prospectos: Map<String, Prospecto>, ahora: ZonedDateTime): Chat {
    val prospecto = applicationId?.let(prospectos::get)
    val nombreVisible = nombre?.takeIf { it.isNotBlank() } ?: telefonoLegible(phone)
    val texto = ultimoMensaje.orEmpty()
    return Chat(
        id = id,
        nombre = nombreVisible,
        iniciales = inicialesDe(nombreVisible).ifEmpty { phone.filter { it.isDigit() }.takeLast(2) },
        ultimoMensaje = if (ultimaDireccion == "OUTBOUND" && texto.isNotEmpty()) "Tu: $texto" else texto,
        hora = marcaDeTiempo(instanteDe(ultimoMensajeAt), ahora),
        sinLeer = noLeidos,
        etapa = when {
            prospecto == null -> null
            prospecto.seguimiento == Seguimiento.ME_TOCA -> prospecto.etapa
            else -> null
        },
        seguimiento = prospecto?.seguimiento ?: Seguimiento.SIN_AVANCE,
        prospectoId = prospecto?.id,
        ventanaAbierta = ventanaAbierta,
    )
}

/**
 * El hilo como burbujas, con un separador de sistema cada que cambia el dia.
 * Los mensajes sin texto (foto, audio, documento) dicen que son: la app
 * todavia no baja los archivos.
 */
fun HiloDto.aMensajes(ahora: ZonedDateTime): List<Mensaje> {
    val salida = mutableListOf<Mensaje>()
    var diaAnterior: java.time.LocalDate? = null
    for (m in mensajes) {
        val momento = (instanteDe(m.waTimestamp) ?: instanteDe(m.createdAt))?.atZone(ahora.zone)
        val dia = momento?.toLocalDate()
        if (dia != null && dia != diaAnterior) {
            salida += Mensaje("dia-$dia", Autor.SISTEMA, diaDeConversacion(dia, ahora.toLocalDate()), "")
            diaAnterior = dia
        }
        val texto = m.body?.takeIf { it.isNotBlank() } ?: when (m.type) {
            "image" -> "Foto"
            "audio", "voice" -> "Audio"
            "video" -> "Video"
            "document" -> "Documento"
            "sticker" -> "Sticker"
            else -> "Mensaje sin texto"
        }
        salida += Mensaje(
            id = m.id,
            autor = if (m.direction == "INBOUND") Autor.PROSPECTO else Autor.PROMOTOR,
            texto = texto,
            hora = momento?.let(::horaDe).orEmpty(),
            leido = m.status == "read",
        )
    }
    return salida
}

/**
 * Una visita de la agenda. Las canceladas no se muestran: la pantalla
 * responde "donde tengo que estar", y ahi ya no.
 */
fun VisitaDto.aVisita(ahora: ZonedDateTime): Visita? {
    val estado = when (visitStatus) {
        "CANCELADA" -> return null
        "COMPLETADA" -> EstadoVisita.HECHA
        "EN_RUTA", "EN_SITIO" -> EstadoVisita.CONFIRMADA
        else -> if (confirmada) EstadoVisita.CONFIRMADA else EstadoVisita.POR_CONFIRMAR
    }
    val momento = instanteDe(scheduledDate)?.atZone(ahora.zone) ?: return null
    val nombre = applicant?.nombre?.takeIf { it.isNotBlank() } ?: "Sin nombre"
    return Visita(
        id = id,
        prospectoId = applicationId,
        nombre = nombre,
        iniciales = inicialesDe(nombre),
        dia = diaDeVisita(momento.toLocalDate(), ahora.toLocalDate()),
        hora = horaDe(momento),
        direccion = direccion?.texto?.takeIf { it.isNotBlank() } ?: "Sin domicilio",
        estado = estado,
        momento = momento.toInstant(),
    )
}

/**
 * La cuenta con lo que mando `/api/usuario/me`. El nombre del login (solo el
 * de pila) queda si `usuario/me` no trae nombre.
 */
fun UsuarioDto.aCuenta(nombreDelLogin: String): Cuenta {
    val completo = listOfNotNull(firstName, lastName).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
    return Cuenta(
        nombre = completo.ifBlank { nombre ?: name ?: nombreDelLogin },
        telefono = phone?.takeIf { it.isNotBlank() }?.let(::telefonoLegible),
        correo = email?.takeIf { it.isNotBlank() },
    )
}
