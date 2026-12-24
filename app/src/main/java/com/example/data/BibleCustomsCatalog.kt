package com.example.data

enum class CustomsCategory(val number: Int, val label: String) {
    VIDA_FAMILIAR(1, "Vida familiar y matrimonio"),
    ALIMENTACION_VESTIMENTA(2, "Alimentación, mesa y vestimenta"),
    TRABAJO_COMERCIO(3, "Trabajo, agricultura y comercio"),
    GOBIERNO_JUSTICIA(4, "Gobierno, justicia y leyes"),
    CULTO_FIESTAS(5, "Culto, fiestas y prácticas religiosas"),
    DUELO_SANIDAD(6, "Duelo, entierro y sanidad")
}

data class BibleCustomEntry(
    val id: String,
    val category: CustomsCategory,
    val periodTag: String,
    val title: String,
    val summary: String,
    val historicalCulturalContext: String,
    val interpretiveRelevance: String,
    val bibleRefs: List<String>
)

object BibleCustomsCatalog {

    val entries: List<BibleCustomEntry> = listOf(
        // 1. Vida familiar y matrimonio
        BibleCustomEntry(
            id = "desposorios_y_dote",
            category = CustomsCategory.VIDA_FAMILIAR,
            periodTag = "AT y NT",
            title = "Desposorios, dote (mohar) y contrato matrimonial",
            summary = "El matrimonio bíblico comenzaba con un compromiso legal vinculante llamado desposorio, sellado ante testigos mediante la entrega de la dote (mohar) o regalos a la familia de la novia.",
            historicalCulturalContext = "En Israel antiguo y en el judaísmo del siglo I, los desposorios (erusin / kiddushin) tenían plena validez jurídica aunque la pareja aún no cohabitara. Solo podían disolverse mediante carta formal de divorcio, y una infidelidad durante este período se consideraba adulterio. Posteriormente, tras preparar el hogar, ocurría la procesión nupcial y el banquete de bodas.",
            interpretiveRelevance = "Explica por qué José, estando solo desposado con María, necesitaba «dejarla secretamente» con discreción legal (Mateo 1:18-19) y por qué la Iglesia es presentada como una virgen desposada con Cristo mientras aguarda las bodas del Cordero.",
            bibleRefs = listOf("Génesis 24:53", "Deuteronomio 22:23-24", "Mateo 1:18-19", "2 Corintios 11:2")
        ),
        BibleCustomEntry(
            id = "genealogias_primogenitura",
            category = CustomsCategory.VIDA_FAMILIAR,
            periodTag = "AT y NT",
            title = "Genealogías, herencia y derecho de primogenitura",
            summary = "Los registros genealógicos preservaban la identidad tribal, la propiedad de la tierra familiar y la doble porción de herencia asignada al primogénito junto con el liderazgo del clan.",
            historicalCulturalContext = "La posesión de la tierra en Israel estaba ligada al linaje (nahalah) y no debía enajenarse permanentemente. Al primogénito le correspondía una doble porción de los bienes paternos y la responsabilidad de sostener a la madre viuda y proteger a la familia. El matrimonio de levirato aseguraba que el nombre del hermano fallecido no se extinguiera.",
            interpretiveRelevance = "Aclara la importancia teológica de las genealogías de Mateo 1 y Lucas 3 para demostrar el derecho mesiánico de Jesús, el peso espiritual de que Esaú despreciara su primogenitura y el título de Cristo como «primogénito» con preeminencia sobre toda la creación.",
            bibleRefs = listOf("Génesis 25:31-34", "Deuteronomio 21:17", "Rut 4:10", "Mateo 1:1", "Colosenses 1:15")
        ),
        BibleCustomEntry(
            id = "hospitalidad_en_el_hogar",
            category = CustomsCategory.VIDA_FAMILIAR,
            periodTag = "AT y NT",
            title = "Hospitalidad sagrada, lavamiento de pies y mesa abierta",
            summary = "Recibir al viajero con agua para los pies, pan recién horneado, aceite y protección bajo el propio techo constituía un deber moral sagrado en el antiguo Oriente Próximo.",
            historicalCulturalContext = "Sin posadas seguras en la mayoría de los caminos, los viajeros dependían de la acogida de los aldeanos. El anfitrión ofrecía agua para lavar el polvo de las sandalias, un beso de paz y alimento inmediato. Rehusar este trato a un invitado de honor equivalía a un desaire público; proteger al huésped obligaba incluso a arriesgar la vida.",
            interpretiveRelevance = "Da fuerza al reproche de Jesús a Simón el fariseo en casa (Lucas 7:44-46), ilumina el acto de humildad suprema al lavar los pies a sus discípulos en Juan 13 y explica la exhortación apostólica a practicar la hospitalidad sin murmuraciones.",
            bibleRefs = listOf("Génesis 18:2-8", "Lucas 7:44-46", "Juan 13:4-5", "Hebreos 13:2")
        ),

        // 2. Alimentación, mesa y vestimenta
        BibleCustomEntry(
            id = "leyes_dieteticas_limpio_inmundo",
            category = CustomsCategory.ALIMENTACION_VESTIMENTA,
            periodTag = "AT y NT",
            title = "Leyes dietéticas: alimentos puros e impuros (kashrut)",
            summary = "La Torá clasificaba los animales terrestres, acuáticos y aves en limpios e inmundos para separar ritualmente a Israel de las costumbres religiosas paganas.",
            historicalCulturalContext = "Según Levítico 11, solo eran aptos los cuadrúpedos de pezuña hendida que rumian, los peces con aletas y escamas, y ciertas aves no carroñeras; además estaba estrictamente prohibido consumir sangre. En tiempos del Nuevo Testamento, la mesa kasher marcaba la frontera social entre judíos y gentiles.",
            interpretiveRelevance = "Permite entender el impacto de la visión del lienzo descendiendo del cielo a Pedro en Hechos 10: la abolición de la distinción alimentaria simbolizaba la plena aceptación de los gentiles en el pueblo de Dios sin someterse a barreras rituales previas.",
            bibleRefs = listOf("Levítico 11:2-3", "Levítico 17:11", "Marcos 7:18-19", "Hechos 10:13-15")
        ),
        BibleCustomEntry(
            id = "pan_vino_comidas_comunidad",
            category = CustomsCategory.ALIMENTACION_VESTIMENTA,
            periodTag = "AT y NT",
            title = "Pan diario, vino y cenar en comunidad (deipnon)",
            summary = "Compartir la cena principal y partir el pan significaba alianza íntima, reconciliación y comunión de pacto; invitar a alguien a cenar juntos sellaba la amistad bajo un mismo techo.",
            historicalCulturalContext = "El trigo y la cebada eran la base de la alimentación diaria en tortas planas partidas con la mano. Mientras al mediodía se tomaba un bocado ligero, al caer la tarde se celebraba la cena principal (deipnon), una comida pausada en la que los comensales compartían pan, vino diluido y diálogo cercano. En el mundo antiguo, llamar a la puerta de una casa y recibir apertura para cenar juntos implicaba aceptación personal y paz profunda.",
            interpretiveRelevance = "Ilumina el significado de Apocalipsis 3:20 («si alguno oye mi voz y abre la puerta, entraré a él, y cenaré con él, y él conmigo») como promesa de comunión íntima y restauración, así como el escándalo de los fariseos al ver a Jesús cenar con publicanos y la «fracción del pan» en Hechos 2.",
            bibleRefs = listOf("Génesis 14:18", "Mateo 26:26-27", "Lucas 15:2", "Hechos 2:46", "Apocalipsis 3:20")
        ),
        BibleCustomEntry(
            id = "tunicas_mantos_y_tzitzit",
            category = CustomsCategory.ALIMENTACION_VESTIMENTA,
            periodTag = "AT y NT",
            title = "Túnica (chitón), manto (himatión) y flecos sagrados (tzitzit)",
            summary = "La vestimenta básica constaba de una túnica interior ceñida con cinturón y un manto exterior amplio que servía también como abrigo nocturno y llevaba flecos recordatorios de la Ley.",
            historicalCulturalContext = "Números 15 ordenaba colocar flecos o borlas (tzitzit) con un cordón azul en las cuatro esquinas del manto exterior. El manto era tan valioso para un pobre que la Ley prohibía retenerlo en prenda después de la puesta del sol. Ceñirse los lomos significaba recoger la túnica larga bajo el cinto para caminar o trabajar sin tropiezo.",
            interpretiveRelevance = "Ilumina por qué la mujer con flujo de sangre tocó específicamente el borde/fleco (kraspedon) del manto de Jesús en Mateo 9:20, qué significa «ceñir los lomos de vuestro entendimiento» en 1 Pedro 1:13 y el gesto de entregar túnica y capa.",
            bibleRefs = listOf("Éxodo 22:26-27", "Números 15:38", "Mateo 5:40", "Mateo 9:20", "1 Pedro 1:13")
        ),

        // 3. Trabajo, agricultura y comercio
        BibleCustomEntry(
            id = "siembra_cosecha_espigueo",
            category = CustomsCategory.TRABAJO_COMERCIO,
            periodTag = "AT y NT",
            title = "Ciclo agrícola, eras de trilla y ley del espigueo",
            summary = "La economía israelita giraba en torno a las lluvias tempranas y tardías para la cebada, el trigo, la vid y el olivo, garantizando el derecho de los pobres a espigar en los bordes del campo.",
            historicalCulturalContext = "En otoño (octubre-noviembre) las lluvias tempranas ablandaban la tierra para el arado y la siembra; las lluvias tardías de primavera (marzo-abril) maduraban el grano antes de la siega. En la era, situada en lugares altos y ventosos, se trillaba y aventaba la paja con horquillas. La Torá prohibía segar las esquinas o recoger las espigas caídas para sostener al extranjero, al huérfano y a la viuda.",
            interpretiveRelevance = "Contextualiza la historia de Rut espigando tras los segadores de Booz, las metáforas de Juan el Bautista sobre el aventador y el trigo en la era, y la enseñanza de Jesús en la parábola del sembrador que arroja semilla al voleo antes de arar.",
            bibleRefs = listOf("Levítico 19:9-10", "Deuteronomio 11:14", "Rut 2:2-7", "Mateo 3:12", "Mateo 13:3-8")
        ),
        BibleCustomEntry(
            id = "pastoreo_y_redil",
            category = CustomsCategory.TRABAJO_COMERCIO,
            periodTag = "AT y NT",
            title = "Pastoreo nómada, cayado, vara y puerta del redil",
            summary = "El pastor caminaba delante del rebaño guiándolo con su voz, defendía a las ovejas con la vara y dormía literalmente en la abertura del redil como puerta protectora.",
            historicalCulturalContext = "En Judea, los pastores conocían a cada oveja por nombre propio y nunca las arreaban desde atrás sino que las llamaban desde el frente. Llevaban una vara corta con cabeza reforzada para espantar lobos y un cayado curvo para guiar o rescatar ovejas atrapadas. De noche, en rediles de piedra sin portón de madera, el pastor se acostaba atravesado en la entrada.",
            interpretiveRelevance = "Revela el sentido literal de la doble afirmación de Jesús en Juan 10: «Yo soy la puerta de las ovejas» y «Yo soy el buen pastor», así como la diferencia entre «tu vara y tu cayado» en Salmos 23:4.",
            bibleRefs = listOf("Salmos 23:1-4", "Ezequiel 34:11-12", "Lucas 15:4-6", "Juan 10:1-11")
        ),
        BibleCustomEntry(
            id = "pesos_medidas_monedas",
            category = CustomsCategory.TRABAJO_COMERCIO,
            periodTag = "AT y NT",
            title = "Pesos, medidas y monedas bíblicas (siclo, talento, denario)",
            summary = "Antes de la acuñación de moneda, los pagos se realizaban pesando plata en balanzas; en época grecorromana circulaban dracmas, denarios romanos y siclos tirios para el templo.",
            historicalCulturalContext = "En el Antiguo Testamento un siclo era una unidad de peso (~11.4 gramos) y un talento equivalía a 3,000 siclos (~34 kg). En el Nuevo Testamento, el denario era el salario habitual de un jornalero por un día de trabajo (~16 gramos menos en plata), mientras el talento representaba unos 6,000 denarios, casi veinte años de jornal obrero.",
            interpretiveRelevance = "Permite dimensionar la magnitud desproporcionada en la parábola de los dos deudores (Mateo 18:24: diez mil talentos frente a cien denarios), el valor del perfume de nardo puro en Juan 12 (trescientos denarios, casi un año de salario) y la justicia comercial exigida en Proverbios.",
            bibleRefs = listOf("Génesis 23:16", "Proverbios 11:1", "Mateo 18:24-28", "Mateo 20:2", "Lucas 15:8")
        ),

        // 4. Gobierno, justicia y leyes
        BibleCustomEntry(
            id = "ancianos_puerta_ciudad",
            category = CustomsCategory.GOBIERNO_JUSTICIA,
            periodTag = "Antiguo Testamento",
            title = "Ancianos y transacciones legales a la puerta de la ciudad",
            summary = "La puerta fortificada de las ciudades amuralladas funcionaba como ayuntamiento, tribunal público y notaría donde los ancianos validaban juicios y compraventas ante testigos.",
            historicalCulturalContext = "Las puertas dobles o triples de ciudades bíblicas contaban con cámaras laterales y bancos de piedra donde se sentaban los ancianos desde temprano. Allí se redactaban acuerdos familiares, se redimían heredades y se entregaba simbólicamente el calzado para ratificar la cesión de un derecho de redención.",
            interpretiveRelevance = "Explica la escena completa de Booz convocando a diez ancianos a la puerta de Belén en Rut 4, el elogio al esposo reconocido «en las puertas» en Proverbios 31:23 y el sentido de la frase «las puertas del Hades no prevalecerán» (consejos y poderes del enemigo).",
            bibleRefs = listOf("Génesis 23:10", "Deuteronomio 21:19", "Rut 4:1-8", "Proverbios 31:23")
        ),
        BibleCustomEntry(
            id = "tribunales_y_testigos",
            category = CustomsCategory.GOBIERNO_JUSTICIA,
            periodTag = "AT y NT",
            title = "Tribunales mosaicos, Sanedrín y regla de dos o tres testigos",
            summary = "La justicia bíblica exigía imparcialidad sin acepción de personas y prohibía condenar a nadie por el solo testimonio de un testigo único.",
            historicalCulturalContext = "Deuteronomio 19:15 establecía que todo asunto judicial debía sostenerse por boca de dos o tres testigos concordantes, quienes además asumían responsabilidad si declaraban falsamente. En época del Nuevo Testamento, el Sanedrín de Jerusalén actuaba como corte suprema religiosa y civil bajo supervisión del prefecto romano, que se reservaba la pena capital (ius gladii).",
            interpretiveRelevance = "Aclara por qué el Sanedrín necesitó llevar a Jesús ante Poncio Pilato para ejecutar la sentencia, por qué la acusación contra Jesús requería concordancia de testigos y el procedimiento de disciplina eclesial en Mateo 18:16 y 2 Corintios 13:1.",
            bibleRefs = listOf("Deuteronomio 19:15", "Mateo 18:16", "Juan 18:31", "2 Corintios 13:1")
        ),
        BibleCustomEntry(
            id = "dominio_romano_impuestos_ciudadania",
            category = CustomsCategory.GOBIERNO_JUSTICIA,
            periodTag = "Nuevo Testamento",
            title = "Dominio romano, publicanos, impuestos y ciudadanía",
            summary = "Judea y Galilea soportaban tributos imperiales cobrados por contratistas locales (publicanos), además del impuesto del templo, mientras la ciudadanía romana otorgaba protección judicial especial.",
            historicalCulturalContext = "Roma arrendaba la recaudación de aranceles y tributos a recaudadores locales (telonai) que cobraban margen adicional, por lo que eran considerados traidores e impuros. Los soldados romanos podían obligar legalmente a un civil a cargar equipo por una milla (angaria). Por otro lado, un ciudadano romano tenía derecho a no ser azotado sin juicio y a apelar al tribunal del César.",
            interpretiveRelevance = "Da contexto exacto al «andad con él dos millas» del Sermón del Monte (Mateo 5:41), al dilema político de pagar tributo con el denario que llevaba la efigie del César, al pez con el estatero para el impuesto del templo y a la apelación de Pablo en Hechos 22 y 25.",
            bibleRefs = listOf("Mateo 5:41", "Mateo 17:24-27", "Mateo 22:19-21", "Hechos 22:25", "Romanos 13:6-7")
        ),

        // 5. Culto, fiestas y prácticas religiosas
        BibleCustomEntry(
            id = "sabado_y_sinagoga",
            category = CustomsCategory.CULTO_FIESTAS,
            periodTag = "AT y NT",
            title = "Día de reposo (Shabat) y liturgia de la sinagoga",
            summary = "El Shabat consagraba el séptimo día de puesta de sol a puesta de sol como señal del pacto; en las sinagogas locales se leían la Torá y los Profetas y se invitaba a maestros a exhortar.",
            historicalCulturalContext = "Tras el exilio babilónico surgieron las sinagogas como centros comunitarios de oración, estudio de las Escrituras y enseñanza escolar fuera del Templo de Jerusalén. El culto sabático incluía la recitación del Shemá, oraciones, lectura semanal de la Ley (parashá), lectura de los Profetas (haftará) y una palabra de exhortación dirigida a varones capacitados o visitantes reconocidos.",
            interpretiveRelevance = "Explica por qué Jesús pudo levantarse a leer el rollo de Isaías en Nazaret (Lucas 4:16-21), por qué los líderes de sinagoga en Antioquía invitaron a Pablo a hablar después de la lectura y la tensión con las tradiciones farisaicas sobre sanar en sábado.",
            bibleRefs = listOf("Éxodo 20:8-10", "Lucas 4:16-21", "Hechos 13:15", "Colosenses 2:16-17")
        ),
        BibleCustomEntry(
            id = "pascua_pentecostes_tabernaculos",
            category = CustomsCategory.CULTO_FIESTAS,
            periodTag = "AT y NT",
            title = "Pascua, Pentecostés y Tabernáculos (fiestas de peregrinaje)",
            summary = "Tres veces al año todo varón israelita peregrinaba a Jerusalén para celebrar la liberación de Egipto (Pascua), las primicias de la siega (Pentecostés) y la provisión en el desierto (Tabernáculos).",
            historicalCulturalContext = "En la Pascua (Nisán) se sacrificaban miles de corderos y se eliminaba toda levadura de los hogares. Cincuenta días después, Pentecostés (Shavuot) reunía peregrinos de toda la diáspora mediterránea ofreciendo primicias del trigo. En otoño, la Fiesta de los Tabernáculos (Sukkot) incluía habitar en enramadas, libaciones de agua desde Siloé y grandes candelabros nocturnos en el patio del templo.",
            interpretiveRelevance = "Ilumina el trasfondo de la última cena y crucifixión de Jesús en Pascua, el alcance multinacional de la venida del Espíritu Santo en Pentecostés (Hechos 2) y el poderoso simbolismo de Jesús proclamando «si alguno tiene sed, venga a mí» en el gran día de Tabernáculos.",
            bibleRefs = listOf("Éxodo 12:14", "Levítico 23:15-16", "Juan 7:2", "Juan 7:37-38", "Hechos 2:1")
        ),
        BibleCustomEntry(
            id = "templo_y_sacrificios",
            category = CustomsCategory.CULTO_FIESTAS,
            periodTag = "AT y NT",
            title = "El Templo, sus atrios y el sistema sacrificial",
            summary = "El Templo se organizaba en atrios de santidad creciente hasta el Lugar Santísimo, adonde solo el sumo sacerdote ingresaba una vez al año con sangre expiatoria.",
            historicalCulturalContext = "El complejo herodiano del siglo I contaba con el amplio Atrio de los Gentiles, el Atrio de las Mujeres, el Atrio de Israel y el de los Sacerdotes frente al altar de los holocaustos. El velo interior separaba el Lugar Santo del Lugar Santísimo. Cada sacrificio —holocausto, ofrenda de paz o por el pecado— requería animales sin defecto e imposición de manos del oferente.",
            interpretiveRelevance = "Da plena claridad al argumento entero de la epístola a los Hebreos sobre el sacrificio único de Cristo, explica el rasgamiento del velo en la muerte de Jesús y el motivo del celo de Jesús al expulsar mercaderes del Atrio de los Gentiles («casa de oración para todas las naciones»).",
            bibleRefs = listOf("Levítico 1:3-4", "Marcos 11:17", "Mateo 27:51", "Hebreos 9:7", "Hebreos 10:12")
        ),

        // 6. Duelo, entierro y sanidad
        BibleCustomEntry(
            id = "ritos_de_luto_duelo",
            category = CustomsCategory.DUELO_SANIDAD,
            periodTag = "AT y NT",
            title = "Ritos de luto: rasgar vestidos, cilicio, ceniza y plañideras",
            summary = "El duelo en el mundo bíblico se expresaba comunitariamente rasgando las vestiduras, vistiéndose de tela áspera (cilicio), ayunando y entonando endechas con flautistas y plañideras.",
            historicalCulturalContext = "Ante una muerte o calamidad grave, el doliente rasgaba su manto sobre el pecho, se descalzaba y echaba polvo sobre la cabeza. Incluso familias humildes contrataban plañideras profesionales y tocadores de flauta para acompañar el duelo durante siete días de condolencias vecinales (shivá).",
            interpretiveRelevance = "Explica la escena de Marcos 5:38 al entrar Jesús en casa de Jairo y hallar alboroto de plañideras que luego se burlan al oír que la niña duerme, el consuelo vecinal a Marta y María en Betania y el gesto del sumo sacerdote rasgando sus vestiduras en el juicio de Jesús.",
            bibleRefs = listOf("2 Samuel 1:11", "Mateo 26:65", "Marcos 5:38-39", "Juan 11:31")
        ),
        BibleCustomEntry(
            id = "sepulcros_excavados_uncion",
            category = CustomsCategory.DUELO_SANIDAD,
            periodTag = "AT y NT",
            title = "Sepulcros excavados en roca, lienzos y especias aromáticas",
            summary = "Por el clima cálido y las normas de pureza, los cuerpos eran lavados, envueltos con lienzos y especias aromáticas, y depositados el mismo día en tumbas talladas en piedra caliza.",
            historicalCulturalContext = "Las sepulturas familiares acomodadas consistían en cámaras excavadas en la ladera rocosa con repisas o nichos interiores (kokhim), selladas con una gran piedra circular que rodaba por un canal inclinado. Al cabo de un año, los huesos secos se recogían en osarios de piedra caliza. Por el contacto con cadáveres, tocar un sepulcro transmitía impureza ceremonial durante siete días.",
            interpretiveRelevance = "Aclara por qué José de Arimatea apresuró el entierro antes del anochecer del sábado, por qué las mujeres llevaron especias en la mañana del domingo, la preocupación de «¿quién nos removerá la piedra?» y la metáfora de «sepulcros blanqueados» (pintados con cal antes de Pascua para evitar impureza accidental).",
            bibleRefs = listOf("Números 19:11", "Mateo 23:27", "Mateo 27:59-60", "Lucas 23:56", "Juan 19:40")
        ),
        BibleCustomEntry(
            id = "aceites_y_purificacion",
            category = CustomsCategory.DUELO_SANIDAD,
            periodTag = "AT y NT",
            title = "Aceites medicinales, vino y abluciones de purificación ritual",
            summary = "El aceite de oliva y el vino se empleaban como bálsamo y antiséptico común para heridas, mientras las tinajas de piedra servían para lavamientos rituales antes de comer y reintegrar sanados.",
            historicalCulturalContext = "Los médicos y cuidadores usaban vino para desinfectar llagas y aceite de oliva para suavizar y vendar la piel. Por otro lado, la pureza ritual distinguía entre limpieza física y aptitud para el culto: los leprosos sanados debían presentarse al sacerdote con ofrenda de verificación, y en los hogares judíos se guardaban grandes tinajas de piedra (material que no contraía impureza según la tradición oral) para lavar manos y copas.",
            interpretiveRelevance = "Enriquece la comprensión del buen samaritano vendando heridas con aceite y vino (Lucas 10:34), la orden de Jesús a los diez leprosos «id, mostraos a los sacerdotes», el detalle de las seis tinajas de piedra en las bodas de Caná (Juan 2:6) y la unción con aceite acompañada de oración en Santiago 5:14.",
            bibleRefs = listOf("Levítico 14:2", "Lucas 10:34", "Lucas 17:14", "Juan 2:6", "Santiago 5:14")
        )
    )

