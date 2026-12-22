package com.example.data

enum class TypologyCategory(val label: String) {
    PERSONAS("Personas"),
    EVENTOS("Eventos"),
    OBJETOS_Y_LUGARES("Objetos y lugares"),
    FIESTAS_Y_SACRIFICIOS("Fiestas y sacrificios"),
    INSTITUCIONES("Instituciones")
}

enum class TypologyBasisKind(val label: String) {
    EXPLICIT_TYPOLOGY("Tipología explícita"),
    THEMATIC_PARALLEL("Paralelo temático")
}

data class BibleTypologyEntry(
    val id: String,
    val category: TypologyCategory,
    val title: String,
    val typeTitle: String,
    val typeDescription: String,
    val typeRefs: List<String>,
    val antitypeTitle: String,
    val antitypeDescription: String,
    val antitypeRefs: List<String>,
    val basisKind: TypologyBasisKind,
    val basisExplanation: String,
    val strongCodes: List<String> = emptyList()
) {
    val allRefs: List<String>
        get() = (typeRefs + antitypeRefs).distinct()
}

object BibleTypologyCatalog {

    val entries: List<BibleTypologyEntry> = listOf(
        BibleTypologyEntry(
            id = "adan_cristo",
            category = TypologyCategory.PERSONAS,
            title = "Adán / Cristo",
            typeTitle = "El primer Adán, cabeza de la humanidad natural",
            typeDescription = "Formado por Dios como primer hombre y representante de toda su descendencia; por su desobediencia entraron el pecado y la muerte en el mundo.",
            typeRefs = listOf("Génesis 2:7", "Génesis 3:17", "Génesis 3:19"),
            antitypeTitle = "Cristo, el postrer Adán y Señor de la nueva creación",
            antitypeDescription = "Por su obediencia perfecta hasta la cruz y su resurrección, Cristo introduce justificación, vida eterna y resurrección corporal para quienes están unidos a Él por la fe.",
            antitypeRefs = listOf("Romanos 5:14", "Romanos 5:19", "1 Corintios 15:22", "1 Corintios 15:45"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "Romanos 5:14 declara explícitamente que Adán «es figura (týpos) del que había de venir», y 1 Corintios 15:45 contrasta al «primer hombre Adán» con «el postrer Adán, espíritu vivificante».",
            strongCodes = listOf("G5179")
        ),
        BibleTypologyEntry(
            id = "cordero_pascual_cristo",
            category = TypologyCategory.FIESTAS_Y_SACRIFICIOS,
            title = "Cordero pascual / Cristo nuestra Pascua",
            typeTitle = "El cordero de la Pascua en Egipto",
            typeDescription = "Cordero macho de un año y sin defecto inmolado al atardecer; su sangre aplicada en los dinteles libró a los primogénitos de Israel del juicio en la noche de liberación.",
            typeRefs = listOf("Éxodo 12:3", "Éxodo 12:13", "Éxodo 12:46"),
            antitypeTitle = "Cristo, el Cordero de Dios y nuestra Pascua",
            antitypeDescription = "Jesús murió en la pascua como Cordero sin mancha ni contaminación, sin que ninguno de sus huesos fuera quebrado, derramando su sangre para librarnos de la ira venidera y de la esclavitud del pecado.",
            antitypeRefs = listOf("1 Corintios 5:7", "Juan 1:29", "Juan 19:36", "1 Pedro 1:19"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "1 Corintios 5:7 afirma directamente: «nuestra pascua, que es Cristo, ya fue sacrificada por nosotros», y Juan 19:36 cita el mandato pascual de Éxodo 12:46 como cumplido en la cruz.",
            strongCodes = listOf("G3957", "H6453", "G286")
        ),
        BibleTypologyEntry(
            id = "mana_pan_de_vida",
            category = TypologyCategory.OBJETOS_Y_LUGARES,
            title = "Maná del cielo / Pan de vida",
            typeTitle = "El maná descendido en el desierto",
            typeDescription = "Alimento cotidiano enviado por Dios desde el cielo durante cuarenta años para sustentar físicamente a Israel en su peregrinaje, enseñándole que no solo de pan vive el hombre.",
            typeRefs = listOf("Éxodo 16:4", "Éxodo 16:15", "Deuteronomio 8:3", "Salmos 78:24"),
            antitypeTitle = "Jesús, el verdadero Pan de vida",
            antitypeDescription = "Cristo es el verdadero pan del cielo enviado por el Padre: quien acude a Él con fe recibe vida espiritual presente y resurrección eterna, superior al maná temporal.",
            antitypeRefs = listOf("Juan 6:32", "Juan 6:35", "Juan 6:48", "1 Corintios 10:3"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "En Juan 6:31-35 el mismo Señor Jesús toma el episodio del maná como sombra preparatoria y se identifica como el «verdadero pan del cielo», mientras 1 Corintios 10:3-6 lo incluye entre los tipos espirituales.",
            strongCodes = listOf("H4478", "G3056")
        ),
        BibleTypologyEntry(
            id = "roca_golpeada_cristo",
            category = TypologyCategory.OBJETOS_Y_LUGARES,
            title = "Roca golpeada en el desierto / Roca espiritual",
            typeTitle = "La peña de Horeb hendida por la vara",
            typeDescription = "En la sed extrema del desierto, la peña golpeada por orden divina abrió un manantial abundante que preservó la vida de toda la congregación.",
            typeRefs = listOf("Éxodo 17:6", "Números 20:11", "Salmos 78:15"),
            antitypeTitle = "Cristo, la Roca espiritual que da agua viva",
            antitypeDescription = "Herido una sola vez por nuestros pecados, Cristo provee el agua viva del Espíritu Santo y acompaña fielmente a su pueblo a lo largo de la peregrinación cristiana.",
            antitypeRefs = listOf("1 Corintios 10:4", "Juan 7:37", "Juan 7:38"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "1 Corintios 10:4 declara literalmente «y la roca era Cristo», y en el versículo 6 Pablo califica estas experiencias del desierto como figuras (týpoi) escritas para amonestación nuestra.",
            strongCodes = listOf("G4073", "G5179")
        ),
        BibleTypologyEntry(
            id = "serpiente_bronce_hijo_levantado",
            category = TypologyCategory.EVENTOS,
            title = "Serpiente de bronce / Hijo del Hombre levantado",
            typeTitle = "La serpiente de bronce sobre un asta en el desierto",
            typeDescription = "Ante la plaga mortal de serpientes ardientes, Dios mandó levantar una serpiente de bronce: todo israelita mordido que alzaba la vista hacia ella quedaba sano.",
            typeRefs = listOf("Números 21:8", "Números 21:9"),
            antitypeTitle = "Jesús levantado en la cruz para salvación",
            antitypeDescription = "Al ser alzado en la cruz llevando la maldición del pecado, el Hijo del Hombre ofrece vida eterna gratuita a todo aquel que mira a Él creyendo.",
            antitypeRefs = listOf("Juan 3:14", "Juan 3:15", "Juan 12:32"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "Jesucristo mismo traza la correspondencia directa en Juan 3:14-15: «Y como Moisés levantó la serpiente en el desierto, así es necesario que el Hijo del Hombre sea levantado».",
            strongCodes = listOf("G4102", "G4991")
        ),
        BibleTypologyEntry(
            id = "arca_noe_salvacion",
            category = TypologyCategory.EVENTOS,
            title = "Arca de Noé / Salvación y bautismo",
            typeTitle = "El arca preservada en las aguas del diluvio",
            typeDescription = "Dios proveyó un refugio único de madera para salvar a Noé y su familia —ocho personas— a través de las mismas aguas que trajeron juicio sobre el mundo antiguo.",
            typeRefs = listOf("Génesis 6:14", "Génesis 7:17", "Génesis 8:1"),
            antitypeTitle = "La salvación en Cristo significada en el bautismo",
            antitypeDescription = "Así como el agua sostuvo el arca hacia una nueva tierra, la muerte y resurrección de Jesucristo salvan al creyente, cuya fe de buena conciencia se expresa en el bautismo.",
            antitypeRefs = listOf("1 Pedro 3:20", "1 Pedro 3:21", "Hebreos 11:7"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "1 Pedro 3:21 emplea expresamente el término griego antítypon («el bautismo que corresponde a esto / como antitipo») al enlazar la salvación por medio del arca con la resurrección de Jesucristo.",
            strongCodes = listOf("G499", "G4991")
        ),
        BibleTypologyEntry(
            id = "melquisedec_sumo_sacerdote",
            category = TypologyCategory.PERSONAS,
            title = "Melquisedec / Sumo Sacerdote eterno",
            typeTitle = "Melquisedec, rey de Salem y sacerdote del Dios Altísimo",
            typeDescription = "Figura singular anterior a Leví que reúne realeza justa y sacerdocio universal; recibió los diezmos de Abraham y lo bendijo tras la victoria, siendo cantado proféticamente en el Salmo 110.",
            typeRefs = listOf("Génesis 14:18", "Génesis 14:19", "Salmos 110:4"),
            antitypeTitle = "Cristo, sacerdote para siempre según el orden de Melquisedec",
            antitypeDescription = "Sin depender de genealogía levítica sino por el poder de una vida indestructible, Jesús une trono y sacerdocio eterno, intercediendo perpetuamente y salvando por completo a quienes se acercan a Dios.",
            antitypeRefs = listOf("Hebreos 5:6", "Hebreos 7:3", "Hebreos 7:17", "Hebreos 7:24"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "Hebreos 5 al 7 interpreta Salmos 110:4 y Génesis 14 como la base directa del sacerdocio superior de Cristo, señalando que Melquisedec fue «hecho semejante al Hijo de Dios».",
            strongCodes = listOf("G749", "H3548")
        ),
        BibleTypologyEntry(
            id = "tabernaculo_sacrificios_cristo",
            category = TypologyCategory.OBJETOS_Y_LUGARES,
            title = "Tabernáculo y sacrificios / Obra sacerdotal de Cristo",
            typeTitle = "El santuario terrenal, el velo y los sacrificios diarios",
            typeDescription = "Tienda levantada conforme al modelo mostrado a Moisés en el monte, con altar de holocaustos, candelabro, mesa y velo que separaba la presencia santísima y requería ofrendas continuas.",
            typeRefs = listOf("Éxodo 25:8", "Éxodo 25:40", "Éxodo 26:33"),
            antitypeTitle = "El verdadero santuario celestial y el sacrificio único de Cristo",
            antitypeDescription = "El Verbo habitó («tabernaculizó») entre nosotros, rasgó el velo mediante su carne y entró en el santuario verdadero del cielo con un solo sacrificio que perfecciona para siempre a los santificados.",
            antitypeRefs = listOf("Hebreos 8:5", "Hebreos 9:11", "Hebreos 9:24", "Hebreos 10:1", "Hebreos 10:20"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "Hebreos 8:5 y 10:1 llaman a todo el sistema levítico «figura y sombra (skiá) de las cosas celestiales», y Hebreos 9:24 llama al santuario hecho de mano «figura (antítypa) del verdadero».",
            strongCodes = listOf("G499", "G4639", "G5179")
        ),
        BibleTypologyEntry(
            id = "dia_expiacion_lugar_santisimo",
            category = TypologyCategory.FIESTAS_Y_SACRIFICIOS,
            title = "Día de la Expiación / Entrada en el lugar santísimo",
            typeTitle = "El rito anual de Levítico 16 sobre el propiciatorio",
            typeDescription = "Una vez al año el sumo sacerdote entraba solo tras el velo con sangre expiatoria para rociar el propiciatorio y confesar las transgresiones del pueblo sobre el macho cabrío enviado fuera.",
            typeRefs = listOf("Levítico 16:2", "Levítico 16:15", "Levítico 16:34"),
            antitypeTitle = "Acceso confiado al trono de gracia por la sangre de Jesús",
            antitypeDescription = "Jesús entró una sola vez para siempre en el Lugar Santísimo celestial con su propia sangre, purificando nuestra conciencia, abriendo camino nuevo y vivo y constituyéndose en nuestra propiciación.",
            antitypeRefs = listOf("Hebreos 9:7", "Hebreos 9:12", "Hebreos 10:19", "Romanos 3:25"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "Hebreos 9:7-14 y 10:19-22 contrastan explícitamente la entrada anual repetida de Levítico 16 con la entrada definitiva y perfecta de Cristo en el santuario celestial.",
            strongCodes = listOf("H3727", "G749", "G4639")
        ),
        BibleTypologyEntry(
            id = "sacerdocio_levitico_eterno",
            category = TypologyCategory.INSTITUCIONES,
            title = "Sacerdocio levítico / Sacerdocio eterno de Cristo",
            typeTitle = "Aarón y los sacerdotes mortales como mediadores",
            typeDescription = "Consagrados con vestiduras de gloria y ofrendas continuas para presentar sacrificios y bendecir a Israel, aunque necesitaban ofrecer primero por sus propios pecados y eran relevados por la muerte.",
            typeRefs = listOf("Éxodo 28:1", "Números 18:1", "Deuteronomio 10:8"),
            antitypeTitle = "El Sumo Sacerdote sin pecado y el real sacerdocio",
            antitypeDescription = "Cristo es un Sumo Sacerdote santo, inocente e inmutable que vive para siempre intercediendo, y hace de todos los redimidos un real sacerdocio para ofrecer sacrificios espirituales.",
            antitypeRefs = listOf("Hebreos 4:14", "Hebreos 7:26", "1 Pedro 2:9"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "La epístola a los Hebreos (4:14-7:28) desarrolla sistemáticamente la institución aarónica como preparación y contraste respecto al sacerdocio definitivo de Jesucristo.",
            strongCodes = listOf("H3548", "G749")
        ),
        BibleTypologyEntry(
            id = "reino_davidico_mesias",
            category = TypologyCategory.INSTITUCIONES,
            title = "Reino davídico / Reino eterno del Mesías",
            typeTitle = "El pacto eterno con David y su trono en Sion",
            typeDescription = "Dios prometió a David afirmar su descendencia y su trono para siempre, haciendo de su reinado el modelo del gobierno justo y pastoril sobre el pueblo del pacto.",
            typeRefs = listOf("2 Samuel 7:12", "2 Samuel 7:16", "Salmos 89:3"),
            antitypeTitle = "Jesucristo, Hijo de David cuyo reino no tendrá fin",
            antitypeDescription = "Resucitado de entre los muertos y sentado a la diestra de Dios, Jesús hereda el trono de David para reinar eternamente con justicia sobre toda lengua y nación.",
            antitypeRefs = listOf("Lucas 1:32", "Lucas 1:33", "Hechos 2:30", "Apocalipsis 22:16"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "El anuncio angélico en Lucas 1:32-33 y el sermón de Pedro en Hechos 2:30-36 vinculan el pacto davídico de 2 Samuel 7 directamente con la exaltación real de Jesucristo.",
            strongCodes = listOf("H1285", "G932")
        ),
        BibleTypologyEntry(
            id = "primicias_cristo_resucitado",
            category = TypologyCategory.FIESTAS_Y_SACRIFICIOS,
            title = "Fiesta de las Primicias / Cristo primicias de resurrección",
            typeTitle = "La primera gavilla mecida ante el Señor",
            typeDescription = "Al día siguiente del reposo posterior a la Pascua, Israel presentaba las primicias de la siega ante Dios como consagración y garantía de toda la cosecha venidera.",
            typeRefs = listOf("Levítico 23:10", "Levítico 23:11", "Deuteronomio 26:2"),
            antitypeTitle = "Cristo resucitado como primicias de los creyentes",
            antitypeDescription = "Al resucitar al tercer día —justo al comenzar la semana tras la Pascua—, Cristo es la primera gavilla glorificada que asegura la resurrección futura de todos los suyos.",
            antitypeRefs = listOf("1 Corintios 15:20", "1 Corintios 15:23", "Colosenses 1:18"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "1 Corintios 15:20 y 23 designan explícitamente al Señor resucitado como «primicias de los que durmieron», tomando el lenguaje de Levítico 23:10-11.",
            strongCodes = listOf("G5547", "G2198")
        ),
        BibleTypologyEntry(
            id = "jonas_senial_resurreccion",
            category = TypologyCategory.EVENTOS,
            title = "Jonás en el gran pez / Muerte y resurrección",
            typeTitle = "Tres días y tres noches en el abismo y liberación al tercer día",
            typeDescription = "Entregado a las aguas bravías para calmar la tempestad sobre la nave, Jonás fue preservado tres días en el vientre del gran pez y devuelto a tierra para predicar a las naciones.",
            typeRefs = listOf("Jonás 2:1", "Jonás 2:10"),
            antitypeTitle = "La señal del Hijo del Hombre en el corazón de la tierra",
            antitypeDescription = "Jesús murió para traer paz ante el juicio y permaneció sepultado hasta el tercer día, venciendo la muerte para que el arrepentimiento alcance a todas las naciones.",
            antitypeRefs = listOf("Mateo 12:39", "Mateo 12:40", "Lucas 11:30"),
            basisKind = TypologyBasisKind.EXPLICIT_TYPOLOGY,
            basisExplanation = "Jesucristo mismo establece el paralelismo en Mateo 12:40: «Porque como estuvo Jonás en el vientre del gran pez tres días y tres noches, así estará el Hijo del Hombre...».",
            strongCodes = listOf("G2424", "G5547")
        ),
        BibleTypologyEntry(
            id = "exodo_redencion_pecado",
            category = TypologyCategory.EVENTOS,
            title = "Éxodo de Egipto / Redención del pecado",
            typeTitle = "Liberación de la esclavitud en Egipto y paso del Mar Rojo",
            typeDescription = "Con brazo extendido y a través del mar, Dios rescató a un pueblo oprimido para hacerlo suyo, guiarlo en el desierto y conducirlo hacia la tierra prometida.",
            typeRefs = listOf("Éxodo 6:6", "Éxodo 14:30", "Oseas 11:1"),
            antitypeTitle = "Traslado del reino de las tinieblas al reino de Cristo",
            antitypeDescription = "Cristo cumple en su persona la historia de Israel y ejecuta un nuevo éxodo definitivo: libera del yugo del pecado y de la muerte mediante su cruz y resurrección.",
            antitypeRefs = listOf("Mateo 2:15", "Colosenses 1:13", "1 Corintios 10:1"),
            basisKind = TypologyBasisKind.THEMATIC_PARALLEL,
            basisExplanation = "Paralelo temático y redentor en toda la Escritura: Mateo 2:15 aplica Oseas 11:1 a Jesús, y Pablo en 1 Corintios 10:1-2 toma el cruce del Mar Rojo como cuadro espiritual de nuestra identificación con Cristo.",
            strongCodes = listOf("H1285", "G4991")
        ),
        BibleTypologyEntry(
            id = "sacrificio_isaac_hijo_unigenito",
            category = TypologyCategory.EVENTOS,
            title = "Sacrificio de Isaac / Entrega del Hijo unigénito",
            typeTitle = "El hijo amado en el monte Moriah y el carnero sustituto",
            typeDescription = "Abraham subió con Isaac llevando la leña del holocausto, confiando en que Dios mismo proveería el cordero y era poderoso para levantar aun de entre los muertos.",
            typeRefs = listOf("Génesis 22:2", "Génesis 22:8", "Génesis 22:13"),
            antitypeTitle = "El Padre entrega a su Hijo unigénito como sustituto",
            antitypeDescription = "Dios no escatimó ni a su propio Hijo sino que lo entregó por todos nosotros en el Calvario y lo levantó glorioso de los muertos para justificación.",
            antitypeRefs = listOf("Hebreos 11:17", "Hebreos 11:19", "Juan 3:16", "Romanos 8:32"),
            basisKind = TypologyBasisKind.THEMATIC_PARALLEL,
            basisExplanation = "Paralelo temático respaldado por Hebreos 11:19, que señala que Abraham recobró a Isaac «en sentido figurado» (parabolḗ), resonando con el lenguaje de Romanos 8:32 sobre el Hijo propio entregado.",
            strongCodes = listOf("G26", "G4102")
        ),
        BibleTypologyEntry(
            id = "jose_rechazado_exaltado",
            category = TypologyCategory.PERSONAS,
            title = "José rechazado y exaltado / Cristo Salvador",
            typeTitle = "El hermano amado vendido y elevado como gobernador",
            typeDescription = "Rechazado por envidia de sus propios hermanos y arrojado a prisión pese a su inocencia, José fue exaltado junto al trono para preservar la vida y perdonar a los que lo traicionaron.",
            typeRefs = listOf("Génesis 37:28", "Génesis 41:41", "Génesis 50:20"),
            antitypeTitle = "Jesús rechazado por los suyos y exaltado como Salvador",
            antitypeDescription = "Entregado por envidia y levantado por el poder de Dios como Príncipe y Salvador, Cristo concede arrepentimiento, perdón y sustento espiritual aun a quienes lo traspasaron.",
            antitypeRefs = listOf("Hechos 7:9", "Hechos 7:13", "Hechos 5:31"),
            basisKind = TypologyBasisKind.THEMATIC_PARALLEL,
            basisExplanation = "Paralelo temático histórico: aunque el Nuevo Testamento no llama explícitamente «tipo» a José, el discurso de Esteban en Hechos 7:9-13 traza su rechazo, vindicación y salvación como patrón repetido hasta Cristo.",
            strongCodes = listOf("G4991", "G2316")
        )
    )

    private val indexedEntries: List<Pair<BibleTypologyEntry, String>> by lazy {
        entries.map { entry ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(entry.title).append(' ')
                    append(entry.typeTitle).append(' ')
                    append(entry.typeDescription).append(' ')
                    append(entry.antitypeTitle).append(' ')
                    append(entry.antitypeDescription).append(' ')
                    append(entry.basisKind.label).append(' ')
                    append(entry.basisExplanation).append(' ')
                    append(entry.category.label).append(' ')
                    entry.allRefs.forEach { append(it).append(' ') }
                    entry.strongCodes.forEach { append(it).append(' ') }
                }
            )
            entry to blob
        }
    }

    fun normalizeForSearch(raw: String): String = SearchTextUtils.normalizeForSearch(raw)

    fun filter(
        query: String,
        selectedCategory: TypologyCategory?
    ): List<BibleTypologyEntry> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        if (normQuery.isEmpty() && selectedCategory == null) return entries
        if (normQuery.isEmpty()) return entries.filter { it.category == selectedCategory }

        return indexedEntries.mapNotNull { (entry, blob) ->
            val matchesCategory = selectedCategory == null || entry.category == selectedCategory
            if (matchesCategory && blob.contains(normQuery)) entry else null
        }
    }
}
