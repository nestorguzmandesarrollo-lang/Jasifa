package com.example.data

data class TheologyDivision(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val summary: String,
    val keyPoints: List<String>,
    val bibleRefs: List<String>,
    val keywords: List<String> = emptyList()
)

object SystematicTheologyCatalog {

    val divisions: List<TheologyDivision> = listOf(
        TheologyDivision(
            id = "bibliologia",
            number = 1,
            title = "Bibliología",
            subtitle = "Doctrina de la Escritura",
            summary = "Estudia cómo Dios se da a conocer mediante la creación y, de manera definitiva, por medio de las Sagradas Escrituras inspiradas, veraces y suficientes para la fe y la vida.",
            keyPoints = listOf(
                "Revelación general y especial: Dios manifiesta su gloria en la creación y en la conciencia, y se revela redentoramente en Cristo y la Escritura.",
                "Inspiración plenaria y verbal: los autores humanos escribieron movidos por el Espíritu Santo de modo que el texto bíblico es Palabra de Dios.",
                "Autoridad e inerrancia: la Escritura es fiel en todo lo que afirma y constituye la norma suprema de doctrina y conducta.",
                "Iluminación y suficiencia: el Espíritu capacita al creyente para comprender, discernir y obedecer toda la Palabra."
            ),
            bibleRefs = listOf("2 Timoteo 3:16", "Hebreos 4:12", "Salmos 19:1", "2 Pedro 1:21", "Salmos 119:105"),
            keywords = listOf("revelación", "inspiración", "autoridad", "inerrancia", "iluminación", "canon", "palabra")
        ),
        TheologyDivision(
            id = "teologia_propia",
            number = 2,
            title = "Teología Propia",
            subtitle = "Doctrina de Dios",
            summary = "Contempla la existencia, el carácter y las obras del Dios vivo: uno en esencia y eternamente existente en tres personas —Padre, Hijo y Espíritu Santo—, soberano sobre toda la creación.",
            keyPoints = listOf(
                "Existencia y aseidad: Dios existe por sí mismo, es eterno y fuente de toda vida.",
                "Atributos incomunicables: inmutabilidad, eternidad, omnipresencia, omnisciencia y omnipotencia.",
                "Atributos comunicables: santidad, amor, justicia, verdad, sabiduría y misericordia reflejados en sus pactos.",
                "Soberanía y providencia: Dios sustenta, gobierna y dirige toda la historia hacia su gloria y el bien de su pueblo.",
                "Trinidad: un solo Dios verdadero en tres personas distintas (Padre, Hijo y Espíritu Santo), coiguales y coeternas."
            ),
            bibleRefs = listOf("Génesis 1:1", "Deuteronomio 6:4", "Isaías 6:3", "Mateo 28:19", "Romanos 11:36", "1 Juan 4:8"),
            keywords = listOf("trinidad", "atributos", "soberanía", "providencia", "pacto", "padre", "santidad")
        ),
        TheologyDivision(
            id = "cristologia",
            number = 3,
            title = "Cristología",
            subtitle = "Doctrina de Cristo",
            summary = "Examina la persona y la obra de Jesucristo, el Hijo eterno de Dios hecho carne para cumplir las promesas del pacto, reconciliar al mundo y reinar como Señor resucitado.",
            keyPoints = listOf(
                "Preexistencia y deidad: el Verbo eterno estaba con Dios y era Dios antes de la fundación del mundo.",
                "Encarnación y unión hipostática: en Jesús coexisten sin confusión ni división su naturaleza plenamente divina y su naturaleza plenamente humana.",
                "Obra redentora: su vida perfecta, obediencia y muerte sacrificial en la cruz logran expiación, propiciación y perdón.",
                "Resurrección y exaltación: resucitó corporalmente al tercer día, ascendió al cielo e intercede como Sumo Sacerdote y Rey."
            ),
            bibleRefs = listOf("Juan 1:1", "Juan 1:14", "Filipenses 2:6", "Colosenses 1:15", "Hebreos 4:14", "1 Corintios 15:3"),
            keywords = listOf("encarnación", "unión hipostática", "expiación", "resurrección", "verbo", "logos", "cruz")
        ),
        TheologyDivision(
            id = "pneumatologia",
            number = 4,
            title = "Pneumatología",
            subtitle = "Doctrina del Espíritu Santo",
            summary = "Aborda la persona divina del Espíritu Santo y su obra activa en la creación, el nuevo nacimiento, la morada en los creyentes y la capacitación de la Iglesia.",
            keyPoints = listOf(
                "Deidad y personalidad: el Espíritu Santo posee intelecto, voluntad y atributos divinos; es Dios mismo actuando con poder.",
                "Regeneración y sello: convence de pecado, imparte vida nueva y sella al creyente como garantía de la herencia.",
                "Morada y santificación: habita permanentemente en el hijo de Dios, produciendo su fruto y transformándolo a la imagen de Cristo.",
                "Dones espirituales: reparte capacidades de gracia para servir, enseñar y edificar al cuerpo de Cristo."
            ),
            bibleRefs = listOf("Génesis 1:2", "Juan 14:16", "Hechos 1:8", "Romanos 8:9", "Gálatas 5:22", "Efesios 6:17"),
            keywords = listOf("espíritu santo", "regeneración", "morada", "santificación", "dones", "fruto", "ruaj")
        ),
        TheologyDivision(
            id = "antropologia_biblica",
            number = 5,
            title = "Antropología Bíblica",
            subtitle = "Doctrina del ser humano",
            summary = "Presenta el origen, la dignidad y la constitución del ser humano creado por Dios a su imagen y semejanza para vivir en comunión con Él y administrar la creación.",
            keyPoints = listOf(
                "Imagen de Dios (imago Dei): cada ser humano —hombre y mujer— refleja el carácter relacional, moral y racional del Creador.",
                "Propósito y vocación: fuimos creados para adorar a Dios, amar al prójimo y ejercer mayordomía fiel sobre la tierra.",
                "Unidad cuerpo y alma/espíritu: la Escritura describe al hombre como una unidad integral físico-espiritual (destacando las perspectivas dicotómica y tricotómica en su dimensión interior)."
            ),
            bibleRefs = listOf("Génesis 1:27", "Génesis 2:7", "Salmos 8:4", "1 Tesalonicenses 5:23", "Hebreos 4:12"),
            keywords = listOf("imago dei", "imagen de dios", "alma", "espíritu", "cuerpo", "creación", "hombre")
        ),
        TheologyDivision(
            id = "hamartiologia",
            number = 6,
            title = "Hamartiología",
            subtitle = "Doctrina del pecado",
            summary = "Analiza el origen del pecado, su entrada en la historia mediante la caída y sus consecuencias espirituales, morales y cósmicas sobre toda la humanidad.",
            keyPoints = listOf(
                "La caída: por desobediencia libre a la Palabra de Dios, Adán y Eva quebrantaron la comunión original en el Edén.",
                "Naturaleza del pecado: es incredulidad, rebelión contra la ley de Dios y desviación de su gloria.",
                "Pecado original y culpa: toda la humanidad hereda una naturaleza inclinada al pecado y queda bajo condenación justa.",
                "Consecuencias integrales: muerte espiritual, separación de Dios, muerte física y sujeción de la creación a vanidad hasta la redención."
            ),
            bibleRefs = listOf("Génesis 3:6", "Salmos 51:5", "Romanos 3:23", "Romanos 5:12", "Romanos 6:23", "Efesios 2:1"),
            keywords = listOf("caída", "pecado original", "culpa", "muerte", "transgresión", "adán")
        ),
        TheologyDivision(
            id = "soteriologia",
            number = 7,
            title = "Soteriología",
            subtitle = "Doctrina de la salvación",
            summary = "Describe el plan de gracia por el cual Dios rescata, perdona, adopta y transforma al pecador en Cristo desde la eternidad hasta la gloria venidera.",
            keyPoints = listOf(
                "Elección y llamamiento: la salvación brota de la gracia soberana de Dios en el nuevo pacto y del llamado eficaz del Evangelio.",
                "Regeneración, fe y arrepentimiento: el Espíritu vivifica el corazón para volverse del pecado y confiar en Cristo.",
                "Justificación y adopción: Dios declara justo al creyente por la fe imputándole la justicia de Cristo y lo recibe como hijo.",
                "Santificación y glorificación: crecimiento continuo en santidad durante esta vida hasta la resurrección y perfección final."
            ),
            bibleRefs = listOf("Juan 3:16", "Romanos 5:1", "Romanos 8:28", "Romanos 8:30", "Efesios 2:8", "Tito 3:5"),
            keywords = listOf("gracia", "justificación", "elección", "llamamiento", "fe", "arrepentimiento", "adopción", "pacto")
        ),
        TheologyDivision(
            id = "eclesiologia",
            number = 8,
            title = "Eclesiología",
            subtitle = "Doctrina de la Iglesia",
            summary = "Estudia la identidad, estructura y misión de la comunidad redimida por Cristo en su dimensión universal y en cada congregación local.",
            keyPoints = listOf(
                "Naturaleza y metáforas: es el cuerpo de Cristo, el pueblo del pacto, la familia de Dios y el templo del Espíritu Santo.",
                "Misión integral: adorar a Dios, edificar a los santos en la Palabra y proclamar el Evangelio a todas las naciones.",
                "Liderazgo bíblico: pastores/ancianos que velan por la enseñanza y el cuidado espiritual, y diáconos que sirven con fidelidad.",
                "Ordenanzas: el bautismo como testimonio público de unión con Cristo y la Cena del Señor como memorial y comunión del nuevo pacto."
            ),
            bibleRefs = listOf("Mateo 16:18", "Mateo 28:19", "Hechos 2:42", "1 Corintios 11:23", "Efesios 4:11", "1 Timoteo 3:1"),
            keywords = listOf("iglesia", "bautismo", "cena del señor", "ordenanzas", "liderazgo", "misión", "pacto")
        ),
        TheologyDivision(
            id = "angelologia",
            number = 9,
            title = "Angelología",
            subtitle = "Seres espirituales",
            summary = "Explora lo que la Biblia revela sobre los seres espirituales creados por Dios: los ángeles santos al servicio del Reino y la realidad de los ángeles caídos derrotados por Cristo.",
            keyPoints = listOf(
                "Ángeles fieles y su ministerio: espíritus ministradores enviados para adorar a Dios, entregar mensajes y servir a los herederos de salvación.",
                "Ángeles caídos y Satanás: seres espirituales que se rebelaron contra Dios, promueven el engaño y se oponen a la obra del Evangelio.",
                "Victoria de Cristo: en la cruz y resurrección, Jesús despojó a los principados y potestades; su derrota definitiva es segura."
            ),
            bibleRefs = listOf("Salmos 103:20", "Isaías 6:2", "Colosenses 2:15", "Hebreos 1:14", "Efesios 6:12", "Apocalipsis 12:9"),
            keywords = listOf("ángeles", "satanás", "demonios", "guerra espiritual", "victoria", "querubines")
        ),
        TheologyDivision(
            id = "escatologia",
            number = 10,
            title = "Escatología",
            subtitle = "Últimas cosas",
            summary = "Enfoca la esperanza cristiana en el retorno visible de Cristo, la resurrección, el juicio justo y la renovación eterna de toda la creación.",
            keyPoints = listOf(
                "Muerte y estado intermedio: al morir, el creyente parte para estar consciente con Cristo mientras aguarda la resurrección.",
                "Segunda venida de Cristo: retorno personal, visible y glorioso del Señor para consumar su Reino.",
                "Resurrección, juicio final y nueva creación: los muertos resucitarán, Dios juzgará con justicia y establecerá cielos nuevos y tierra nueva.",
                "Posturas históricas cristianas: los creyentes coinciden en el regreso literal de Cristo, manteniendo distintas interpretaciones respetuosas sobre el milenio (amilenialismo, premilenialismo y postmilenialismo) y la tribulación."
            ),
            bibleRefs = listOf("Juan 14:3", "1 Tesalonicenses 4:16", "2 Corintios 5:8", "1 Corintios 15:51", "Apocalipsis 20:4", "Apocalipsis 21:1"),
            keywords = listOf("segunda venida", "resurrección", "juicio final", "nueva creación", "milenio", "estado intermedio", "esperanza")
        )
    )

    private val indexedDivisions: List<Pair<TheologyDivision, String>> by lazy {
        divisions.map { d ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(d.title).append(' ')
                    append(d.subtitle).append(' ')
                    append(d.summary).append(' ')
                    d.keyPoints.forEach { append(it).append(' ') }
                    d.bibleRefs.forEach { append(it).append(' ') }
                    d.keywords.forEach { append(it).append(' ') }
                }
            )
            d to blob
        }
    }

    fun filter(query: String, selectedDivisionId: String?): List<TheologyDivision> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        if (normQuery.isEmpty() && selectedDivisionId == null) return divisions
        if (normQuery.isEmpty()) return divisions.filter { it.id == selectedDivisionId }

        return indexedDivisions.mapNotNull { (d, blob) ->
            val matchesDivision = selectedDivisionId == null || d.id == selectedDivisionId
            if (matchesDivision && blob.contains(normQuery)) d else null
        }
    }
}
