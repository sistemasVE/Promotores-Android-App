package mx.valeexpress.promotores.datos

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatosTest {

    // Jueves 3 de diciembre de 2026, 11:00 en Culiacan (UTC-7).
    private val ahora = ZonedDateTime.of(2026, 12, 3, 11, 0, 0, 0, ZoneId.of("America/Mazatlan"))

    @Test
    fun `el telefono sale igual venga como venga`() {
        assertEquals("+52 667 104 2231", telefonoLegible("6671042231"))
        assertEquals("+52 667 104 2231", telefonoLegible("526671042231"))
        assertEquals("+52 667 104 2231", telefonoLegible("5216671042231"))
        assertEquals("+52 667 104 2231", telefonoLegible("+52 667 104 2231"))
        assertEquals("", telefonoLegible(null))
        // Lo que no se reconoce no se parte mal.
        assertEquals("12345", telefonoLegible("12345"))
    }

    @Test
    fun `la marca de tiempo es la hora hoy, ayer, o el dia`() {
        assertEquals("9:58", marcaDeTiempo(Instant.parse("2026-12-03T16:58:00Z"), ahora))
        assertEquals("Ayer", marcaDeTiempo(Instant.parse("2026-12-02T20:00:00Z"), ahora))
        assertEquals("28 nov", marcaDeTiempo(Instant.parse("2026-11-28T20:00:00Z"), ahora))
        assertEquals("", marcaDeTiempo(null, ahora))
    }

    @Test
    fun `de noche en UTC todavia es hoy en Culiacan`() {
        // 04:30 UTC del dia 4 son las 21:30 del 3 en Culiacan.
        val noche = ahora.withHour(22)
        assertEquals("21:30", marcaDeTiempo(Instant.parse("2026-12-04T04:30:00Z"), noche))
    }

    @Test
    fun `los dias de visita se leen como en Figma`() {
        val hoy = ahora.toLocalDate()
        assertEquals("Hoy, jueves 3", diaDeVisita(hoy, hoy))
        assertEquals("Manana, viernes 4", diaDeVisita(hoy.plusDays(1), hoy))
        assertEquals("Lunes 7 de diciembre", diaDeVisita(hoy.plusDays(4), hoy))
        assertEquals("Martes 5 de enero de 2027", diaDeVisita(LocalDate.of(2027, 1, 5), hoy))
    }

    @Test
    fun `una fecha sin hora no se corre un dia por la zona`() {
        assertEquals(LocalDate.of(1988, 3, 14), fechaDe("1988-03-14T00:00:00.000Z"))
        assertEquals("14 mar 1988", fechaCorta(LocalDate.of(1988, 3, 14)))
        assertNull(fechaDe("basura"))
        assertNull(instanteDe("basura"))
    }

    @Test
    fun `las iniciales ignoran lo que no es letra`() {
        assertEquals("MR", inicialesDe("Maria Rodriguez Sanchez"))
        assertEquals("", inicialesDe("+52 667"))
    }
}
