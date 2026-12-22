package com.example.data

data class BibleNumerologyEntry(
    val number: Int,
    val title: String,
    val symbolicMeaning: String,
    val oldTestamentUsage: String,
    val newTestamentUsage: String,
    val keyRefs: List<String>,
    val relatedNumbers: List<Int> = emptyList()
) {
    val numberText: String = number.toString()
}

object BibleNumerologyCatalog {

    val quickAccessNumbers: List<Int> = listOf(1, 3, 4, 6, 7, 8, 10, 12, 40, 70)

    val disclaimerText: String =
        "Nota de estudio: Este concentrado presenta el simbolismo literario, histórico y teológico de los números en las Escrituras. No promueve adivinación, superstición ni prácticas esotéricas."

    val entries: List<BibleNumerologyEntry> = listOf(
        BibleNumerologyEntry(
            number = 1,
            title = "Unidad divina y supremacía",
            symbolicMeaning = "Representa la unicidad absoluta de Dios, la primacía, la armonía del cuerpo espiritual y la suficiencia de una sola obra redentora.",
            oldTestamentUsage = "En el Shemá de Israel proclama que el Señor es uno y único Soberano sobre toda la creación, excluyendo toda idolatría.",
            newTestamentUsage = "Expresa la unidad esencial entre el Padre y el Hijo, un solo Mediador entre Dios y los hombres y la unidad de la Iglesia en un Espíritu.",
            keyRefs = listOf("Deuteronomio 6:4", "Zacarías 14:9", "Juan 10:30", "Efesios 4:4-6", "1 Timoteo 2:5"),
            relatedNumbers = listOf(10, 1000)
        ),
        BibleNumerologyEntry(
            number = 2,
            title = "Testimonio fiel y acuerdo",
            symbolicMeaning = "Simboliza confirmación jurídica, comunión, ayuda mutua, contraste entre dos caminos y validez de un testimonio veraz.",
            oldTestamentUsage = "La Ley exigía dos o tres testigos para establecer todo asunto; sueños repetidos dos veces confirmaban un decreto firme de Dios.",
            newTestamentUsage = "Jesús envió a sus discípulos de dos en dos para sostenerse mutuamente y confirmar la verdad, culminando en los dos testigos proféticos.",
            keyRefs = listOf("Deuteronomio 19:15", "Génesis 41:32", "Eclesiastés 4:9", "Marcos 6:7", "Apocalipsis 11:3"),
            relatedNumbers = listOf(12, 24)
        ),
        BibleNumerologyEntry(
            number = 3,
            title = "Plenitud divina y resurrección",
            symbolicMeaning = "Denota totalidad divina, énfasis superlativo, revelación trinitaria y cumplimiento firme al tercer día.",
            oldTestamentUsage = "Aparece en la triple aclamación angelical («Santo, santo, santo»), en la triple bendición sacerdotal y en la promesa de vida al tercer día.",
            newTestamentUsage = "Se manifiesta en la fórmula bautismal trinitaria, en la resurrección de Cristo al tercer día y en la tríada de fe, esperanza y amor.",
            keyRefs = listOf("Isaías 6:3", "Números 6:24-26", "Oseas 6:2", "Mateo 28:19", "1 Corintios 13:13"),
            relatedNumbers = listOf(30)
        ),
        BibleNumerologyEntry(
            number = 4,
            title = "Totalidad de la creación",
            symbolicMeaning = "Evoca la extensión completa del mundo creado: los cuatro puntos cardinales, las estaciones y los confines de la tierra.",
            oldTestamentUsage = "El río del Edén se dividía en cuatro brazos; los profetas ven cuatro seres vivientes y a Dios reuniendo a su pueblo de los cuatro confines.",
            newTestamentUsage = "Describe los cuatro vientos desde donde serán reunidos los escogidos y la adoración universal ante el trono celestial.",
            keyRefs = listOf("Génesis 2:10", "Ezequiel 1:5", "Isaías 11:12", "Mateo 24:31", "Apocalipsis 7:1"),
            relatedNumbers = listOf(40, 144)
        ),
        BibleNumerologyEntry(
            number = 5,
            title = "Gracia, provisión y responsabilidad",
            symbolicMeaning = "Suele asociarse con la bondad inmerecida de Dios, la suficiencia en la debilidad humana y la instrucción ordenada del Pentateuco.",
            oldTestamentUsage = "Refleja las cinco ofrendas principales del santuario, la porción quíntuple de gracia dada a Benjamín y las cinco piedras lisas de David.",
            newTestamentUsage = "Aparece en la multiplicación de los cinco panes, las cinco vírgenes prudentes y los cinco dones ministeriales para edificar la Iglesia.",
            keyRefs = listOf("Génesis 43:34", "1 Samuel 17:40", "Levítico 1:3", "Mateo 14:17", "Efesios 4:11"),
            relatedNumbers = listOf(50)
        ),
        BibleNumerologyEntry(
            number = 6,
            title = "Humanidad y límite terrenal",
            symbolicMeaning = "Representa la obra laboral del ser humano bajo el sol y lo que queda un paso antes de la plenitud del reposo divino (7).",
            oldTestamentUsage = "El hombre fue creado en el sexto día y se le mandó trabajar seis días antes del reposo sabático consagrado al Señor.",
            newTestamentUsage = "Se observa en las seis tinajas de agua de la purificación judía transformadas por Cristo y en el límite humano señalado en Apocalipsis.",
            keyRefs = listOf("Génesis 1:26-31", "Éxodo 20:9", "Rut 3:15", "Juan 2:6", "Apocalipsis 13:18"),
            relatedNumbers = listOf(666)
        ),
        BibleNumerologyEntry(
            number = 7,
            title = "Perfección espiritual y reposo",
            symbolicMeaning = "Es el número por excelencia de la plenitud, la consumación perfecta, el pacto santificado y el descanso en la obra de Dios.",
            oldTestamentUsage = "Dios reposó y santificó el séptimo día; Jericó cayó tras siete días de marcha y la Palabra se compara a plata refinada siete veces.",
            newTestamentUsage = "Jesús enseña un perdón pleno («setenta veces siete») y el Apocalipsis se estructura en sietes: iglesias, sellos, trompetas y copas.",
            keyRefs = listOf("Génesis 2:2-3", "Josué 6:4", "Salmos 12:6", "Mateo 18:21-22", "Apocalipsis 1:4"),
            relatedNumbers = listOf(70)
        ),
        BibleNumerologyEntry(
            number = 8,
            title = "Nuevo comienzo y regeneración",
            symbolicMeaning = "Al superar el ciclo completo de siete, simboliza una nueva creación, la vida resucitada y el inicio de una etapa redimida.",
            oldTestamentUsage = "La circuncisión del pacto se realizaba al octavo día, David fue el octavo hijo ungido rey y las fiestas culminaban en un octavo día santo.",
            newTestamentUsage = "Ocho personas fueron salvadas en el arca hacia un mundo renovado y Cristo resucitó al día siguiente del séptimo, inaugurando la nueva creación.",
            keyRefs = listOf("Génesis 17:12", "Levítico 23:36", "1 Samuel 16:10-11", "1 Pedro 3:20", "Lucas 24:1"),
            relatedNumbers = listOf(7)
        ),
        BibleNumerologyEntry(
            number = 9,
            title = "Finalidad solemne y fruto pleno",
            symbolicMeaning = "Marca la culminación de un periodo de juicio o cumplimiento y la madurez de los dones y virtudes espirituales.",
            oldTestamentUsage = "Abram recibió la confirmación del pacto a los noventa y nueve años; momentos decisivos de sitio y ayuno ocurrieron en el día noveno.",
            newTestamentUsage = "A la hora novena Jesús entregó su espíritu diciendo «Consumado es»; Pablo enumera nueve rasgos del fruto del Espíritu.",
            keyRefs = listOf("Génesis 17:1", "2 Reyes 25:3-4", "Mateo 27:45-46", "Lucas 17:17", "Gálatas 5:22-23")
        ),
        BibleNumerologyEntry(
            number = 10,
            title = "Orden moral, ley y prueba",
            symbolicMeaning = "Expresa totalidad ordenada de la ley divina, responsabilidad humana y periodos definidos de prueba y fidelidad.",
            oldTestamentUsage = "Resume la ley moral en los Diez Mandamientos, la intercesión por diez justos en Sodoma y la prueba de diez días de Daniel.",
            newTestamentUsage = "Presenta las diez vírgenes vigilantes, las diez dracmas buscadas con diligencia y una tribulación acotada de diez días.",
            keyRefs = listOf("Éxodo 20:1-17", "Génesis 18:32", "Daniel 1:12-15", "Mateo 25:1", "Apocalipsis 2:10"),
            relatedNumbers = listOf(1, 1000)
        ),
        BibleNumerologyEntry(
            number = 12,
            title = "Pueblo del pacto y gobierno",
            symbolicMeaning = "Simboliza la organización completa del pueblo de Dios, la autoridad delegada y el fundamento histórico y eterno de la redención.",
            oldTestamentUsage = "Las doce tribus de Israel, las doce piedras en el pectoral del sumo sacerdote y las doce piedras del altar restaurado por Elías.",
            newTestamentUsage = "Los doce apóstoles del Cordero, las doce cestas sobrantes y la Nueva Jerusalén con doce puertas y doce cimientos.",
            keyRefs = listOf("Génesis 49:28", "Éxodo 28:21", "Mateo 10:1-2", "Juan 6:13", "Apocalipsis 21:12-14"),
            relatedNumbers = listOf(24, 144)
        ),
        BibleNumerologyEntry(
            number = 14,
            title = "Pascua y linaje mesiánico",
            symbolicMeaning = "Como doble de siete, subraya la fidelidad generacional de las promesas de Dios y la fecha señalada de la liberación pascual.",
            oldTestamentUsage = "El cordero pascual se inmolaba el día catorce del mes primero, sellando la redención de Israel al salir de Egipto.",
            newTestamentUsage = "Mateo organiza la genealogía de Jesús en tres grupos de catorce generaciones para destacar su derecho mesiánico como Hijo de David.",
            keyRefs = listOf("Éxodo 12:6", "Génesis 31:41", "2 Crónicas 30:15", "Mateo 1:17", "2 Corintios 12:2"),
            relatedNumbers = listOf(7, 144)
        ),
        BibleNumerologyEntry(
            number = 24,
            title = "Sacerdocio y adoración celestial",
            symbolicMeaning = "Une el doble doce (12 + 12) como símbolo del sacerdocio continuo y de la representación unida del pueblo antiguo y neotestamentario.",
            oldTestamentUsage = "David organizó el servicio del templo en veinticuatro turnos sacerdotales y veinticuatro grupos de cantores para alabar sin cesar.",
            newTestamentUsage = "Los veinticuatro ancianos en tronos alrededor de Dios representan la adoración plena y constante de todo el pueblo redimido.",
            keyRefs = listOf("1 Crónicas 24:4", "1 Crónicas 25:31", "Apocalipsis 4:4", "Apocalipsis 4:10", "Apocalipsis 5:8"),
            relatedNumbers = listOf(12, 144)
        ),
        BibleNumerologyEntry(
            number = 30,
            title = "Madurez y consagración ministerial",
            symbolicMeaning = "Señala la edad de plenitud física y espiritual para asumir liderazgo, servicio sagrado o misión pública.",
            oldTestamentUsage = "Los levitas iniciaban su servicio en el tabernáculo a los treinta años; José y David comenzaron su gobierno a esa misma edad.",
            newTestamentUsage = "Jesús comenzó su ministerio público aproximadamente a los treinta años, y las treinta piezas de plata cumplieron la profecía de Zacarías.",
            keyRefs = listOf("Números 4:3", "Génesis 41:46", "2 Samuel 5:4", "Zacarías 11:12", "Lucas 3:23"),
            relatedNumbers = listOf(3)
        ),
        BibleNumerologyEntry(
            number = 40,
            title = "Prueba, purificación y preparación",
            symbolicMeaning = "Representa una etapa decisiva de disciplina, ayuno, probación o transición generacional antes de entrar en la promesa.",
            oldTestamentUsage = "El diluvio duró cuarenta días, Moisés pasó cuarenta días en el Sinaí e Israel peregrinó cuarenta años en el desierto.",
            newTestamentUsage = "Jesús ayunó cuarenta días venciendo la tentación y se apareció durante cuarenta días tras su resurrección instruyendo sobre el Reino.",
            keyRefs = listOf("Génesis 7:12", "Éxodo 24:18", "Números 14:34", "Mateo 4:2", "Hechos 1:3"),
            relatedNumbers = listOf(4)
        ),
        BibleNumerologyEntry(
            number = 50,
            title = "Jubileo, libertad y Pentecostés",
            symbolicMeaning = "Siete semanas más uno (7×7+1): proclama remisión de deudas, restitución de heredad y derramamiento del Espíritu.",
            oldTestamentUsage = "El año cincuenta era el Jubileo de libertad en toda la tierra, y cincuenta días después de la Pascua se celebraba la fiesta de las Semanas.",
            newTestamentUsage = "Al cumplirse el día de Pentecostés (quincuagésimo día), el Espíritu Santo descendió sobre la Iglesia inaugurando la cosecha universal.",
            keyRefs = listOf("Levítico 25:10", "Levítico 23:16", "Éxodo 18:21", "Hechos 2:1-4", "Lucas 7:41"),
            relatedNumbers = listOf(5)
        ),
        BibleNumerologyEntry(
            number = 70,
            title = "Universalidad, ancianato y restauración",
            symbolicMeaning = "Combina la plenitud (7) y el orden completo (10), reflejando liderazgo compartido, totalidad de las naciones y fin del exilio.",
            oldTestamentUsage = "Setenta ancianos ayudaron a Moisés; la tabla de naciones suma setenta pueblos y Judá cumplió setenta años de cautiverio antes de volver.",
            newTestamentUsage = "El Señor envió a setenta discípulos a anunciar el Reino a toda ciudad y ordenó perdonar «hasta setenta veces siete».",
            keyRefs = listOf("Números 11:16", "Génesis 10:32", "Jeremías 25:11", "Daniel 9:24", "Lucas 10:1"),
            relatedNumbers = listOf(7, 10)
        ),
        BibleNumerologyEntry(
            number = 144,
            title = "Plenitud del pueblo redimido (12 × 12)",
            symbolicMeaning = "Cuadrado de doce: expresa simetría perfecta, integridad inquebrantable y totalidad completa de los redimidos bajo el pacto.",
            oldTestamentUsage = "Anticipado en la estructura perfecta de las doce tribus y en el diseño cuadrado y proporcional del santuario y sus atrios.",
            newTestamentUsage = "Apocalipsis usa 144 000 (12 × 12 × 1000) para describir al pueblo sellado de Dios y 144 codos para la medida del muro santo.",
            keyRefs = listOf("Éxodo 28:21", "1 Crónicas 27:1", "Apocalipsis 7:4", "Apocalipsis 14:1", "Apocalipsis 21:17"),
            relatedNumbers = listOf(12, 14, 1000)
        ),
        BibleNumerologyEntry(
            number = 666,
            title = "Imperfección humana e idolatría",
            symbolicMeaning = "Triple seis: intensifica el límite humano que se queda corto de la perfección divina (7), simbolizando soberbia autosuficiente.",
            oldTestamentUsage = "Aparece en los seiscientos sesenta y seis talentos de oro anuales de Salomón, etapa en que la riqueza y la idolatría desviaron su corazón.",
            newTestamentUsage = "Apocalipsis 13:18 lo identifica expresamente como «número de hombre», emblema de un poder rebelde que exige adoración falsa.",
            keyRefs = listOf("1 Reyes 10:14", "2 Crónicas 9:13", "Daniel 3:1", "Apocalipsis 13:18"),
            relatedNumbers = listOf(6)
        ),
        BibleNumerologyEntry(
            number = 1000,
            title = "Inmensidad, fidelidad y reino pleno",
            symbolicMeaning = "Cubo de diez (10 × 10 × 10): figura poética de multitud incontable, fidelidad generacional ilimitada y triunfo soberano de Dios.",
            oldTestamentUsage = "Declara que Dios guarda su misericordia por mil generaciones, posee el ganado sobre mil collados y mil años ante Él son como un día.",
            newTestamentUsage = "Pedro recuerda que para el Señor un día es como mil años, y Apocalipsis presenta el reinado glorioso de Cristo por mil años.",
            keyRefs = listOf("Deuteronomio 7:9", "Salmos 50:10", "Salmos 90:4", "2 Pedro 3:8", "Apocalipsis 20:4"),
            relatedNumbers = listOf(1, 10, 144)
        )
    )

