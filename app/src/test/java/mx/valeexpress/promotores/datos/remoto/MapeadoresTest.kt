package mx.valeexpress.promotores.datos.remoto

import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.serialization.builtins.ListSerializer
import mx.valeexpress.promotores.datos.Autor
import mx.valeexpress.promotores.datos.Buro
import mx.valeexpress.promotores.datos.EstadoVisita
import mx.valeexpress.promotores.datos.PasoEmbudo
import mx.valeexpress.promotores.datos.Seguimiento
import mx.valeexpress.promotores.datos.TipoDocumento
import mx.valeexpress.promotores.datos.red.ClienteDeApi
import mx.valeexpress.promotores.datos.remoto.dto.DetalleDeSolicitudDto
import mx.valeexpress.promotores.datos.remoto.dto.HiloDto
import mx.valeexpress.promotores.datos.remoto.dto.ListaDeConversacionesDto
import mx.valeexpress.promotores.datos.remoto.dto.ListaDeVisitasDto
import mx.valeexpress.promotores.datos.remoto.dto.SolicitudDto
import mx.valeexpress.promotores.datos.remoto.dto.UsuarioDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * De los JSON del backend a los modelos de las pantallas.
 *
 * Los JSON tienen la forma exacta que arma el backend (los controladores y
 * servicios citados en cada DTO), con campos de mas que la app ignora. Los
 * datos son inventados: ningun nombre, telefono ni CURP es de una persona.
 */
class MapeadoresTest {

    private val json = ClienteDeApi.json
    private val ahora = ZonedDateTime.of(2026, 12, 3, 11, 0, 0, 0, ZoneId.of("America/Mazatlan"))

    private val solicitudes = """
        [
          {
            "id": "a1111111-0000-4000-8000-000000000001",
            "folio": "SOL-1000000000001",
            "internal_status_id": 34,
            "promoter_id": "u-1",
            "created_at": "2026-12-01T16:00:00.000Z",
            "updated_at": "2026-12-02T17:30:00.000Z",
            "cc_score": null,
            "has_active_visit": false,
            "active_visit_coordinator_name": null,
            "expediente_progreso": null,
            "application_history": [],
            "applicant": {
              "id": "b2222222-0000-4000-8000-000000000001",
              "first_name": "Prueba",
              "last_name": "Ejemplo",
              "email": null,
              "phone": "5216670000001",
              "clientify_id": null,
              "addresses": [
                { "calle": "Calle Uno", "numero": "10", "numero_interior": null, "colonia": "Centro",
                  "ciudad": "Culiacan", "estado": "Sinaloa", "cp": "80000", "calle_numero": null }
              ]
            },
            "documents": [
              { "id": "d1", "doc_type": "INE_FRENTE", "tipo": "INE (frente)", "status": "pending" },
              { "id": "d2", "doc_type": "INE_REVERSO", "tipo": "INE (reverso)", "status": "error",
                "rejection_reason": "Borrosa" },
              { "id": "d3", "doc_type": "COMPROBANTE_DOMICILIO", "status": "ok" }
            ],
            "buro_checks": [{ "score": "702", "status": "OK" }]
          },
          {
            "id": "a1111111-0000-4000-8000-000000000002",
            "internal_status_id": 58,
            "updated_at": "2026-12-01T17:30:00.000Z",
            "applicant": { "first_name": "Otra", "last_name": "Persona", "phone": null, "addresses": [] },
            "documents": [
              { "doc_type": "ine_frente", "status": "ok" },
              { "doc_type": "INE_REVERSO", "status": "ok" }
            ]
          }
        ]
    """.trimIndent()

    private fun prospectos() =
        json.decodeFromString(ListSerializer(SolicitudDto.serializer()), solicitudes).map { it.aProspecto() }

    @Test
    fun `la solicitud se vuelve prospecto con su paso, su telefono y su domicilio`() {
        val p = prospectos().first()
        assertEquals("a1111111-0000-4000-8000-000000000001", p.id)
        assertEquals("Prueba", p.nombres)
        assertEquals("Ejemplo", p.apellidoPaterno)
        assertEquals("", p.apellidoMaterno)
        assertEquals("+52 667 000 0001", p.telefono)
        assertEquals(PasoEmbudo.INE, p.paso)
        assertEquals(Seguimiento.ME_TOCA, p.seguimiento)
        assertEquals("Calle Uno 10, Col. Centro, Culiacan, Sinaloa", p.domicilio.toString())
        // La lista no trae CURP ni nacimiento: no se inventan.
        assertNull(p.curp)
        assertNull(p.fechaNacimiento)
        assertNull(p.notas)
    }

