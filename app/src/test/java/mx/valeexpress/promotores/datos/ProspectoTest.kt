package mx.valeexpress.promotores.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Lo que se prueba aqui es el texto que el promotor lee en la franja ambar y
 * en las listas. Si [Prospecto.queFalta] se equivoca, el promotor pide un
 * documento que ya tiene.
 */
class ProspectoTest {

    private fun prospecto(
        nombres: String = "Maria Guadalupe",
        paterno: String = "Rodriguez",
        documentos: List<Documento> = listOf(
            Documento(TipoDocumento.INE_FRENTE, entregado = true),
            Documento(TipoDocumento.INE_REVERSO, entregado = false),
        ),
        paso: PasoEmbudo = PasoEmbudo.INE,
        buro: Buro = Buro.SinConsultar,
    ) = Prospecto(
        id = "p-test",
        nombres = nombres,
        apellidoPaterno = paterno,
        apellidoMaterno = "Sanchez",
        telefono = "+52 667 104 2231",
        fechaNacimiento = "14 mar 1988",
        sexo = "Mujer",
        curp = "ROSM880314MSLDNR09",
        domicilio = Domicilio("Av. Alvaro Obregon", "1245", "Las Quintas", "Culiacan", "Sin."),
        paso = paso,
        seguimiento = Seguimiento.ME_TOCA,
        etapa = "Me toca a mi",
        documentos = documentos,
        buro = buro,
    )

    @Test
    fun `las iniciales toman el primer nombre y el apellido paterno`() {
        assertEquals("MR", prospecto().iniciales)
    }

    @Test
    fun `sin nombre ni apellido las iniciales quedan vacias en vez de reventar`() {
        assertEquals("", prospecto(nombres = "", paterno = "").iniciales)
    }

    @Test
    fun `el nombre corto es el de pila mas el paterno`() {
        assertEquals("Maria Rodriguez", prospecto().nombreCorto)
    }

    @Test
    fun `el nombre completo encadena los tres`() {
        assertEquals("Maria Guadalupe Rodriguez Sanchez", prospecto().nombreCompleto)
    }

    @Test
    fun `con una cara entregada el contador va en uno`() {
        assertEquals(1, prospecto().documentosEntregados)
    }

    @Test
    fun `falta solo el reverso y asi lo dice`() {
        assertEquals("Falta el reverso de la INE", prospecto().queFalta)
    }

    @Test
    fun `falta solo el frente y asi lo dice`() {
        val p = prospecto(
            documentos = listOf(
                Documento(TipoDocumento.INE_FRENTE, entregado = false),
                Documento(TipoDocumento.INE_REVERSO, entregado = true),
            ),
        )
        assertEquals("Falta el frente de la INE", p.queFalta)
    }

    @Test
    fun `sin ninguna cara entregada lo dice en una sola frase`() {
        val p = prospecto(documentos = TipoDocumento.entries.map { Documento(it, entregado = false) })
        assertEquals("Falta la INE por los dos lados", p.queFalta)
    }

    @Test
    fun `con la INE completa lo que falta es el buro`() {
        val p = prospecto(
            documentos = TipoDocumento.entries.map { Documento(it, entregado = true) },
            paso = PasoEmbudo.BURO,
        )
        assertEquals("Falta consultar el buro", p.queFalta)
    }

    @Test
    fun `pasado el buro y con todo entregado ya no falta nada`() {
        val p = prospecto(
            documentos = TipoDocumento.entries.map { Documento(it, entregado = true) },
            paso = PasoEmbudo.CONTRATO,
            buro = Buro.Aprobado(folio = "VE-2026-0401", fecha = "27 de noviembre de 2026"),
        )
        assertNull(p.queFalta)
    }

    @Test
    fun `sin documentos en la lista no inventa una frase de documentos`() {
        val p = prospecto(documentos = emptyList(), paso = PasoEmbudo.BURO)
        assertEquals("Falta consultar el buro", p.queFalta)
    }

    @Test
    fun `el embudo tiene cinco pasos numerados del uno al cinco`() {
        assertEquals(5, PasoEmbudo.total)
        assertEquals(listOf(1, 2, 3, 4, 5), PasoEmbudo.entries.map { it.numero })
    }
}
