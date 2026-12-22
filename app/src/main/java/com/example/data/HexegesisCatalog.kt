package com.example.data

data class HexegesisStep(
    val id: String,
    val number: Int,
    val title: String,
    val shortChipLabel: String,
    val subtitle: String,
    val summary: String,
    val keyPoints: List<String>,
    val bibleRefs: List<String>,
    val strongLinkCode: String? = null,
    val strongLinkLabel: String? = null,
    val keywords: List<String> = emptyList()
)

object HexegesisCatalog {

    val steps: List<HexegesisStep> = listOf(
        HexegesisStep(
            id = "delimitacion",
            number = 1,
            title = "Delimitación del pasaje (perícopa)",
            shortChipLabel = "Delimitación",
            subtitle = "Fijar los límites de la unidad de pensamiento",
            summary = "Antes de analizar palabras aisladas, identifica dónde comienza y dónde termina la unidad completa de pensamiento para leer el pasaje dentro de sus fronteras naturales.",
            keyPoints = listOf(
                "Observa cambios de tema, escena, tiempo, lugar o interlocutores para no cortar un argumento a la mitad.",
                "Lee los versículos anteriores y posteriores hasta comprobar dónde inicia y concluye la idea principal.",
                "Compara varias traducciones bíblicas (RVR1960, NVI, LBLA) para notar divisiones de párrafo y matices de vocabulario."
            ),
            bibleRefs = listOf("Lucas 24:27", "Nehemías 8:8", "Hebreos 4:12"),
            keywords = listOf("pericopa", "delimitacion", "traducciones", "unidad de pensamiento", "contexto")
        ),
        HexegesisStep(
            id = "critica_textual",
            number = 2,
            title = "Crítica textual básica",
            shortChipLabel = "Crítica textual",
            subtitle = "Revisar variantes en manuscritos antiguos",
            summary = "Examina con sobriedad si los manuscritos antiguos presentan alguna variante relevante indicada al pie de página y comprende cómo se evalúa su testimonio.",
            keyPoints = listOf(
                "Presta atención cuando una traducción seria incluye notas al pie sobre manuscritos hebreos o griegos antiguos.",
                "Distingue entre variantes menores (ortografía u orden de palabras) y variantes que alteran el sentido de una cláusula.",
                "Valora la coincidencia de los testimonios más antiguos y diversos, confirmando la fidelidad esencial del texto bíblico."
            ),
            bibleRefs = listOf("Isaías 40:8", "Mateo 24:35", "2 Pedro 1:21"),
            keywords = listOf("critica textual", "manuscritos", "variantes", "pie de pagina", "copias")
        ),
        HexegesisStep(
            id = "analisis_lexico",
            number = 3,
            title = "Análisis léxico y semántico",
            shortChipLabel = "Léxico",
            subtitle = "Vocabulario hebreo y griego en su uso real",
            summary = "Estudia los términos clave del texto original examinando su rango de significado en el mismo autor, libro y contexto inmediato, apoyándote en el léxico Strong.",
            keyPoints = listOf(
                "Consulta la palabra original (hebrea o griega) para descubrir matices que una sola traducción al español no siempre abarca.",
                "Observa cómo utiliza el mismo término ese autor en el propio libro y en pasajes paralelos del Testamento.",
                "Evita la falacia etimológica: determina el sentido por el uso real en la oración, no forzando raíces aisladas."
            ),
            bibleRefs = listOf("Hebreos 4:12", "Juan 1:1", "2 Timoteo 2:15"),
            strongLinkCode = "G3056",
            strongLinkLabel = "Consultar palabras en Strong",
            keywords = listOf("lexico", "semantico", "palabras clave", "hebreo", "griego", "strong", "etimologia")
        ),
        HexegesisStep(
            id = "analisis_gramatical",
            number = 4,
            title = "Análisis gramatical y sintáctico",
            shortChipLabel = "Sintaxis",
            subtitle = "Verbos, cláusulas y conectores lógicos",
            summary = "Desarma la arquitectura de cada oración identificando verbos principales, sujeto, subordinaciones y conectores para seguir con precisión el pensamiento del autor.",
            keyPoints = listOf(
                "Identifica los verbos principales y observa su tiempo, voz y modo (indica acción pasada, continua, imperativo o promesa).",
                "Distingue al sujeto y el objeto de la acción junto con las cláusulas subordinadas que explican o califican la idea central.",
                "Marca conectores lógicos («porque», «por tanto», «para que», «pero», «aunque») que revelan causa, propósito, contraste y conclusión."
            ),
            bibleRefs = listOf("Romanos 12:1", "Efesios 2:8", "Filipenses 2:5"),
            keywords = listOf("gramatica", "sintaxis", "verbos", "conectores", "clausulas", "sujeto", "porque", "por tanto")
        ),
        HexegesisStep(
            id = "estructura_contexto",
            number = 5,
            title = "Estructura literaria y contexto",
            shortChipLabel = "Estructura",
            subtitle = "Flujo del argumento y recursos del texto",
            summary = "Rastrea cómo avanza el mensaje desde el párrafo inmediato hasta el capítulo y el libro completo, notando patrones literarios empleados por el autor.",
            keyPoints = listOf(
                "Sigue el hilo argumental paso a paso para comprobar qué función cumple este pasaje dentro del capítulo y del libro entero.",
                "Detecta recursos literarios como repeticiones estratégicas, inclusiones, paralelismos, preguntas retóricas o estructuras en quiasmo.",
                "Contrasta tus hallazgos con pasajes claros del resto de la Escritura para preservar la coherencia bíblica."
            ),
            bibleRefs = listOf("Hechos 17:11", "Salmos 19:1", "Hebreos 4:14"),
            keywords = listOf("estructura", "contexto", "quiasmo", "repeticiones", "argumento", "parrafo", "libro")
        ),
        HexegesisStep(
            id = "trasfondo_historico",
            number = 6,
            title = "Trasfondo histórico y cultural",
            shortChipLabel = "Trasfondo",
            subtitle = "Autor, destinatarios, época y costumbres",
            summary = "Sitúa el pasaje en su mundo real original para comprender qué escucharon y entendieron los primeros receptores antes de cruzar el puente hacia nuestros días.",
            keyPoints = listOf(
                "Ubica quién escribió, a quiénes iba dirigido, la fecha aproximada y la situación pastoral, política o espiritual del momento.",
                "Investiga referencias a geografía, rutas, economía, oficios, leyes o costumbres cotidianas mencionadas en el texto.",
                "Lee poniéndote en el lugar del oyente original para evitar imponer nociones modernas ajenas al mundo bíblico."
            ),
            bibleRefs = listOf("Esdras 7:10", "Hechos 17:11", "Apocalipsis 2:1"),
            keywords = listOf("trasfondo", "historico", "cultural", "geografia", "costumbres", "autor", "destinatarios")
        ),
        HexegesisStep(
            id = "sintesis_aplicacion",
            number = 7,
            title = "Síntesis teológica y aplicación fiel",
            shortChipLabel = "Síntesis",
            subtitle = "Idea central exegética y obediencia actual",
            summary = "Corona la exégesis resumiendo en una oración precisa la enseñanza del autor original y derivando aplicaciones fieles arraigadas en el texto.",
            keyPoints = listOf(
                "Redacta en una sola oración clara cuál es la idea central que el autor comunicó a sus primeros lectores.",
                "Identifica el principio teológico permanente que une aquel contexto histórico con la revelación en Cristo.",
                "Aplica ese principio con fidelidad a la fe, el carácter y la práctica diaria sin forzar ni contradecir el sentido original."
            ),
            bibleRefs = listOf("Esdras 7:10", "2 Timoteo 2:15", "2 Timoteo 3:16", "Santiago 1:22"),
            keywords = listOf("sintesis", "teologica", "aplicacion", "idea central", "exegesis", "eisegesis")
        )
    )

    private val indexedSteps: List<Pair<HexegesisStep, String>> by lazy {
        steps.map { step ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(step.title).append(' ')
                    append(step.subtitle).append(' ')
                    append(step.summary).append(' ')
                    step.keyPoints.forEach { append(it).append(' ') }
                    step.bibleRefs.forEach { append(it).append(' ') }
                    step.keywords.forEach { append(it).append(' ') }
                }
            )
            step to blob
        }
    }

    fun filter(query: String, selectedStepId: String?): List<HexegesisStep> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        if (normQuery.isEmpty() && selectedStepId == null) return steps
        if (normQuery.isEmpty()) return steps.filter { it.id == selectedStepId }

        return indexedSteps.mapNotNull { (step, blob) ->
            val matchesStep = selectedStepId == null || step.id == selectedStepId
            if (matchesStep && blob.contains(normQuery)) step else null
        }
    }
}
