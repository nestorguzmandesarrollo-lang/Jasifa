package com.example.data

import com.example.ui.ActiveBiblePreviewState

data class CommentaryPhraseNote(
    val phrase: String,
    val grammaticalAndLiterarySense: String,
    val strongCode: String? = null
)

data class BibleCommentaryEntry(
    val id: String,
    val reference: String,
    val sectionTitle: String,
    val contextualSummary: String,
    val phraseNotes: List<CommentaryPhraseNote>,
    val strongCodes: List<String>,
    val fallbackVerseText: String
)

data class ResolvedBibleCommentary(
    val entry: BibleCommentaryEntry,
    val versionCode: String,
    val verseText: String
)

object BibleCommentaryCatalog {

    val entries: List<BibleCommentaryEntry> = listOf(
        BibleCommentaryEntry(
            id = "hebreos_4_12",
            reference = "Hebreos 4:12",
            sectionTitle = "La Palabra viva que discierne el corazón",
            contextualSummary = "Escrito a creyentes tentados a retroceder bajo presión, el capítulo 4 exhorta a entrar en el reposo de Dios tomando en serio la advertencia del Salmo 95: la Escritura no es letra muerta del pasado, sino la voz activa de Dios que examina la fidelidad interior.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Porque la palabra de Dios",
                    grammaticalAndLiterarySense = "En griego ho lógos tou Theou. Aquí designa el mensaje hablado y escrito por Dios —especialmente las promesas y advertencias bíblicas citadas en los capítulos 3 y 4— cargado de autoridad divina.",
                    strongCode = "G3056"
                ),
                CommentaryPhraseNote(
                    phrase = "es viva y eficaz",
                    grammaticalAndLiterarySense = "El participio zōn («viva») subraya vigencia permanente, mientras el adjetivo energēs («eficaz», raíz de energía) expresa potencia operante: la Palabra produce lo que declara y nunca vuelve vacía.",
                    strongCode = "G2198"
                ),
                CommentaryPhraseNote(
                    phrase = "más cortante que toda espada de dos filos",
                    grammaticalAndLiterarySense = "El término máchaira alude a una daga o espada corta de doble filo empleada tanto en combate como en el sacrificio sacerdotal; no deja ángulo sin alcanzar ni excusa sin descubrir.",
                    strongCode = "G3162"
                ),
                CommentaryPhraseNote(
                    phrase = "hasta partir el alma y el espíritu",
                    grammaticalAndLiterarySense = "No enseña una disección anatómica sino una penetración total en la vida interior: psychē (vida consciente, emociones y voluntad) y pneuma (dimensión espiritual orientada a Dios) quedan totalmente expuestos ante Su luz.",
                    strongCode = "G5590"
                ),
                CommentaryPhraseNote(
                    phrase = "las intenciones del corazón",
                    grammaticalAndLiterarySense = "En el pensamiento bíblico, kardia («corazón») es el centro moral de las decisiones y motivos. La Palabra actúa como crítico (kritikós, «juez que discierne») de los pensamientos antes de que se traduzcan en actos.",
                    strongCode = "G2588"
                )
            ),
            strongCodes = listOf("G3056", "G2198", "G1756", "G3162", "G5590", "G4151", "G2588"),
            fallbackVerseText = "Porque la palabra de Dios es viva y eficaz, y más cortante que toda espada de dos filos; y penetra hasta partir el alma y el espíritu, las coyunturas y los tuétanos, y discierne los pensamientos y las intenciones del corazón."
        ),
        BibleCommentaryEntry(
            id = "genesis_1_1",
            reference = "Génesis 1:1",
            sectionTitle = "El origen soberano de toda la creación",
            contextualSummary = "Prólogo teológico del Pentateuco y de toda la Biblia. Frente a los mitos cosmogónicos del antiguo Cercano Oriente que describían dioses nacidos de la materia en conflicto, Moisés afirma la creación libre y ordenada desde el principio por un solo Dios.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "En el principio",
                    grammaticalAndLiterarySense = "El hebreo berēshīt combina la preposición be- con rēshīt («comienzo, primicia»), marcando el inicio absoluto del tiempo, el espacio y la historia redentora.",
                    strongCode = "H7225"
                ),
                CommentaryPhraseNote(
                    phrase = "creó Dios",
                    grammaticalAndLiterarySense = "El verbo hebreo bārā aparece en singular pese al sustantivo plural de majestad Elohim, destacando unidad de ser y plenitud de poder; bārā en el Antiguo Testamento tiene exclusivamente a Dios como sujeto.",
                    strongCode = "H430"
                ),
                CommentaryPhraseNote(
                    phrase = "los cielos y la tierra",
                    grammaticalAndLiterarySense = "Figura literaria llamada merismo: al nombrar los dos extremos opuestos («arriba y abajo»), el texto abarca la totalidad organizada del universo visible e invisible."
                )
            ),
            strongCodes = listOf("H7225", "H430"),
            fallbackVerseText = "En el principio creó Dios los cielos y la tierra."
        ),
        BibleCommentaryEntry(
            id = "salmos_23_1",
            reference = "Salmos 23:1",
            sectionTitle = "El Señor como Pastor suficiente del pacto",
            contextualSummary = "Salmo davídico de confianza escrito desde la experiencia pastoral y real de Israel. En el antiguo Oriente los reyes eran llamados «pastores» de sus pueblos, pero David confiesa que su verdadero Rey y Pastor es el Dios del pacto.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Jehová es mi pastor",
                    grammaticalAndLiterarySense = "Emplea el nombre personal del pacto (YHWH) unido al participio activo rō‘î («el que me pastorea continuamente»), expresando cuidado personal, guía, provisión y defensa diaria.",
                    strongCode = "H3068"
                ),
                CommentaryPhraseNote(
                    phrase = "nada me faltará",
                    grammaticalAndLiterarySense = "El imperfecto hebreo lō’ ’echsār indica certeza continua: bajo la tutela del Pastor fiel, la vida del creyente no queda desprovista de lo necesario para cumplir su propósito."
                )
            ),
            strongCodes = listOf("H3068", "H2617", "H7965"),
            fallbackVerseText = "Jehová es mi pastor; nada me faltará."
        ),
        BibleCommentaryEntry(
            id = "salmos_119_105",
            reference = "Salmos 119:105",
            sectionTitle = "La Escritura como lámpara en la oscuridad",
            contextualSummary = "Perteneciente a la estrofa Nun del gran salmo acróstico sobre la Torá, este verso refleja la experiencia cotidiana del peregrino que camina de noche por senderos pedregosos de Judea guiado por una pequeña lámpara de aceite.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Lámpara es a mis pies tu palabra",
                    grammaticalAndLiterarySense = "En hebreo nēr le-raglî debārekā: una lámpara de mano alumbraba solo el paso inmediato, enseñando obediencia paso a paso fundada en la palabra revelada (dābār).",
                    strongCode = "H1697"
                ),
                CommentaryPhraseNote(
                    phrase = "y lumbrera a mi camino",
                    grammaticalAndLiterarySense = "El paralelismo sinónimo hebreo une «lámpara» con ’ōr («luz» amplia), mostrando que la ley divina (torah) ilumina tanto la decisión urgente como el horizonte entero de la vida.",
                    strongCode = "H216"
                )
            ),
            strongCodes = listOf("H1697", "H216", "H8451"),
            fallbackVerseText = "Lámpara es a mis pies tu palabra, y lumbrera a mi camino."
        ),
        BibleCommentaryEntry(
            id = "josue_1_8",
            reference = "Josué 1:8",
            sectionTitle = "Meditación bíblica y obediencia valiente",
            contextualSummary = "Pronunciado en las llanuras de Moab justo tras la muerte de Moisés, antes de cruzar el Jordán. El liderazgo de Josué no dependería de táctica militar autónoma, sino de permanecer arraigado en el libro de la ley ya recibido.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "este libro de la ley",
                    grammaticalAndLiterarySense = "Se refiere al cuerpo escrito de instrucción divina (torah) confiado por Moisés, consolidando la autoridad permanente de la Escritura por encima de cada generación de líderes.",
                    strongCode = "H8451"
                ),
                CommentaryPhraseNote(
                    phrase = "de día y de noche meditarás en él",
                    grammaticalAndLiterarySense = "El verbo hebreo hāgāh significa «murmurar o recitar en voz baja con reflexión continua», práctica de lectura repetida para interiorizar los mandatos y obrar conforme a ellos."
                )
            ),
            strongCodes = listOf("H8451", "H1697", "H3068"),
            fallbackVerseText = "Nunca se apartará de tu boca este libro de la ley, sino que de día y de noche meditarás en él, para que guardes y hagas conforme a todo lo que en él está escrito; porque entonces harás prosperar tu camino, y todo te saldrá bien."
        ),
        BibleCommentaryEntry(
            id = "proverbios_3_5",
            reference = "Proverbios 3:5",
            sectionTitle = "Confianza plena frente a la autosuficiencia",
            contextualSummary = "Parte de las exhortaciones sapienciales de un padre a su hijo en los capítulos 1–9 de Proverbios, donde la verdadera sabiduría comienza en la entrega reverente al Señor y no en la astucia calculada.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Fíate de Jehová de todo tu corazón",
                    grammaticalAndLiterarySense = "El imperativo bēṭaḥ («apóyate con seguridad») unido a lēb («corazón», sede de la voluntad y el juicio) exige lealtad indivisa al Dios del pacto.",
                    strongCode = "H3820"
                ),
                CommentaryPhraseNote(
                    phrase = "y no te apoyes en tu propia prudencia",
                    grammaticalAndLiterarySense = "El verbo šā‘an («recostarse sobre un báculo») advierte contra descansar en la comprensión humana finita como fundamento último de seguridad."
                )
            ),
            strongCodes = listOf("H3068", "H3820", "H539"),
            fallbackVerseText = "Fíate de Jehová de todo tu corazón, y no te apoyes en tu propia prudencia."
        ),
        BibleCommentaryEntry(
            id = "jeremias_29_11",
            reference = "Jeremías 29:11",
            sectionTitle = "Fidelidad del pacto en medio del exilio",
            contextualSummary = "Extracto de la carta enviada por Jeremías desde Jerusalén a los desterrados en Babilonia (597 a.C.). Contrarresta falsas promesas de regreso inmediato anunciando setenta años de espera, pero garantiza que el juicio no anula el futuro del pueblo.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "pensamientos de paz, y no de mal",
                    grammaticalAndLiterarySense = "En hebreo maḥšebōt šālōm: planes de bienestar integral, reconciliación y restauración (šālōm), no simple ausencia de conflicto sino plenitud bajo la bendición divina.",
                    strongCode = "H7965"
                ),
                CommentaryPhraseNote(
                    phrase = "el fin que esperáis",
                    grammaticalAndLiterarySense = "Expresión idiomática (’aḥarît wetiqwāh) que significa «un porvenir y una esperanza», apuntando históricamente al retorno tras el exilio y teológicamente a la fidelidad inmutable de Dios."
                )
            ),
            strongCodes = listOf("H3068", "H7965", "H1285"),
            fallbackVerseText = "Porque yo sé los pensamientos que tengo acerca de vosotros, dice Jehová, pensamientos de paz, y no de mal, para daros el fin que esperáis."
        ),
        BibleCommentaryEntry(
            id = "juan_1_1",
            reference = "Juan 1:1",
            sectionTitle = "El Verbo eterno que es Dios",
            contextualSummary = "Prólogo cristológico del cuarto Evangelio que hace eco intencional de Génesis 1:1 («En el principio») para revelar que el mismo Verbo creador entró en la historia humana en Jesús de Nazaret.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "En el principio era el Verbo",
                    grammaticalAndLiterarySense = "El imperfecto griego ēn («existía continuamente») contrasta con egéneto («llegó a ser» en el v. 3): el Lógos ya existía antes de toda creación.",
                    strongCode = "G3056"
                ),
                CommentaryPhraseNote(
                    phrase = "el Verbo era con Dios, y el Verbo era Dios",
                    grammaticalAndLiterarySense = "La preposición prós ton Theón indica comunión cara a cara (distinción personal), mientras que Theós sin artículo antes del verbo afirma plena naturaleza divina sin confundir las personas de la Trinidad.",
                    strongCode = "G2316"
                )
            ),
            strongCodes = listOf("G3056", "G2316", "H7225"),
            fallbackVerseText = "En el principio era el Verbo, y el Verbo era con Dios, y el Verbo era Dios."
        ),
        BibleCommentaryEntry(
            id = "juan_3_16",
            reference = "Juan 3:16",
            sectionTitle = "El amor salvador del Padre en el Hijo",
            contextualSummary = "Conclusión teológica del diálogo nocturno de Jesús con Nicodemo (maestro fariseo en Jerusalén). Tras recordar la serpiente levantada en el desierto, expone la iniciativa amorosa de Dios hacia un mundo perdido.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Porque de tal manera amó Dios al mundo",
                    grammaticalAndLiterarySense = "El adverbio griego houtōs («de este modo, hasta tal punto») señala la magnitud sacrificial del amor agápē de Dios, dirigido a una humanidad necesitada sin distinción nacional.",
                    strongCode = "G26"
                ),
                CommentaryPhraseNote(
                    phrase = "para que todo aquel que en él cree",
                    grammaticalAndLiterarySense = "El participio presente pisteuōn («todo el que cree / confía continuamente») expresa fe personal y perseverante en el Hijo unigénito, resultando en vida eterna.",
                    strongCode = "G4102"
                )
            ),
            strongCodes = listOf("G26", "G2316", "G4102", "G4991"),
            fallbackVerseText = "Porque de tal manera amó Dios al mundo, que ha dado a su Hijo unigénito, para que todo aquel que en él cree, no se pierda, mas tenga vida eterna."
        ),
        BibleCommentaryEntry(
            id = "juan_14_6",
            reference = "Juan 14:6",
            sectionTitle = "Cristo: el único camino, verdad y vida",
            contextualSummary = "Dicho en el aposento alto la noche previa a la crucifixión para consolar a los discípulos turbados ante el anuncio de su partida y responder a la pregunta de Tomás sobre el camino hacia el Padre.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Yo soy el camino, y la verdad, y la vida",
                    grammaticalAndLiterarySense = "Sexto gran «Yo soy» (egō eimi) del Evangelio de Juan. Gramaticalmente «el camino» es la afirmación central explicada por «la verdad» (alētheia, revelación fiel del Padre) y «la vida» (zōē, vida eterna participada).",
                    strongCode = "G225"
                ),
                CommentaryPhraseNote(
                    phrase = "nadie viene al Padre, sino por mí",
                    grammaticalAndLiterarySense = "Cláusula exclusiva que presenta a Jesucristo no solo como guía que señala una ruta externa, sino como el Mediador mismo que abre acceso al Padre.",
                    strongCode = "G2424"
                )
            ),
            strongCodes = listOf("G2424", "G225", "G2198"),
            fallbackVerseText = "Jesús le dijo: Yo soy el camino, y la verdad, y la vida; nadie viene al Padre, sino por mí."
        ),
        BibleCommentaryEntry(
            id = "romanos_8_28",
            reference = "Romanos 8:28",
            sectionTitle = "La providencia soberana en el sufrimiento",
            contextualSummary = "Cumbre del capítulo dedicado a la vida en el Espíritu y la esperanza futura frente a los padecimientos presentes de los creyentes en Roma. No promete ausencia de dolor, sino propósito redentor gobernado por Dios.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "a los que aman a Dios, todas las cosas les ayudan a bien",
                    grammaticalAndLiterarySense = "El verbo synergei («coopera juntamente») subraya la acción providencial de Dios tejiendo aun las pruebas dentro de su propósito salvífico para quienes responden en amor (agápē).",
                    strongCode = "G26"
                ),
                CommentaryPhraseNote(
                    phrase = "conforme a su propósito son llamados",
                    grammaticalAndLiterarySense = "El contexto inmediato (v. 29) define ese «bien» final: ser hechos conformes a la imagen del Hijo, mostrando que la meta de la providencia es la santificación y la gloria.",
                    strongCode = "G2316"
                )
            ),
            strongCodes = listOf("G26", "G2316", "G4151"),
            fallbackVerseText = "Y sabemos que a los que aman a Dios, todas las cosas les ayudan a bien, esto es, a los que conforme a su propósito son llamados."
        ),
        BibleCommentaryEntry(
            id = "1_corintios_13_4",
            reference = "1 Corintios 13:4",
            sectionTitle = "El carácter paciente y humilde del amor ágape",
            contextualSummary = "En el centro de la discusión sobre los dones espirituales en Corinto (caps. 12–14), Pablo inserta este himno para corregir la rivalidad y la arrogancia de la iglesia: sin amor sacrificial, aun los dones más visibles carecen de valor.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "El amor es sufrido, es benigno",
                    grammaticalAndLiterarySense = "En griego hē agápē makrothymēi, chrēsteúetai: los verbos activos describen no un sentimiento pasajero sino acciones constantes —paciencia larga ante ofensas y bondad generosa que sirve al prójimo.",
                    strongCode = "G26"
                ),
                CommentaryPhraseNote(
                    phrase = "no es jactancioso, no se envanece",
                    grammaticalAndLiterarySense = "Contrasta directamente con el orgullo espiritual de algunos corintios (physióō, «hincharse de soberbia»): el amor verdadero busca la edificación ajena antes que el prestigio propio.",
                    strongCode = "G5485"
                )
            ),
            strongCodes = listOf("G26", "G5485", "G4151"),
            fallbackVerseText = "El amor es sufrido, es benigno; el amor no tiene envidia, el amor no es jactancioso, no se envanece;"
        ),
        BibleCommentaryEntry(
            id = "efesios_6_17",
            reference = "Efesios 6:17",
            sectionTitle = "La armadura espiritual y la espada del Espíritu",
            contextualSummary = "En la exhortación final de la carta escrita desde prisión, Pablo adapta la imaginería de Isaías 59 sobre el Mesías guerrero y el equipo del soldado romano para describir la firmeza espiritual de la Iglesia.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "el yelmo de la salvación",
                    grammaticalAndLiterarySense = "Protección de la mente y la esperanza firme en la salvación consumada por Cristo frente al desánimo y la acusación.",
                    strongCode = "G4991"
                ),
                CommentaryPhraseNote(
                    phrase = "la espada del Espíritu, que es la palabra de Dios",
                    grammaticalAndLiterarySense = "Aquí se emplea rhēma Theou («palabra declarada o proclamada») junto a máchaira («espada») y Pneuma («Espíritu»): el Espíritu Santo vuelve cortante la verdad bíblica aplicada con fe frente a la tentación.",
                    strongCode = "G3162"
                )
            ),
            strongCodes = listOf("G4991", "G3162", "G4151", "G3056"),
            fallbackVerseText = "Y tomad el yelmo de la salvación, y la espada del Espíritu, que es la palabra de Dios;"
        ),
        BibleCommentaryEntry(
            id = "2_timoteo_3_16",
            reference = "2 Timoteo 3:16",
            sectionTitle = "Inspiración divina y suficiencia de la Escritura",
            contextualSummary = "Última epístola pastoral de Pablo desde Roma dirigida a Timoteo en Éfeso, advirtiendo contra tiempos engañosos y anclando el ministerio cristiano en las Sagradas Escrituras recibidas desde la niñez.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Toda la Escritura es inspirada por Dios",
                    grammaticalAndLiterarySense = "La palabra compuesta theópneustos («exhalada o soplada por Dios») enseña el origen divino de los escritos sagrados: no nacen de simple impulso humano sino del aliento creador del Espíritu.",
                    strongCode = "G2316"
                ),
                CommentaryPhraseNote(
                    phrase = "y útil para enseñar, para redargüir",
                    grammaticalAndLiterarySense = "Enumera cuatro frutos prácticos: doctrina sana (qué creer), refutación del error, corrección de conducta e instrucción formativa en justicia.",
                    strongCode = "G225"
                )
            ),
            strongCodes = listOf("G2316", "G4151", "G225", "G3056"),
            fallbackVerseText = "Toda la Escritura es inspirada por Dios, y útil para enseñar, para redargüir, para corregir, para instruir en justicia,"
        ),
        BibleCommentaryEntry(
            id = "hebreos_11_1",
            reference = "Hebreos 11:1",
            sectionTitle = "Naturaleza bíblica de la fe perseverante",
            contextualSummary = "Pórtico de la galería de testigos fieles del Antiguo Testamento. Antes de citar a Abel, Enoc, Noé y Abraham, el autor describe cómo opera la fe genuina ante promesas futuras todavía invisibles.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "la certeza de lo que se espera",
                    grammaticalAndLiterarySense = "El sustantivo hypóstasis designa fundamento sólido o título de propiedad presente: la fe (pístis) otorga realidad firme en el alma a lo que Dios ha prometido.",
                    strongCode = "G4102"
                ),
                CommentaryPhraseNote(
                    phrase = "la convicción de lo que no se ve",
                    grammaticalAndLiterarySense = "Élegchos significa «prueba convincente» o demostración interior: la fe no es credulidad ciega, sino confianza razonada en la veracidad de Dios más allá de la vista física."
                )
            ),
            strongCodes = listOf("G4102", "G225"),
            fallbackVerseText = "Es, pues, la fe la certeza de lo que se espera, la convicción de lo que no se ve."
        ),
        BibleCommentaryEntry(
            id = "filipenses_4_13",
            reference = "Filipenses 4:13",
            sectionTitle = "Contentamiento fortalecido en Cristo",
            contextualSummary = "Escrita desde prisión al agradecer la ofrenda generosa de la iglesia de Filipos. Lejos de ser un lema aislado de éxito personal, expresa suficiencia espiritual tanto en abundancia como en escasez.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Todo lo puedo",
                    grammaticalAndLiterarySense = "El verbo ischýō («tener vigor o resistencia») retoma directamente el versículo 12: Pablo puede atravesar hambre, abundancia y cárcel sin perder gozo ni fidelidad.",
                    strongCode = "G1411"
                ),
                CommentaryPhraseNote(
                    phrase = "en Cristo que me fortalece",
                    grammaticalAndLiterarySense = "El participio presente endynamoûnti («el que continuamente infunde poder en mí», de dýnamis) muestra que la fortaleza procede de la unión vital con Cristo.",
                    strongCode = "G5547"
                )
            ),
            strongCodes = listOf("G1411", "G5547", "G5485"),
            fallbackVerseText = "Todo lo puedo en Cristo que me fortalece."
        )
    )

    private val stopwords: Set<String> = setOf(
        "para", "como", "todo", "toda", "todos", "todas", "hasta", "sobre", "entre",
        "quien", "donde", "cuando", "esto", "esta", "estos", "estas", "pero", "sino",
        "pues", "cual", "tambien", "tiene", "tienen", "sera", "fueron", "estan", "desde",
        "hacia", "antes", "despues", "contra", "nuestro", "nuestra", "vosotros", "nosotros",
        "ellos", "ellas", "habia", "hemos", "dijo", "dice", "porque", "aquel", "aquella",
        "sois", "tenga", "pues", "sean", "como", "mas", "cuyos", "cuya", "nunca", "entonces",
        "conforme", "esta", "este", "esos", "esas", "algo", "nada", "bien", "estan", "eres"
    )

    private val indexedCommentaryBlobs: Map<String, String> by lazy {
        entries.associate { entry ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(entry.reference).append(' ')
                    append(entry.sectionTitle).append(' ')
                    append(entry.contextualSummary).append(' ')
                    entry.phraseNotes.forEach { note ->
                        append(note.phrase).append(' ')
                        append(note.grammaticalAndLiterarySense).append(' ')
                        note.strongCode?.let { append(it).append(' ') }
                    }
                    entry.strongCodes.forEach { append(it).append(' ') }
                }
            )
            entry.id to blob
        }
    }

    fun resolveEntries(previewState: ActiveBiblePreviewState): List<ResolvedBibleCommentary> {
        return entries.map { entry ->
            val preview = previewState.lookupVersePreview(entry.reference)
            ResolvedBibleCommentary(
                entry = entry,
                versionCode = preview?.first ?: previewState.selectedVersionCode,
                verseText = preview?.second ?: entry.fallbackVerseText
            )
        }
    }

    fun filter(
        resolvedEntries: List<ResolvedBibleCommentary>,
        query: String
    ): List<ResolvedBibleCommentary> {
        val normQuery = SearchTextUtils.normalizeForSearch(query)
        if (normQuery.isEmpty()) return resolvedEntries

        return resolvedEntries.filter { resolved ->
            val normVerse = SearchTextUtils.normalizeForSearch(resolved.verseText)
            val commentaryBlob = indexedCommentaryBlobs[resolved.entry.id].orEmpty()
            normVerse.contains(normQuery) || commentaryBlob.contains(normQuery)
        }
    }

    /**
     * Extrae palabras clave directamente del texto bíblico activo (comenzando por el primer
     * pasaje resuelto, p. ej. Hebreos 4:12 -> "palabra", "viva", "eficaz", "espada", "alma",
     * "espíritu", "corazón", y completando con palabras del resto de textos activos).
     */
    fun extractKeywordChips(
        resolvedEntries: List<ResolvedBibleCommentary>,
        maxChips: Int = 14
    ): List<String> {
        if (resolvedEntries.isEmpty()) return emptyList()
        val seenNormalized = LinkedHashSet<String>()
        val result = ArrayList<String>(maxChips)

        val preferredTokensOrder = listOf(
            "palabra", "viva", "eficaz", "espada", "alma", "espiritu", "corazon",
            "dios", "principio", "pastor", "lampara", "luz", "camino", "verdad",
            "vida", "amor", "gracia", "fe", "escritura", "cristo", "paz"
        )

        val firstVerseTokens = extractNormalizedTokenPairs(resolvedEntries.first().verseText)
        for (preferred in preferredTokensOrder) {
            val match = firstVerseTokens.firstOrNull { it.second == preferred }
            if (match != null && seenNormalized.add(match.second)) {
                result.add(match.first)
                if (result.size >= maxChips) return result
            }
        }

        for (resolved in resolvedEntries) {
            val tokens = extractNormalizedTokenPairs(resolved.verseText)
            for ((displayWord, normWord) in tokens) {
                if (normWord.length < 4 || normWord in stopwords) continue
                if (seenNormalized.add(normWord)) {
                    result.add(displayWord)
                    if (result.size >= maxChips) return result
                }
            }
        }
        return result
    }

    private fun extractNormalizedTokenPairs(text: String): List<Pair<String, String>> {
        if (text.isBlank()) return emptyList()
        return SearchTextUtils.extractWordMatches(text).mapNotNull { match ->
            val raw = match.value.lowercase()
            val norm = SearchTextUtils.normalizeSingleWord(raw)
            if (norm.length < 3) null else raw to norm
        }.toList()
    }
}