    private val indexedEntries: List<Pair<BibleNumerologyEntry, String>> by lazy {
        entries.map { entry ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(entry.numberText).append(' ')
                    append(entry.title).append(' ')
                    append(entry.symbolicMeaning).append(' ')
                    append(entry.oldTestamentUsage).append(' ')
                    append(entry.newTestamentUsage).append(' ')
                    entry.keyRefs.forEach { append(it).append(' ') }
                }
            )
            entry to blob
        }
    }

    fun filter(query: String): List<BibleNumerologyEntry> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return entries

        val digitsOnly = trimmed.filter { it.isDigit() }
        if (digitsOnly.isNotEmpty()) {
            val exactMatches = ArrayList<BibleNumerologyEntry>(1)
            val prefixMatches = ArrayList<BibleNumerologyEntry>()
            val containsMatches = ArrayList<BibleNumerologyEntry>()

            entries.forEach { entry ->
                when {
                    entry.numberText == digitsOnly -> exactMatches.add(entry)
                    entry.numberText.startsWith(digitsOnly) -> prefixMatches.add(entry)
                    entry.numberText.contains(digitsOnly) -> containsMatches.add(entry)
                }
            }
            return exactMatches + prefixMatches + containsMatches
        }

        val normQuery = SearchTextUtils.normalizeForSearch(trimmed)
        if (normQuery.isEmpty()) return entries
        return indexedEntries.mapNotNull { (entry, blob) ->
            if (blob.contains(normQuery)) entry else null
        }
    }
}
