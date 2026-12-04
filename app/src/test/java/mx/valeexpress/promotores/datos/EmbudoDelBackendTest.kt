package mx.valeexpress.promotores.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * El mapeo del estado de la solicitud al embudo de la app
 * ([estadoEnElEmbudo]). Si se equivoca, el promotor ve en Buro a alguien que
 * ya firmo, o "me toca" donde espera a mesa.
 */
class EmbudoDelBackendTest {

    /**
     * Los estados de la columna TODOS del tablero de promotoria, copiados de
     * `apps/backend/src/constants/promotoriaPipeline.ts` (2026-12-03). Son los
     * unicos que `GET /api/applications/status/TODOS` puede devolver.
     */
    private val todos = listOf(
        1, 33, 34, 35, 36, 37, 4, 5, 6, 7, 8, 9, 10, // NUEVOS
        38, 53, // CONSULTANDO_CC
        13, 40, 41, 30, 21, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 39, 61, // RESULTADO_CC
        52, // REVISANDO_EXPEDIENTE
        65, 57, 58, 66, 67, 68, 69, 70, 71, 72, 59, 60, 62, 63, 64, // RESULTADO_EXPEDIENTE
    )

    @Test
    fun `todo estado que puede llegar tiene su lugar en el embudo`() {
        todos.forEach { id ->
            val estado = estadoEnElEmbudo(id)
            assertFalse("El $id cayo en el respaldo", estado.etapa.startsWith("Estado "))
        }
    }

    @Test
    fun `el prospecto nuevo esta en contacto y le toca al promotor`() {
        val e = estadoEnElEmbudo(1)
        assertEquals(PasoEmbudo.CONTACTO, e.paso)
        assertEquals(Seguimiento.ME_TOCA, e.seguimiento)
        assertEquals(Buro.SinConsultar, e.buro)
    }

    @Test
    fun `capturando la INE esta en el paso de INE`() {
        listOf(33, 34, 35).forEach { assertEquals(PasoEmbudo.INE, estadoEnElEmbudo(it).paso) }
    }

    @Test
    fun `consultando buro espera a mesa y el buro esta en consulta`() {
        listOf(38, 53).forEach {
            val e = estadoEnElEmbudo(it)
            assertEquals(PasoEmbudo.BURO, e.paso)
            assertEquals(Seguimiento.ESPERA_A_OTRO, e.seguimiento)
            assertEquals(Buro.EnConsulta, e.buro)
        }
    }

    @Test
    fun `buro rechazado se cierra sin avance en el paso de buro`() {
        val e = estadoEnElEmbudo(39)
        assertEquals(PasoEmbudo.BURO, e.paso)
        assertEquals(Seguimiento.SIN_AVANCE, e.seguimiento)
        assertTrue(e.buro is Buro.Rechazado)
    }

    @Test
    fun `buro aprobado y carga del expediente son contrato con buro aprobado`() {
        (listOf(41, 30, 21) + (42..51)).forEach {
            val e = estadoEnElEmbudo(it)
            assertEquals("estado $it", PasoEmbudo.CONTRATO, e.paso)
            assertEquals("estado $it", Seguimiento.ME_TOCA, e.seguimiento)
            assertTrue("estado $it", e.buro is Buro.Aprobado)
        }
    }

    @Test
    fun `expediente en revision o en comite espera a otro`() {
        listOf(52, 62).forEach { assertEquals(Seguimiento.ESPERA_A_OTRO, estadoEnElEmbudo(it).seguimiento) }
    }

    @Test
    fun `devuelto para corregir le toca al promotor`() {
        listOf(13, 40, 59).forEach { assertEquals(Seguimiento.ME_TOCA, estadoEnElEmbudo(it).seguimiento) }
    }

    @Test
    fun `expediente aprobado es pedido y cerrado`() {
        listOf(57, 58, 63).forEach {
            val e = estadoEnElEmbudo(it)
            assertEquals(PasoEmbudo.PEDIDO, e.paso)
            assertEquals(Seguimiento.CERRADO, e.seguimiento)
        }
    }

    @Test
    fun `los rechazos y el desistimiento se cierran sin avance`() {
        listOf(39, 60, 64, 65, 71, 72).forEach {
            assertEquals("estado $it", Seguimiento.SIN_AVANCE, estadoEnElEmbudo(it).seguimiento)
        }
    }

    @Test
    fun `un estado desconocido se ve sin pedirle nada al promotor`() {
        val e = estadoEnElEmbudo(999)
        assertEquals(PasoEmbudo.CONTACTO, e.paso)
        assertEquals(Seguimiento.ESPERA_A_OTRO, e.seguimiento)
        assertEquals("Estado 999", e.etapa)
        assertEquals("Sin estado", estadoEnElEmbudo(null).etapa)
    }

    @Test
    fun `el paso nunca retrocede a lo largo del camino feliz`() {
        val camino = listOf(1, 33, 34, 35, 36, 37, 38, 41, 42, 51, 52, 58)
        val pasos = camino.map { estadoEnElEmbudo(it).paso.numero }
        assertEquals(pasos.sorted(), pasos)
    }
}
