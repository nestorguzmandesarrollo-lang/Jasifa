package com.example.data

import java.util.concurrent.ConcurrentHashMap

enum class CrossReferenceCategory(val label: String) {
    REFERENCIAS_CRUZADAS("Referencias cruzadas"),
    ARMONIA_EVANGELIOS("Armonía de Evangelios"),
    AT_EN_EL_NT("AT en el NT"),
    REYES_Y_CRONICAS("Reyes y Crónicas")
}

data class CrossReferenceHarmonyEntry(
    val id: String,
    val title: String,
    val theme: String,
    val category: CrossReferenceCategory,
    val explanation: String,
    val baseRef: String,
    val parallelRefs: List<String>,
    val keywords: List<String> = emptyList()
) {
    val allRefs: List<String>
        get() = listOf(baseRef) + parallelRefs.filterNot { it.equals(baseRef, ignoreCase = true) }
}

object CrossReferencesCatalog {

    val defaultEntries: List<CrossReferenceHarmonyEntry> = listOf(
        // --- REFERENCIAS CRUZADAS ---
        CrossReferenceHarmonyEntry(
            id = "palabra_viva_espada",
            title = "Palabra viva y espada de dos filos",
            theme = "Poder penetrante de la Escritura",
            category = CrossReferenceCategory.REFERENCIAS_CRUZADAS,
            explanation = "La Palabra de Dios es comparada con una espada cortante y viva que discierne el corazón humano, derrota al enemigo y ejecuta la voluntad divina desde la boca del Señor.",
            baseRef = "Hebreos 4:12",
            parallelRefs = listOf("Efesios 6:17", "Isaías 49:2", "Apocalipsis 1:16"),
            keywords = listOf("espada", "dos filos", "palabra de dios", "corazon", "espiritu")
        ),
        CrossReferenceHarmonyEntry(
            id = "creacion_luz_palabra",
            title = "Creación y luz por la Palabra",
            theme = "El Verbo creador e iluminador",
            category = CrossReferenceCategory.REFERENCIAS_CRUZADAS,
            explanation = "Así como Dios habló en el principio creando el universo y haciendo resplandecer la luz en las tinieblas, el Verbo eterno da vida e ilumina los corazones en el Evangelio.",
            baseRef = "Génesis 1:1-3",
            parallelRefs = listOf("Juan 1:1-5", "Salmos 33:6", "2 Corintios 4:6"),
            keywords = listOf("creacion", "luz", "verbo", "principio", "tinieblas")
        ),
        CrossReferenceHarmonyEntry(
            id = "pastor_cuidado_dios",
            title = "Pastor y cuidado de Dios",
            theme = "El Buen Pastor guía a su rebaño",
            category = CrossReferenceCategory.REFERENCIAS_CRUZADAS,
            explanation = "El pastoreo tierno del Señor anunciado en el Salmo 23 y prometido por Ezequiel sobre Israel se cumple plenamente en Jesús, el Buen Pastor que da su vida por las ovejas.",
            baseRef = "Salmos 23:1-6",
            parallelRefs = listOf("Ezequiel 34:11-16", "Juan 10:11-16"),
            keywords = listOf("pastor", "ovejas", "cuidado", "rebano", "consolacion")
        ),
        CrossReferenceHarmonyEntry(
            id = "fe_y_justicia",
            title = "Fe y justicia",
            theme = "El justo vivirá por la fe",
            category = CrossReferenceCategory.REFERENCIAS_CRUZADAS,
            explanation = "Desde la fe confiada de Abraham y la promesa a Habacuc hasta las epístolas a Romanos, Gálatas y Hebreos, la Escritura enseña unánimemente que la justicia delante de Dios se recibe por la fe.",
            baseRef = "Génesis 15:6",
            parallelRefs = listOf("Habacuc 2:4", "Romanos 1:17", "Gálatas 3:6", "Hebreos 11:1"),
            keywords = listOf("fe", "justicia", "abraham", "justificacion", "creer")
        ),
        CrossReferenceHarmonyEntry(
            id = "amor_projimo_cumplimiento_ley",
            title = "Amor al prójimo y cumplimiento de la Ley",
            theme = "El mandamiento real del pacto",
            category = CrossReferenceCategory.REFERENCIAS_CRUZADAS,
            explanation = "El llamado de Levítico a amar al prójimo es elevado por Jesús como el segundo gran mandamiento y explicado por Pablo como la suma práctica de la ley moral bajo el Espíritu.",
            baseRef = "Levítico 19:18",
            parallelRefs = listOf("Mateo 22:37-40", "Romanos 13:8-10", "Gálatas 5:14"),
            keywords = listOf("amor", "projimo", "ley", "mandamiento")
        ),

        // --- ARMONÍA DE EVANGELIOS ---
        CrossReferenceHarmonyEntry(
            id = "bautismo_de_jesus",
            title = "Bautismo de Jesús",
            theme = "Revelación trinitaria en el Jordán",
            category = CrossReferenceCategory.ARMONIA_EVANGELIOS,
            explanation = "Los cuatro evangelios armonizan el testimonio de Juan el Bautista en el Jordán, el descenso del Espíritu Santo como paloma y la voz del Padre confirmando al Hijo amado.",
            baseRef = "Mateo 3:13-17",
            parallelRefs = listOf("Marcos 1:9-11", "Lucas 3:21-22", "Juan 1:29-34"),
            keywords = listOf("bautismo", "jordan", "juan el bautista", "paloma", "trinidad")
        ),
        CrossReferenceHarmonyEntry(
            id = "sermon_del_monte_llanura",
            title = "Sermón del Monte y bienaventuranzas",
            theme = "Ética del Reino de Dios",
            category = CrossReferenceCategory.ARMONIA_EVANGELIOS,
            explanation = "Mateo recoge el Sermón del Monte completo y Lucas presenta la enseñanza paralela en un lugar llano sobre las bienaventuranzas, el amor a los enemigos y la casa sobre la roca.",
            baseRef = "Mateo 5:1-12",
            parallelRefs = listOf("Lucas 6:20-26", "Mateo 7:24-27", "Lucas 6:47-49"),
            keywords = listOf("sermon", "monte", "bienaventuranzas", "roca", "reino")
        ),
        CrossReferenceHarmonyEntry(
            id = "alimentacion_cinco_mil",
            title = "Alimentación de los cinco mil",
            theme = "Multiplicación de panes y peces",
            category = CrossReferenceCategory.ARMONIA_EVANGELIOS,
            explanation = "Único milagro público de Jesús antes de la pasión registrado por los cuatro evangelistas, señalando su compasión pastoral y revelándolo como el verdadero Pan de vida.",
            baseRef = "Mateo 14:13-21",
            parallelRefs = listOf("Marcos 6:30-44", "Lucas 9:10-17", "Juan 6:1-14"),
            keywords = listOf("multiplicacion", "panes", "peces", "cinco mil", "milagro", "pan de vida")
        ),
        CrossReferenceHarmonyEntry(
            id = "transfiguracion_jesus",
            title = "Transfiguración",
            theme = "Gloria del Hijo junto a Moisés y Elías",
            category = CrossReferenceCategory.ARMONIA_EVANGELIOS,
            explanation = "Los tres evangelios sinópticos narran cómo Jesús manifestó su gloria celestial ante Pedro, Jacobo y Juan, confirmando el cumplimiento de la Ley y los Profetas antes de su partida en Jerusalén.",
            baseRef = "Mateo 17:1-8",
            parallelRefs = listOf("Marcos 9:2-8", "Lucas 9:28-36"),
            keywords = listOf("transfiguracion", "moises", "elias", "gloria", "sinopticos")
        ),
        CrossReferenceHarmonyEntry(
            id = "entrada_triunfal",
            title = "Entrada triunfal",
            theme = "El Rey humilde entra a Jerusalén",
            category = CrossReferenceCategory.ARMONIA_EVANGELIOS,
            explanation = "En los cuatro evangelios Jesús entra montado en un pollino cumpliendo Zacarías 9:9 entre clamores de «Hosanna», mientras la multitud lo aclama como el Rey que viene en el nombre del Señor.",
            baseRef = "Mateo 21:1-11",
            parallelRefs = listOf("Marcos 11:1-11", "Lucas 19:28-40", "Juan 12:12-19"),
            keywords = listOf("entrada triunfal", "jerusalen", "hosanna", "pollino", "rey")
        ),
        CrossReferenceHarmonyEntry(
            id = "institucion_de_la_cena",
            title = "Institución de la Cena",
            theme = "El Nuevo Pacto en su sangre",
            category = CrossReferenceCategory.ARMONIA_EVANGELIOS,
            explanation = "Durante la última Pascua, Mateo, Marcos, Lucas y el apóstol Pablo coinciden en las palabras de Jesús sobre el pan y la copa como memorial de su cuerpo entregado y su sangre del Nuevo Pacto.",
            baseRef = "Mateo 26:26-29",
            parallelRefs = listOf("Marcos 14:22-25", "Lucas 22:14-20", "1 Corintios 11:23-26"),
            keywords = listOf("cena", "pascua", "pan", "copa", "nuevo pacto", "memorial")
        ),

        // --- AT EN EL NT ---
        CrossReferenceHarmonyEntry(
            id = "mesias_sacerdote_melquisedec",
            title = "Mesías sacerdote según Melquisedec",
            theme = "Sacerdocio eterno citado del Salmo 110",
            category = CrossReferenceCategory.AT_EN_EL_NT,
            explanation = "La carta a los Hebreos cita literalmente el juramento profético del Salmo 110:4 para demostrar que el sacerdocio real de Cristo no depende de la tribu de Leví sino que permanece para siempre.",
            baseRef = "Salmos 110:4",
            parallelRefs = listOf("Hebreos 5:6", "Hebreos 7:17"),
            keywords = listOf("melquisedec", "salmos 110", "sacerdote", "juramento", "hebreos")
        ),
        CrossReferenceHarmonyEntry(
            id = "nuevo_pacto_corazon",
            title = "Nuevo pacto en el corazón",
            theme = "Promesa de Jeremías cumplida en Cristo",
            category = CrossReferenceCategory.AT_EN_EL_NT,
            explanation = "El autor de Hebreos reproduce extensamente la promesa de Jeremías 31 sobre una ley escrita en la mente y el corazón y el perdón definitivo de pecados, cumplida por la ofrenda única de Jesús.",
            baseRef = "Jeremías 31:31-34",
            parallelRefs = listOf("Hebreos 8:8-12", "Hebreos 10:16-17"),
            keywords = listOf("nuevo pacto", "corazon", "jeremias", "perdon", "ley")
        ),
        CrossReferenceHarmonyEntry(
            id = "siervo_sufriente",
            title = "Siervo sufriente",
            theme = "Cargó nuestras dolencias y pecados",
            category = CrossReferenceCategory.AT_EN_EL_NT,
            explanation = "Tanto Mateo en el ministerio de sanidad de Jesús como Pedro al contemplar la cruz aplican directamente Isaías 53 al Mesías que cargó nuestras enfermedades y pecados en el madero.",
            baseRef = "Isaías 53:4-6",
            parallelRefs = listOf("Mateo 8:17", "1 Pedro 2:24"),
            keywords = listOf("siervo sufriente", "isaias 53", "cruz", "heridas", "expiacion")
        ),
        CrossReferenceHarmonyEntry(
            id = "piedra_angular_rechazada",
            title = "Piedra angular rechazada",
            theme = "El fundamento escogido por Dios",
            category = CrossReferenceCategory.AT_EN_EL_NT,
            explanation = "Jesús, Pedro ante el Sanedrín y la primera epístola de Pedro citan el Salmo 118:22 para mostrar que el Mesías rechazado por los edificadores se convirtió en la piedra principal del templo espiritual.",
            baseRef = "Salmos 118:22",
            parallelRefs = listOf("Mateo 21:42", "Hechos 4:11", "1 Pedro 2:7"),
            keywords = listOf("piedra angular", "cabeza del angulo", "rechazada", "salmos 118")
        ),
        CrossReferenceHarmonyEntry(
            id = "derramamiento_espiritu_joel",
            title = "Derramamiento del Espíritu en Pentecostés",
            theme = "Promesa de Joel citada en Hechos 2",
            category = CrossReferenceCategory.AT_EN_EL_NT,
            explanation = "En el día de Pentecostés, Pedro interpreta la venida del Espíritu Santo citando la profecía de Joel 2 y reafirmando que todo el que invoque el nombre del Señor será salvo.",
            baseRef = "Joel 2:28-32",
            parallelRefs = listOf("Hechos 2:16-21", "Romanos 10:13"),
            keywords = listOf("pentecostes", "espiritu santo", "joel", "invocar", "salvacion")
        ),

        // --- REYES Y CRÓNICAS ---
        CrossReferenceHarmonyEntry(
            id = "traslado_arca_jerusalen",
            title = "Traslado del arca a Jerusalén",
            theme = "Armonía entre 2 Samuel y 1 Crónicas",
            category = CrossReferenceCategory.REYES_Y_CRONICAS,
            explanation = "2 Samuel 6 relata la historia principal del traslado del arca por David, mientras 1 Crónicas 13 y 15 amplían la consulta a los sacerdotes, la santificación de los levitas y la liturgia musical.",
            baseRef = "2 Samuel 6:1-19",
            parallelRefs = listOf("1 Crónicas 13:1-14", "1 Crónicas 15:1-29"),
            keywords = listOf("arca", "jerusalen", "david", "levitas", "cronicas", "samuel")
        ),
        CrossReferenceHarmonyEntry(
            id = "pacto_davidico",
            title = "Pacto davídico",
            theme = "Promesa de un reino y casa eternos",
            category = CrossReferenceCategory.REYES_Y_CRONICAS,
            explanation = "El oráculo de Natán a David registrado en 2 Samuel 7 y 1 Crónicas 17 es cantado en el Salmo 89 como fundamento del pacto real que culmina en el trono eterno de Cristo.",
            baseRef = "2 Samuel 7:8-16",
            parallelRefs = listOf("1 Crónicas 17:7-14", "Salmos 89:3-4"),
            keywords = listOf("pacto", "davidico", "trono", "natan", "reyes", "cronicas")
        ),
        CrossReferenceHarmonyEntry(
            id = "dedicacion_templo_salomon",
            title = "Dedicación del templo de Salomón",
            theme = "La gloria de YHWH llena el templo",
            category = CrossReferenceCategory.REYES_Y_CRONICAS,
            explanation = "1 Reyes 8 conserva el discurso y la oración de dedicación de Salomón, en paralelo estrecho con 2 Crónicas 5 al 7, donde se añade el fuego descendido del cielo y el llamado a humillarse y orar.",
            baseRef = "1 Reyes 8:1-66",
            parallelRefs = listOf("2 Crónicas 5:2-7:10"),
            keywords = listOf("templo", "salomon", "dedicacion", "gloria", "oracion")
        ),
        CrossReferenceHarmonyEntry(
            id = "oracion_reforma_ezequias",
            title = "Oración y reforma de Ezequías",
            theme = "Liberación ante Asiria en Reyes, Crónicas e Isaías",
            category = CrossReferenceCategory.REYES_Y_CRONICAS,
            explanation = "2 Reyes 18–19 e Isaías 36–37 narran la invasión de Senaquerib y la liberación milagrosa tras la oración de Ezequías; 2 Crónicas 29–32 complementa con su profunda reforma espiritual y Pascua.",
            baseRef = "2 Reyes 18:1-19:37",
            parallelRefs = listOf("2 Crónicas 29:1-32:23", "Isaías 36-37"),
            keywords = listOf("ezequias", "reforma", "oracion", "asiria", "senaquerib")
        )
    )

    private val indexedBlobCache = ConcurrentHashMap<String, String>()

    private fun blobFor(entry: CrossReferenceHarmonyEntry): String {
        return indexedBlobCache.getOrPut(entry.id) {
            SearchTextUtils.normalizeForSearch(
                buildString {
                    append(entry.title).append(' ')
                    append(entry.theme).append(' ')
                    append(entry.explanation).append(' ')
                    append(entry.baseRef).append(' ')
                    entry.parallelRefs.forEach { append(it).append(' ') }
                    entry.keywords.forEach { append(it).append(' ') }
                }
            )
        }
    }

    fun normalizeForSearch(input: String): String = SearchTextUtils.normalizeForSearch(input)

    fun filter(
        entries: List<CrossReferenceHarmonyEntry>,
        query: String,
        selectedCategory: CrossReferenceCategory?
    ): List<CrossReferenceHarmonyEntry> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        if (normQuery.isEmpty() && selectedCategory == null) return entries
        if (normQuery.isEmpty()) return entries.filter { it.category == selectedCategory }

        return entries.filter { entry ->
            val matchesCategory = selectedCategory == null || entry.category == selectedCategory
            matchesCategory && blobFor(entry).contains(normQuery)
        }
    }
}
