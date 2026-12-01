package mx.valeexpress.promotores.datos

/**
 * Prospectos de ejemplo, los mismos cinco que estan dibujados en Figma.
 *
 * Viven aqui mientras no hay backend. Cuando lo haya, lo que cambia es el
 * repositorio, no las pantallas: ninguna conoce esta lista.
 */
internal object ProspectosDeEjemplo {

    val maria = Prospecto(
        id = "p-001",
        nombres = "Maria Guadalupe",
        apellidoPaterno = "Rodriguez",
        apellidoMaterno = "Sanchez",
        telefono = "+52 667 104 2231",
        fechaNacimiento = "14 mar 1988",
        sexo = "Mujer",
        curp = "ROSM880314MSLDNR09",
        domicilio = Domicilio("Av. Alvaro Obregon", "1245", "Las Quintas", "Culiacan", "Sin."),
        paso = PasoEmbudo.INE,
        seguimiento = Seguimiento.ME_TOCA,
        etapa = "Me toca a mi",
        documentos = listOf(
            Documento(TipoDocumento.INE_FRENTE, entregado = true),
            Documento(TipoDocumento.INE_REVERSO, entregado = false),
        ),
        buro = Buro.SinConsultar,
        proximaVisita = "Jueves 4 de diciembre, 11:00",
        notas = "Ya vende producto de otra marca. Prefiere que le escriban despues de las 4.",
    )

    val joseLuis = Prospecto(
        id = "p-002",
        nombres = "Jose Luis",
        apellidoPaterno = "Perez",
        apellidoMaterno = "Beltran",
        telefono = "+52 667 220 1188",
        fechaNacimiento = "2 jul 1979",
        sexo = "Hombre",
        curp = "PEBJ790702HSLRLS05",
        domicilio = Domicilio("Calle Rosales", "87", "Centro", "Culiacan", "Sin."),
        paso = PasoEmbudo.CONTRATO,
        seguimiento = Seguimiento.ME_TOCA,
        etapa = "Me toca a mi",
        documentos = TipoDocumento.entries.map { Documento(it, entregado = true) },
        buro = Buro.Aprobado(folio = "VE-2026-0401", fecha = "27 de noviembre de 2026"),
        proximaVisita = "Manana, 9:30",
        notas = "Quiere firmar en su local, no en la oficina.",
    )

    val anaCecilia = Prospecto(
        id = "p-003",
        nombres = "Ana Cecilia",
        apellidoPaterno = "Gamez",
        apellidoMaterno = "Lopez",
        telefono = "+52 667 118 7744",
        fechaNacimiento = "30 ene 1992",
        sexo = "Mujer",
        curp = "GALA920130MSLMPN02",
        domicilio = Domicilio("Blvd. Las Torres", "320", "Guadalupe", "Culiacan", "Sin."),
        paso = PasoEmbudo.BURO,
        seguimiento = Seguimiento.ESPERA_A_OTRO,
        etapa = "Esperando buro",
        documentos = TipoDocumento.entries.map { Documento(it, entregado = true) },
        buro = Buro.SinConsultar,
        notas = "Mando las dos fotos de la INE el lunes.",
    )

    val ricardo = Prospecto(
        id = "p-004",
        nombres = "Ricardo",
        apellidoPaterno = "Felix",
        apellidoMaterno = "Urias",
        telefono = "+52 667 309 5521",
        fechaNacimiento = "11 sep 1985",
        sexo = "Hombre",
        curp = "FEUR850911HSLLRC07",
        domicilio = Domicilio("Calle Juan Carrasco", "15", "Lomas", "Culiacan", "Sin."),
        paso = PasoEmbudo.CONTRATO,
        seguimiento = Seguimiento.ESPERA_A_OTRO,
        etapa = "Contrato en revision",
        documentos = TipoDocumento.entries.map { Documento(it, entregado = true) },
        buro = Buro.Aprobado(folio = "VE-2026-0377", fecha = "20 de noviembre de 2026"),
        notas = "Contrato enviado el lunes.",
    )

    val guadalupe = Prospecto(
        id = "p-005",
        nombres = "Guadalupe",
        apellidoPaterno = "Inzunza",
        apellidoMaterno = "Castro",
        telefono = "+52 667 441 2093",
        fechaNacimiento = "5 may 1990",
        sexo = "Mujer",
        curp = "IUCG900505MSLNSD01",
        domicilio = Domicilio("Calle Hidalgo", "402", "Tierra Blanca", "Culiacan", "Sin."),
        paso = PasoEmbudo.PEDIDO,
        seguimiento = Seguimiento.ME_TOCA,
        etapa = "Me toca a mi",
        documentos = TipoDocumento.entries.map { Documento(it, entregado = true) },
        buro = Buro.Aprobado(folio = "VE-2026-0310", fecha = "6 de noviembre de 2026"),
        notas = "Falta levantar su primer pedido.",
    )

    val todos: List<Prospecto> = listOf(maria, joseLuis, anaCecilia, ricardo, guadalupe)
}