    private data class IndexedCustomEntry(
        val entry: BibleCustomEntry,
        val normalizedIndex: String
    )

    private val indexedEntries: List<IndexedCustomEntry> by lazy {
        entries.map { entry ->
            val combined = buildString {
                append(entry.category.label).append(' ')
                append(entry.periodTag).append(' ')
                append(entry.title).append(' ')
                append(entry.summary).append(' ')
                append(entry.historicalCulturalContext).append(' ')
                append(entry.interpretiveRelevance).append(' ')
                append(entry.bibleRefs.joinToString(" "))
            }
            IndexedCustomEntry(
                entry = entry,
                normalizedIndex = SearchTextUtils.normalizeForSearch(combined)
            )
        }
    }

    fun filter(
        query: String,
        selectedCategory: CustomsCategory?
    ): List<BibleCustomEntry> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        val tokens = normQuery.split(' ').filter { it.isNotBlank() }
        return indexedEntries.mapNotNull { indexed ->
            val matchesCat = selectedCategory == null || indexed.entry.category == selectedCategory
            if (!matchesCat) return@mapNotNull null
            val matchesQuery = tokens.isEmpty() || tokens.all { token ->
                indexed.normalizedIndex.contains(token)
            }
            if (matchesQuery) indexed.entry else null
        }
    }
}
