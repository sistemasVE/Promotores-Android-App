package mx.valeexpress.promotores.datos

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class CifrasDelMesTest {

    private val ahora = ZonedDateTime.of(2026, 12, 3, 11, 0, 0, 0, ZoneId.of("America/Mazatlan"))

    private fun prospecto(paso: PasoEmbudo, seguimiento: Seguimiento, actualizado: String?) =
        ProspectosDeEjemplo.maria.copy(
            paso = paso,
            seguimiento = seguimiento,
            actualizado = actualizado?.let(Instant::parse),
        )

    @Test
    fun `cerrados son los aprobados de este mes y en proceso los que siguen vivos`() {
        val lista = listOf(
            prospecto(PasoEmbudo.PEDIDO, Seguimiento.CERRADO, "2026-12-02T18:00:00Z"),
            prospecto(PasoEmbudo.PEDIDO, Seguimiento.CERRADO, "2026-11-20T18:00:00Z"), // otro mes
            prospecto(PasoEmbudo.PEDIDO, Seguimiento.SIN_AVANCE, "2026-12-02T18:00:00Z"), // alta rechazada
            prospecto(PasoEmbudo.CONTRATO, Seguimiento.ESPERA_A_OTRO, "2026-10-01T18:00:00Z"),
            prospecto(PasoEmbudo.INE, Seguimiento.ME_TOCA, null),
            prospecto(PasoEmbudo.BURO, Seguimiento.SIN_AVANCE, "2026-12-01T18:00:00Z"), // buro rechazado
        )
        assertEquals(CifrasDelMes(cerrados = 1, enProceso = 2), cifrasDelMes(lista, ahora))
    }

    @Test
    fun `el primer dia del mes en Culiacan cuenta aunque en UTC siga siendo el mes anterior`() {
        // 1 de diciembre 05:00 UTC son las 22:00 del 30 de noviembre en Culiacan: no cuenta.
        val lista = listOf(prospecto(PasoEmbudo.PEDIDO, Seguimiento.CERRADO, "2026-12-01T05:00:00Z"))
        assertEquals(0, cifrasDelMes(lista, ahora).cerrados)
    }
}