    @Test
    fun `una cara rechazada por mesa cuenta como faltante y la pendiente como entregada`() {
        val p = prospectos().first()
        assertEquals(true, p.documentos.first { it.tipo == TipoDocumento.INE_FRENTE }.entregado)
        assertEquals(false, p.documentos.first { it.tipo == TipoDocumento.INE_REVERSO }.entregado)
        assertEquals("Falta el reverso de la INE", p.queFalta)
    }

    @Test
    fun `el aprobado no pide nada y su siguiente accion viene del estado`() {
        val p = prospectos()[1]
        assertEquals(PasoEmbudo.PEDIDO, p.paso)
        assertTrue(p.buro is Buro.Aprobado)
        assertNull(p.queFalta)
        assertEquals("Expediente aprobado", p.queSigue)
        assertEquals("", p.telefono)
        assertNull(p.domicilio)
    }

    @Test
    fun `el detalle completa CURP, nacimiento, sexo y segundo apellido`() {
        val detalle = json.decodeFromString(
            DetalleDeSolicitudDto.serializer(),
            """
            {
              "id": "a1111111-0000-4000-8000-000000000001",
              "internal_status_id": 34,
              "sla_dictamen": { "vence_en": null, "vencido": false },
              "personal_references": [],
              "applicant": {
                "first_name": "Prueba", "second_name": "Maria", "last_name": "Ejemplo",
                "second_last_name": "Demo", "birth_date": "1990-05-05T00:00:00.000Z",
                "curp": "XEXX900505MSLXXX01", "gender_id": 2,
                "cat_applicant_gender": { "description": "FEMENINO" },
                "kyc_profile": null,
                "addresses": [
                  { "type": "WORK", "calle": "Trabajo", "deleted_at": null },
                  { "type": "HOME", "calle": "Casa vieja", "deleted_at": "2026-01-01T00:00:00.000Z" },
                  { "type": "HOME", "calle": "Casa", "numero": "5", "colonia": "Norte", "deleted_at": null }
                ]
              }
            }
            """.trimIndent(),
        )
        val p = prospectos().first().completadoCon(detalle.applicant)
        assertEquals("Prueba Maria", p.nombres)
        assertEquals("Demo", p.apellidoMaterno)
        assertEquals("5 may 1990", p.fechaNacimiento)
        assertEquals("Mujer", p.sexo)
        assertEquals("XEXX900505MSLXXX01", p.curp)
        assertEquals("Casa 5, Col. Norte", p.domicilio.toString())
        // Lo que el detalle no cambia se queda.
        assertEquals(PasoEmbudo.INE, p.paso)
    }

    @Test
    fun `el chat toma la etapa del prospecto solo cuando le toca al promotor`() {
        val porId = prospectos().associateBy { it.id }
        val lista = json.decodeFromString(
            ListaDeConversacionesDto.serializer(),
            """
            { "items": [
              { "id": "b2222222-0000-4000-8000-000000000001",
                "applicantId": "b2222222-0000-4000-8000-000000000001",
                "applicationId": "a1111111-0000-4000-8000-000000000001",
                "phone": "5216670000001", "nombre": "Prueba Ejemplo",
                "ultimoMensaje": "Ya le mande la foto", "ultimoMensajeAt": "2026-12-03T16:42:00.000Z",
                "ultimaDireccion": "INBOUND", "noLeidos": 2, "ventanaAbierta": true, "opuestoMarketing": false },
              { "id": "b2222222-0000-4000-8000-000000000002",
                "applicantId": "b2222222-0000-4000-8000-000000000002",
                "applicationId": "a1111111-0000-4000-8000-000000000002",
                "phone": "5216670000002", "nombre": null,
                "ultimoMensaje": "Gracias", "ultimoMensajeAt": "2026-12-02T20:00:00.000Z",
                "ultimaDireccion": "OUTBOUND", "noLeidos": 0, "ventanaAbierta": false, "opuestoMarketing": false }
            ] }
            """.trimIndent(),
        )
        val (primero, segundo) = lista.items.map { it.aChat(porId, ahora) }

        assertEquals("Prueba Ejemplo", primero.nombre)
        assertEquals("PE", primero.iniciales)
        assertEquals("9:42", primero.hora)
        assertEquals(2, primero.sinLeer)
        assertEquals("Capturando INE", primero.etapa)
        assertEquals("a1111111-0000-4000-8000-000000000001", primero.prospectoId)

        // Sin nombre: el telefono. Saliente: "Tu:". Aprobado: sin chip.
        assertEquals("+52 667 000 0002", segundo.nombre)
        assertEquals("Tu: Gracias", segundo.ultimoMensaje)
        assertEquals("Ayer", segundo.hora)
        assertNull(segundo.etapa)
        assertEquals(Seguimiento.CERRADO, segundo.seguimiento)
        assertEquals(false, segundo.ventanaAbierta)
    }

