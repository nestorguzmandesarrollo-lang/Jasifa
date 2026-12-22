package com.example.data

data class HermeneuticsSection(
    val id: String,
    val number: Int,
    val title: String,
    val shortChipLabel: String,
    val subtitle: String,
    val summary: String,
    val keyPoints: List<String>,
    val bibleRefs: List<String>,
    val keywords: List<String> = emptyList()
)

object HermeneuticsCatalog {

    val sections: List<HermeneuticsSection> = listOf(
        HermeneuticsSection(
            id = "principios_fundamentales",
            number = 1,
            title = "Principios Fundamentales",
            shortChipLabel = "Principios",
            subtitle = "Método gramático-histórico",
            summary = "Interpreta cada pasaje buscando el sentido original que el autor comunicó bajo la guía del Espíritu Santo, respetando la gramática, el contexto y la situación histórica antes de aplicarlo hoy.",
            keyPoints = listOf(
                "Sentido literal o normal: entender palabras y oraciones según el uso natural del idioma, reconociendo poesía y metáforas donde el texto las emplea sin forzar sentidos ocultos.",
                "Prioridad del contexto: leer cada versículo dentro de su párrafo, el párrafo en su capítulo y el capítulo dentro del argumento del libro completo.",
                "Trasfondo histórico y cultural: identificar quién escribió, a quiénes, en qué época, geografía y circunstancias vivía la audiencia original.",
                "Análisis gramatical y léxico: observar tiempos verbales, conectores lógicos y matices originales de las palabras (apoyándote en el módulo Strong).",
                "Analogía de la Escritura: la Escritura interpreta a la Escritura; ningún pasaje breve o difícil debe contradecir la enseñanza clara y unificada de toda la Biblia."
            ),
            bibleRefs = listOf("Nehemías 8:8", "Lucas 24:27", "Hechos 17:11", "2 Timoteo 2:15", "2 Pedro 1:20"),
            keywords = listOf(
                "gramatico-historico", "contexto", "literal", "gramatica", "lexico",
                "trasfondo", "analogia", "explicar", "hermeneuo", "strong"
            )
        ),
        HermeneuticsSection(
            id = "estudio_inductivo",
            number = 2,
            title = "Los 3 Pasos del Estudio Inductivo",
            shortChipLabel = "Estudio Inductivo",
            subtitle = "Observación, Interpretación y Aplicación",
            summary = "Un método práctico y ordenado para acercarse directamente al texto bíblico sin saltarse el significado original antes de llevarlo a la vida diaria.",
            keyPoints = listOf(
                "1) Observación (¿qué dice el texto?): examina quién habla y a quién, qué ocurre, cuándo y dónde, palabras repetidas, contrastes y conectores («por tanto», «pero», «porque», «para que»).",
                "2) Interpretación (¿qué significó para la audiencia original?): reconstruye el puente histórico, literario y teológico para responder por qué el autor lo escribió así.",
                "3) Aplicación (¿qué principio atemporal enseña hoy?): extrae la verdad permanente del texto y llévala con fidelidad a tu mente, corazón, obediencia e iglesia sin forzar el pasaje."
            ),
            bibleRefs = listOf("Esdras 7:10", "Nehemías 8:8", "Salmos 119:18", "2 Timoteo 3:16", "Santiago 1:22"),
            keywords = listOf(
                "observacion", "interpretacion", "aplicacion", "inductivo",
                "conectores", "audiencia original", "principio atemporal"
            )
        ),
        HermeneuticsSection(
            id = "generos_literarios",
            number = 3,
            title = "Géneros Literarios Bíblicos",
            shortChipLabel = "Géneros",
            subtitle = "Cómo leer cada tipo de texto",
            summary = "Dios reveló su Palabra a través de diversos géneros literarios; reconocer la forma en que está escrito un libro evita malentendidos y preserva su intención.",
            keyPoints = listOf(
                "Narrativa histórica: relata hechos reales de la historia de redención; enseña principios teológicos, pero no toda conducta narrada de un personaje es aprobada como ejemplo.",
                "Ley y Pacto: distingue los mandamientos morales permanentes del carácter de Dios de las ordenanzas civiles y ceremoniales de Israel cumplidas en Cristo.",
                "Poesía y Salmos: expresa verdad en imágenes y paralelismo hebreo —sinónimo (repite la idea), antitético (contrasta opuestos) y sintético (desarrolla el pensamiento)—.",
                "Literatura sapiencial: libros como Proverbios ofrecen principios generales de sabiduría en el temor de Dios, no promesas automáticas sin excepción.",
                "Profecía y Apocalíptica: proclama el llamado de Dios al arrepentimiento en su época junto con promesas futuras; la apocalíptica usa símbolos vívidos sobre el triunfo final de Dios.",
                "Evangelios y Parábolas: testimonian la obra de Jesús; cada parábola destaca normalmente un punto central principal del Reino sin alegorizar cada detalle menor.",
                "Epístolas: cartas doctrinales y pastorales con un argumento lógico continuo; conviene leerlas completas de principio a fin siguiendo sus conectores."
            ),
            bibleRefs = listOf("Lucas 24:27", "Salmos 1:1", "Proverbios 22:6", "Mateo 13:3", "Romanos 12:1", "Apocalipsis 1:1"),
            keywords = listOf(
                "narrativa", "ley", "pacto", "poesia", "salmos", "paralelismo",
                "sapiencial", "proverbios", "profecia", "apocaliptica",
                "evangelios", "parabola", "epistolas"
            )
        ),
        HermeneuticsSection(
            id = "figuras_lenguaje",
            number = 4,
            title = "Figuras de Lenguaje Frecuentes",
            shortChipLabel = "Figuras",
            subtitle = "Recursos literarios con ejemplos",
            summary = "El lenguaje bíblico utiliza expresiones figuradas para comunicar verdades espirituales con fuerza y claridad; entender la figura revela el sentido literal intentado por el autor.",
            keyPoints = listOf(
                "Símil: comparación explícita con «como» o «semejante a» (ej. Salmos 1:3 — «Será como árbol plantado junto a corrientes de aguas»).",
                "Metáfora: identificación directa implícita sin usar «como» para resaltar una cualidad real (ej. Juan 10:9 — «Yo soy la puerta»).",
                "Hipérbole: exageración intencional y evidente para enfatizar una verdad seria (ej. Mateo 5:29 — «si tu ojo derecho te es ocasión de caer, sácalo»).",
                "Personificación: atribución de acciones o emociones humanas a la creación o conceptos (ej. Isaías 55:12 — «los montes… levantarán canción» y los árboles «darán palmadas»).",
                "Antropomorfismo: descripción de Dios con rasgos o miembros humanos para hacerlo comprensible (ej. Éxodo 15:6 — «Tu diestra, oh Jehová, ha sido magnificada en poder»).",
                "Metonimia: sustitución de un término por otro estrechamente asociado (ej. Lucas 16:29 — «A Moisés y a los profetas tienen», por sus escritos).",
                "Ironía: afirmación que dice lo opuesto o exagera con agudeza para exponer un error (ej. 1 Reyes 18:27 — Elías ironizando sobre Baal en el Carmelo)."
            ),
            bibleRefs = listOf("Salmos 1:3", "Juan 10:9", "Mateo 5:29", "Isaías 55:12", "Éxodo 15:6", "Lucas 16:29", "1 Reyes 18:27"),
            keywords = listOf(
                "simil", "metafora", "hiperbole", "personificacion",
                "antropomorfismo", "metonimia", "ironia", "figura"
            )
        ),
        HermeneuticsSection(
            id = "errores_comunes",
            number = 5,
            title = "Errores Comunes que Conviene Evitar",
            shortChipLabel = "Errores",
            subtitle = "Cuidado frente a malas lecturas",
            summary = "Reconocer las fallas más frecuentes protege el estudio bíblico personal y la enseñanza comunitaria contra conclusiones forzadas o ajenas al texto.",
            keyPoints = listOf(
                "Versículos aislados fuera de contexto: usar frases sueltas como lemas desconectados de lo que dicen los versículos anteriores y posteriores.",
                "Eiségesis en lugar de exégesis: imponer ideas, deseos o prejuicios propios al texto (eiségesis) en vez de extraer fielmente lo que el texto comunica (exégesis).",
                "Alegorización arbitraria: inventar significados secretos detrás de detalles históricos, números o colores cuando el pasaje comunica un relato claro.",
                "Confundir lo descriptivo con lo normativo: convertir cualquier hecho histórico relatado en la Biblia en una regla obligatoria para todo creyente hoy."
            ),
            bibleRefs = listOf("2 Timoteo 2:15", "2 Pedro 3:16", "Hechos 17:11", "Filipenses 4:13", "1 Corintios 4:6"),
            keywords = listOf(
                "eisegesis", "exegesis", "alegorizacion", "alegoria",
                "fuera de contexto", "descriptivo", "normativo", "errores"
            )
        )
    )

    private val indexedSections: List<Pair<HermeneuticsSection, String>> by lazy {
        sections.map { section ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(section.title).append(' ')
                    append(section.subtitle).append(' ')
                    append(section.summary).append(' ')
                    section.keyPoints.forEach { append(it).append(' ') }
                    section.bibleRefs.forEach { append(it).append(' ') }
                    section.keywords.forEach { append(it).append(' ') }
                }
            )
            section to blob
        }
    }

    fun filter(query: String, selectedSectionId: String?): List<HermeneuticsSection> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        if (normQuery.isEmpty() && selectedSectionId == null) return sections
        if (normQuery.isEmpty()) return sections.filter { it.id == selectedSectionId }

        return indexedSections.mapNotNull { (section, blob) ->
            val matchesSection = selectedSectionId == null || section.id == selectedSectionId
            if (matchesSection && blob.contains(normQuery)) section else null
        }
    }
}