    @Test
    fun `el hilo separa los dias y dice que es lo que no trae texto`() {
        val hilo = json.decodeFromString(
            HiloDto.serializer(),
            """
            { "conversacion": { "id": "x", "phone": "5216670000001", "ventanaAbierta": true, "noLeidos": 0 },
              "mensajes": [
                { "id": "m1", "direction": "OUTBOUND", "type": "text", "body": "Hola, le escribo de ValeExpress",
                  "mediaR2Key": null, "mediaMime": null, "status": "read",
                  "waTimestamp": "2026-12-02T18:00:00.000Z", "createdAt": "2026-12-02T18:00:01.000Z" },
                { "id": "m2", "direction": "INBOUND", "type": "image", "body": null,
                  "mediaR2Key": "wa/m2.jpg", "mediaMime": "image/jpeg", "status": null,
                  "waTimestamp": null, "createdAt": "2026-12-03T16:40:00.000Z" },
                { "id": "m3", "direction": "INBOUND", "type": "text", "body": "Ya le mande la foto",
                  "status": null, "waTimestamp": "2026-12-03T16:42:00.000Z", "createdAt": "2026-12-03T16:42:01.000Z" }
              ] }
            """.trimIndent(),
        )
        val mensajes = hilo.aMensajes(ahora)
        assertEquals(listOf("Ayer", "Hola, le escribo de ValeExpress", "Hoy", "Foto", "Ya le mande la foto"), mensajes.map { it.texto })
        assertEquals(Autor.SISTEMA, mensajes[0].autor)
        assertEquals(Autor.PROMOTOR, mensajes[1].autor)
        assertEquals(true, mensajes[1].leido)
        assertEquals(Autor.PROSPECTO, mensajes[3].autor)
        assertEquals("9:40", mensajes[3].hora)
    }

    @Test
    fun `las visitas canceladas no salen y las demas dicen si estan confirmadas`() {
        val lista = json.decodeFromString(
            ListaDeVisitasDto.serializer(),
            """
            { "visits": [
              { "id": "v1", "application_id": "a1", "folio": "SOL-1", "scheduled_date": "2026-12-04T16:30:00.000Z",
                "visit_status": "AGENDADA", "confirmada": false, "reagenda_count": 0, "reports": [],
                "applicant": { "id": "b1", "nombre": "Prueba Ejemplo Demo", "telefono": "6670000001" },
                "direccion": { "calle": "Calle Uno", "numero": "10", "colonia": "Centro",
                  "texto": "Calle Uno 10, Col. Centro, CP 80000, Culiacan, Sinaloa", "lat": null, "lng": null },
                "evidencias": [], "formato": null, "garantia": null },
              { "id": "v2", "application_id": "a2", "scheduled_date": "2026-12-03T20:00:00.000Z",
                "visit_status": "CANCELADA", "confirmada": true },
              { "id": "v3", "application_id": null, "scheduled_date": "2026-12-03T22:00:00.000Z",
                "visit_status": "EN_RUTA", "confirmada": false, "applicant": null, "direccion": null }
            ] }
            """.trimIndent(),
        )
        val visitas = lista.visits.mapNotNull { it.aVisita(ahora) }
        assertEquals(listOf("v1", "v3"), visitas.map { it.id })

        val v1 = visitas[0]
        assertEquals("Manana, viernes 4", v1.dia)
        assertEquals("9:30", v1.hora)
        assertEquals(EstadoVisita.POR_CONFIRMAR, v1.estado)
        assertEquals("PE", v1.iniciales)
        assertEquals("a1", v1.prospectoId)

        val v3 = visitas[1]
        assertEquals("Hoy, jueves 3", v3.dia)
        assertEquals(EstadoVisita.CONFIRMADA, v3.estado)
        assertEquals("Sin domicilio", v3.direccion)
        assertNull(v3.prospectoId)
    }

    @Test
    fun `la cuenta junta nombre y apellido de usuario me`() {
        val yo = json.decodeFromString(
            UsuarioDto.serializer(),
            """
            { "id": "u-1", "first_name": "Promotora", "last_name": "De Prueba", "email": "promotora@example.com",
              "phone": "6670000009", "profile_image_url": null, "created_at": "2026-01-01T00:00:00.000Z",
              "is_committee_member": false, "rol": "Promotor", "role_id": 5, "sucursales": [] }
            """.trimIndent(),
        )
        val cuenta = yo.aCuenta("Promotora")
        assertEquals("Promotora De Prueba", cuenta.nombre)
        assertEquals("+52 667 000 0009", cuenta.telefono)
        assertEquals("promotora@example.com", cuenta.correo)

        // Sin telefono en la cuenta no se muestra ninguno.
        assertNull(UsuarioDto(firstName = "X").aCuenta("X").telefono)
    }
}
