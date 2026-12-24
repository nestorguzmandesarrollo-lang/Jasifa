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
    val sourceAuthor: String,
    val topics: List<String>,
    val contextualSummary: String,
    val phraseNotes: List<CommentaryPhraseNote>,
    val practicalApplication: String,
    val crossReferences: List<String>,
    val strongCodes: List<String>,
    val fallbackVerseText: String
) {
    val parsedCanonical: ParsedBibleReference? by lazy {
        BibleCatalog.parsePassageStart(reference)
    }

    val canonicalKey: String by lazy {
        val parsed = parsedCanonical
        if (parsed != null) {
            val start = parsed.verse ?: 1
            val end = parsed.endVerse ?: start
            if (end > start) "${parsed.book} ${parsed.chapter}:$start-$end"
            else "${parsed.book} ${parsed.chapter}:$start"
        } else {
            reference
        }
    }

    fun matchesCanonical(target: ParsedBibleReference): Boolean {
        val own = parsedCanonical ?: return false
        if (own.book != target.book || own.chapter != target.chapter) return false
        val targetVerse = target.verse ?: return true
        val targetEnd = target.endVerse ?: targetVerse
        val ownStart = own.verse ?: 1
        val ownEnd = own.endVerse ?: ownStart
        return ownStart <= targetEnd && targetStartOverlaps(ownEnd, targetVerse)
    }

    private fun targetStartOverlaps(ownEnd: Int, targetStart: Int): Boolean = ownEnd >= targetStart
}

data class ResolvedBibleCommentary(
    val entry: BibleCommentaryEntry,
    val versionCode: String,
    val verseText: String
)

data class CommentaryPassageGroup(
    val canonicalKey: String,
    val displayReference: String,
    val versionCode: String,
    val verseText: String,
    val sources: List<ResolvedBibleCommentary>
)

enum class CommentarySuggestionKind(val badgeLabel: String) {
    VERSE("Versículo"),
    TOPIC_WORD("Palabra / Tema")
}

data class CommentarySearchSuggestion(
    val id: String,
    val displayTitle: String,
    val subtitle: String,
    val kind: CommentarySuggestionKind,
    val queryValue: String,
    val canonicalRef: ParsedBibleReference? = null
)

object BibleCommentaryCatalog {

    val entries: List<BibleCommentaryEntry> = listOf(
        BibleCommentaryEntry(
            id = "hebreos_4_12",
            reference = "Hebreos 4:12",
            sectionTitle = "La Palabra viva que discierne el corazón",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Palabra de Dios", "Espada", "Corazón", "Discernimiento", "Fe"),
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
            practicalApplication = "Leer la Escritura no es un ejercicio puramente intelectual: debemos acercarnos con humildad permitiendo que Dios confronte nuestras motivaciones ocultas y fortalezca nuestra perseverancia frente a la incredulidad.",
            crossReferences = listOf("Efesios 6:17", "Isaías 55:11", "Salmos 139:23-24", "Jeremías 17:10"),
            strongCodes = listOf("G3056", "G2198", "G1756", "G3162", "G5590", "G4151", "G2588"),
            fallbackVerseText = "Porque la palabra de Dios es viva y eficaz, y más cortante que toda espada de dos filos; y penetra hasta partir el alma y el espíritu, las coyunturas y los tuétanos, y discierne los pensamientos y las intenciones del corazón."
        ),
        BibleCommentaryEntry(
            id = "hebreos_4_12_reformado",
            reference = "Hebreos 4:12",
            sectionTitle = "La Palabra penetrante frente al reposo prometido",
            sourceAuthor = "Tradición Reformada · M. Henry / Calvino",
            topics = listOf("Palabra de Dios", "Espada", "Pacto", "Fe"),
            contextualSummary = "En continuidad directa con el versículo 13 («todas las cosas están desnudas y abiertas a los ojos de aquel a quien tenemos que dar cuenta»), el pasaje advierte que nadie puede ocultar incredulidad bajo una profesión religiosa externa.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "viva y eficaz",
                    grammaticalAndLiterarySense = "Para los comentadores reformados, la eficacia de la Palabra radica en que Cristo mismo habla por medio de ella como Profeta y Juez del pacto.",
                    strongCode = "G2198"
                ),
                CommentaryPhraseNote(
                    phrase = "discierne los pensamientos",
                    grammaticalAndLiterarySense = "La Escritura actúa como bisturí sacerdotal que separa la fe genuina de la apariencia religiosa, preparando el corazón para acudir al Sumo Sacerdote compasivo del v. 14.",
                    strongCode = "G2588"
                )
            ),
            practicalApplication = "Antes de exponer la Biblia ante otros, permite que esa misma espada corte en tu propio corazón todo rastro de incredulidad y doble ánimo.",
            crossReferences = listOf("Hebreos 4:13", "Hebreos 4:14-16", "2 Timoteo 3:16"),
            strongCodes = listOf("G3056", "G2198", "G3162", "G2588"),
            fallbackVerseText = "Porque la palabra de Dios es viva y eficaz, y más cortante que toda espada de dos filos; y penetra hasta partir el alma y el espíritu, las coyunturas y los tuétanos, y discierne los pensamientos y las intenciones del corazón."
        ),
        BibleCommentaryEntry(
            id = "apocalipsis_3_20",
            reference = "Apocalipsis 3:20",
            sectionTitle = "Cristo a la puerta: llamado a la comunión íntima",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Comunión", "Pacto", "Arrepentimiento", "Iglesia", "Gracia"),
            contextualSummary = "Dirigido originalmente a la iglesia tibia y autosuficiente de Laodicea (Apocalipsis 3:14-22). Aunque la congregación presumía de riqueza espiritual y material, había dejado fuera al Señor mismo; sin embargo, Cristo responde no con rechazo inmediato sino llamando con paciencia.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "He aquí, yo estoy a la puerta y llamo",
                    grammaticalAndLiterarySense = "El perfecto griego héstēka («me hallo de pie y permanezco») unido al presente kroúō («estoy llamando continuamente») expresa cercanía insistente y paciente del Señor resucitado.",
                    strongCode = "G2424"
                ),
                CommentaryPhraseNote(
                    phrase = "cenaré con él, y él conmigo",
                    grammaticalAndLiterarySense = "El verbo deipnēsō alude al deipnon, la cena principal de la tarde que en el mundo antiguo sellaba amistad profunda, paz y hospitalidad bajo un mismo techo.",
                    strongCode = "G26"
                )
            ),
            practicalApplication = "La comunión con Cristo no se sustituye con actividad religiosa ni bienestar externo; requiere abrir diariamente la puerta de la obediencia y la escucha atenta de su voz.",
            crossReferences = listOf("Juan 14:23", "Lucas 12:36", "Apocalipsis 19:9", "Cantares 5:2"),
            strongCodes = listOf("G2424", "G26", "G5485"),
            fallbackVerseText = "He aquí, yo estoy a la puerta y llamo; si alguno oye mi voz y abre la puerta, entraré a él, y cenaré con él, y él conmigo."
        ),
        BibleCommentaryEntry(
            id = "apocalipsis_3_20_clasico",
            reference = "Apocalipsis 3:20",
            sectionTitle = "La cena mesiánica y la restauración eclesial",
            sourceAuthor = "Comentario Clásico · Jamieson / R. H. Charles",
            topics = listOf("Comunión", "Gracia", "Iglesia", "Esperanza"),
            contextualSummary = "La promesa individual («si alguno oye mi voz») muestra que incluso dentro de una iglesia enfriada espiritualmente, la gracia de Cristo apela a cada creyente personal y anticipa el banquete del Reino.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "si alguno oye mi voz",
                    grammaticalAndLiterarySense = "El llamado combina el golpe externo en la puerta (las pruebas y exhortaciones del v. 19) con la voz personal del Pastor que despierta al discípulo.",
                    strongCode = "G3056"
                ),
                CommentaryPhraseNote(
                    phrase = "y él conmigo",
                    grammaticalAndLiterarySense = "La reciprocidad («yo con él, y él conmigo») señala tanto la comunión presente por el Espíritu como el anticipo del banquete nupcial del Cordero.",
                    strongCode = "G26"
                )
            ),
            practicalApplication = "Cuando la vida espiritual se vuelve tibia o rutinaria, la disciplina amorosa de Cristo tiene siempre como meta restaurar la intimidad contigo, no alejarte.",
            crossReferences = listOf("Apocalipsis 3:19", "Apocalipsis 3:21", "Lucas 24:29-30"),
            strongCodes = listOf("G2424", "G3056", "G26"),
            fallbackVerseText = "He aquí, yo estoy a la puerta y llamo; si alguno oye mi voz y abre la puerta, entraré a él, y cenaré con él, y él conmigo."
        ),
        BibleCommentaryEntry(
            id = "1_corintios_13_4_7",
            reference = "1 Corintios 13:4-7",
            sectionTitle = "El carácter paciente y perseverante del amor ágape",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Amor", "Gracia", "Paciencia", "Verdad"),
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
                ),
                CommentaryPhraseNote(
                    phrase = "Todo lo sufre, todo lo cree, todo lo espera, todo lo soporta",
                    grammaticalAndLiterarySense = "La cuádruple anáfora con pánta («todas las cosas») muestra un amor que cubre con discreción (stégō), confía sin cinismo y resiste con firmeza bajo prueba.",
                    strongCode = "G4102"
                )
            ),
            practicalApplication = "Evalúa tu servicio y tus palabras según estos verbos: el amor bíblico no se mide por intensidad emocional sino por paciencia concreta, humildad y fidelidad sostenida.",
            crossReferences = listOf("1 Corintios 13:1-3", "Romanos 12:9-10", "Colosenses 3:14", "1 Juan 4:8"),
            strongCodes = listOf("G26", "G5485", "G4151", "G4102"),
            fallbackVerseText = "El amor es sufrido, es benigno; el amor no tiene envidia, el amor no es jactancioso, no se envanece;"
        ),
        BibleCommentaryEntry(
            id = "1_corintios_13_4_7_pastoral",
            reference = "1 Corintios 13:4-7",
            sectionTitle = "El retrato moral de Cristo vivido en comunidad",
            sourceAuthor = "Comentario Pastoral · Crisóstomo / Hendriksen",
            topics = listOf("Amor", "Iglesia", "Humildad"),
            contextualSummary = "Los padres antiguos observaron que los quince rasgos de este pasaje retratan el carácter mismo de Jesucristo; donde los corintios se dividían por prestigio, Pablo presenta la madurez espiritual en clave relacional.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "no busca lo suyo",
                    grammaticalAndLiterarySense = "Desarma el individualismo espiritual: el don recibido del Espíritu no es propiedad privada para lucimiento sino herramienta para el bien común.",
                    strongCode = "G26"
                ),
                CommentaryPhraseNote(
                    phrase = "se goza de la verdad",
                    grammaticalAndLiterarySense = "El verdadero ágape nunca celebra la caída del adversario; se alegra siempre en unión con la verdad (alētheia) y la integridad.",
                    strongCode = "G225"
                )
            ),
            practicalApplication = "Pon tu propio nombre en lugar de «el amor» al orar estos versículos para descubrir qué área relacional necesita hoy la gracia transformadora de Cristo.",
            crossReferences = listOf("Filipenses 2:3-5", "Gálatas 5:22-23", "1 Pedro 4:8"),
            strongCodes = listOf("G26", "G225", "G5485"),
            fallbackVerseText = "El amor es sufrido, es benigno; el amor no tiene envidia, el amor no es jactancioso, no se envanece;"
        ),
        BibleCommentaryEntry(
            id = "efesios_2_8_9",
            reference = "Efesios 2:8-9",
            sectionTitle = "Salvación por gracia mediante la fe, no por obras",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Gracia", "Fe", "Salvación", "Pacto"),
            contextualSummary = "Culmina la contrastación entre la muerte espiritual anterior (vv. 1-3) y la resurrección espiritual en Cristo (vv. 4-7), estableciendo que toda la salvación procede de la misericordia gratuita de Dios para excluir la jactancia humana.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "Porque por gracia sois salvos",
                    grammaticalAndLiterarySense = "El participio perfecto perifrástico este sesōsménoi indica una salvación consumada cuyos efectos permanecen vigentes, fundada exclusivamente en cháris («gracia», favor inmerecido).",
                    strongCode = "G5485"
                ),
                CommentaryPhraseNote(
                    phrase = "por medio de la fe",
                    grammaticalAndLiterarySense = "La preposición diá («a través de») presenta la fe (pístis) como el instrumento receptor, nunca como una obra meritoria que compra la salvación.",
                    strongCode = "G4102"
                )
            ),
            practicalApplication = "Descansa en la obra completa de Cristo sin intentar ganar el favor de Dios por méritos propios, y responde con las buenas obras preparadas de antemano (v. 10).",
            crossReferences = listOf("Efesios 2:10", "Romanos 3:24", "Tito 3:5", "Gálatas 2:16"),
            strongCodes = listOf("G5485", "G4102", "G4991"),
            fallbackVerseText = "Porque por gracia sois salvos por medio de la fe; y esto no de vosotros, pues es don de Dios; no por obras, para que nadie se gloríe."
        ),
        BibleCommentaryEntry(
            id = "efesios_2_8_9_reformado",
            reference = "Efesios 2:8-9",
            sectionTitle = "La gratuidad absoluta del don salvífico",
            sourceAuthor = "Tradición Reformada · Calvino / Hodge",
            topics = listOf("Gracia", "Fe", "Salvación"),
            contextualSummary = "El versículo subraya la soberanía de la gracia divina desde el origen hasta la consumación: el entero conjunto de la salvación por la fe es «don de Dios» para que toda gloria pertenezca únicamente al Señor.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "pues es don de Dios",
                    grammaticalAndLiterarySense = "El demostrativo neutro toûto abarca el hecho entero de ser salvos por gracia mediante la fe, cerrando toda puerta al orgullo religioso.",
                    strongCode = "G5485"
                )
            ),
            practicalApplication = "La seguridad cristiana no brota de la perfección de tu fe, sino de la fidelidad y gracia inagotable del Cristo a quien la fe abraza.",
            crossReferences = listOf("Romanos 4:4-5", "Filipenses 1:29", "2 Timoteo 1:9"),
            strongCodes = listOf("G5485", "G4102"),
            fallbackVerseText = "Porque por gracia sois salvos por medio de la fe; y esto no de vosotros, pues es don de Dios; no por obras, para que nadie se gloríe."
        ),
        BibleCommentaryEntry(
            id = "genesis_1_1",
            reference = "Génesis 1:1",
            sectionTitle = "El origen soberano de toda la creación",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Creación", "Dios", "Principio", "Soberanía"),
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
            practicalApplication = "Reconocer al Creador como dueño y diseñador de toda realidad fundamenta la adoración, el propósito de la vida humana y la confianza en que Dios gobierna la historia.",
            crossReferences = listOf("Juan 1:1-3", "Colosenses 1:16", "Hebreos 11:3", "Salmos 33:6"),
            strongCodes = listOf("H7225", "H430"),
            fallbackVerseText = "En el principio creó Dios los cielos y la tierra."
        ),
        BibleCommentaryEntry(
            id = "salmos_23_1",
            reference = "Salmos 23:1",
            sectionTitle = "El Señor como Pastor suficiente del pacto",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Pacto", "Provisión", "Confianza", "Pastor"),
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
            practicalApplication = "Sustituye la ansiedad por escasez o futuro incierto cultivando dependencia diaria del Buen Pastor que guía y restaura el alma.",
            crossReferences = listOf("Juan 10:11", "Ezequiel 34:11-12", "Salmos 84:11", "1 Pedro 5:4"),
            strongCodes = listOf("H3068", "H2617", "H7965"),
            fallbackVerseText = "Jehová es mi pastor; nada me faltará."
        ),
        BibleCommentaryEntry(
            id = "salmos_119_105",
            reference = "Salmos 119:105",
            sectionTitle = "La Escritura como lámpara en la oscuridad",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Palabra de Dios", "Escritura", "Luz", "Guía"),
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
            practicalApplication = "No esperes conocer todo el mapa futuro antes de obedecer hoy: la Palabra ilumina con claridad el paso inmediato que debes dar.",
            crossReferences = listOf("Proverbios 6:23", "2 Pedro 1:19", "Juan 8:12"),
            strongCodes = listOf("H1697", "H216", "H8451"),
            fallbackVerseText = "Lámpara es a mis pies tu palabra, y lumbrera a mi camino."
        ),
        BibleCommentaryEntry(
            id = "josue_1_8",
            reference = "Josué 1:8",
            sectionTitle = "Meditación bíblica y obediencia valiente",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Palabra de Dios", "Escritura", "Obediencia", "Pacto"),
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
            practicalApplication = "Vincula siempre la lectura diaria de la Escritura con una obediencia práctica concreta en tu familia, trabajo o ministerio.",
            crossReferences = listOf("Salmos 1:2-3", "Deuteronomio 17:18-19", "Santiago 1:22-25"),
            strongCodes = listOf("H8451", "H1697", "H3068"),
            fallbackVerseText = "Nunca se apartará de tu boca este libro de la ley, sino que de día y de noche meditarás en él, para que guardes y hagas conforme a todo lo que en él está escrito; porque entonces harás prosperar tu camino, y todo te saldrá bien."
        ),
        BibleCommentaryEntry(
            id = "proverbios_3_5",
            reference = "Proverbios 3:5",
            sectionTitle = "Confianza plena frente a la autosuficiencia",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Fe", "Confianza", "Sabiduría", "Corazón"),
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
            practicalApplication = "Ante decisiones complejas, somete tus cálculos y temores en oración antes de actuar por mera autosuficiencia.",
            crossReferences = listOf("Proverbios 3:6", "Salmos 37:5", "Jeremías 17:7"),
            strongCodes = listOf("H3068", "H3820", "H539"),
            fallbackVerseText = "Fíate de Jehová de todo tu corazón, y no te apoyes en tu propia prudencia."
        ),
        BibleCommentaryEntry(
            id = "jeremias_29_11",
            reference = "Jeremías 29:11",
            sectionTitle = "Fidelidad del pacto en medio del exilio",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Pacto", "Esperanza", "Paz", "Providencia"),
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
            practicalApplication = "Aun en temporadas largas de espera o disciplina, Dios mantiene intactos sus propósitos de pacto y llama a buscar su rostro con todo el corazón (vv. 12-13).",
            crossReferences = listOf("Jeremías 29:12-13", "Romanos 8:28", "Lamentaciones 3:22-26"),
            strongCodes = listOf("H3068", "H7965", "H1285"),
            fallbackVerseText = "Porque yo sé los pensamientos que tengo acerca de vosotros, dice Jehová, pensamientos de paz, y no de mal, para daros el fin que esperáis."
        ),
        BibleCommentaryEntry(
            id = "juan_1_1",
            reference = "Juan 1:1",
            sectionTitle = "El Verbo eterno que es Dios",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Cristología", "Palabra de Dios", "Verbo", "Creación"),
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
            practicalApplication = "Conocer a Jesucristo es conocer personalmente al Dios eterno: su Palabra encarnada es la revelación máxima del Padre.",
            crossReferences = listOf("Génesis 1:1", "Juan 1:14", "Colosenses 1:15-17", "Hebreos 1:2-3"),
            strongCodes = listOf("G3056", "G2316", "H7225"),
            fallbackVerseText = "En el principio era el Verbo, y el Verbo era con Dios, y el Verbo era Dios."
        ),
        BibleCommentaryEntry(
            id = "juan_3_16",
            reference = "Juan 3:16",
            sectionTitle = "El amor salvador del Padre en el Hijo",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Amor", "Fe", "Gracia", "Salvación"),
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
            practicalApplication = "La fe cristiana no consiste en admirar una idea moral sino en confiar personalmente en el Hijo entregado por el Padre.",
            crossReferences = listOf("Romanos 5:8", "1 Juan 4:9-10", "Números 21:8-9", "Juan 3:14-15"),
            strongCodes = listOf("G26", "G2316", "G4102", "G4991"),
            fallbackVerseText = "Porque de tal manera amó Dios al mundo, que ha dado a su Hijo unigénito, para que todo aquel que en él cree, no se pierda, mas tenga vida eterna."
        ),
        BibleCommentaryEntry(
            id = "juan_3_16_expositivo",
            reference = "Juan 3:16",
            sectionTitle = "El evangelio en miniatura: iniciativa, don y promesa",
            sourceAuthor = "Comentario Expositivo · A. T. Robertson / Spurgeon",
            topics = listOf("Amor", "Fe", "Salvación", "Gracia"),
            contextualSummary = "El versículo sintetiza el movimiento entero de la redención: parte del corazón del Padre («amó»), se expresa en el don supremo («ha dado»), llama a una respuesta («cree») y culmina en vida eterna.",
            phraseNotes = listOf(
                CommentaryPhraseNote(
                    phrase = "ha dado a su Hijo unigénito",
                    grammaticalAndLiterarySense = "El aoristo édōken («entregó») apunta a la encarnación y entrega sacrificial en la cruz en paralelismo con el sacrificio de Isaac (Génesis 22).",
                    strongCode = "G26"
                ),
                CommentaryPhraseNote(
                    phrase = "mas tenga vida eterna",
                    grammaticalAndLiterarySense = "El verbo en presente échei muestra que la vida eterna no es solo futura tras la muerte, sino comunión con Dios disfrutada desde ahora.",
                    strongCode = "G4991"
                )
            ),
            practicalApplication = "Recuerda que la iniciativa siempre es de Dios: su amor nos buscó primero antes de que pudiéramos amarle.",
            crossReferences = listOf("Juan 5:24", "Génesis 22:2", "Efesios 2:4-5"),
            strongCodes = listOf("G26", "G4102", "G4991"),
            fallbackVerseText = "Porque de tal manera amó Dios al mundo, que ha dado a su Hijo unigénito, para que todo aquel que en él cree, no se pierda, mas tenga vida eterna."
        ),
        BibleCommentaryEntry(
            id = "juan_14_6",
            reference = "Juan 14:6",
            sectionTitle = "Cristo: el único camino, verdad y vida",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Verdad", "Salvación", "Cristología", "Fe"),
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
            practicalApplication = "Cuando busques dirección o sentido, no separes la verdad de la persona de Cristo: caminar con Él es ya estar en el camino al Padre.",
            crossReferences = listOf("Hechos 4:12", "1 Timoteo 2:5", "Hebreos 10:19-20"),
            strongCodes = listOf("G2424", "G225", "G2198"),
            fallbackVerseText = "Jesús le dijo: Yo soy el camino, y la verdad, y la vida; nadie viene al Padre, sino por mí."
        ),
        BibleCommentaryEntry(
            id = "romanos_8_28",
            reference = "Romanos 8:28",
            sectionTitle = "La providencia soberana en el sufrimiento",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Providencia", "Amor", "Esperanza", "Pacto"),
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
            practicalApplication = "El «bien» prometido es nuestra transformación a la imagen de Cristo; aun las dificultades pueden moldear ese carácter bajo la mano de Dios.",
            crossReferences = listOf("Romanos 8:29", "Génesis 50:20", "2 Corintios 4:17"),
            strongCodes = listOf("G26", "G2316", "G4151"),
            fallbackVerseText = "Y sabemos que a los que aman a Dios, todas las cosas les ayudan a bien, esto es, a los que conforme a su propósito son llamados."
        ),
        BibleCommentaryEntry(
            id = "efesios_6_17",
            reference = "Efesios 6:17",
            sectionTitle = "La armadura espiritual y la espada del Espíritu",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Espada", "Palabra de Dios", "Espíritu", "Salvación"),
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
            practicalApplication = "Memoriza promesas y mandatos concretos de la Escritura para responder con la Palabra en momentos de tentación o temor, siguiendo el ejemplo de Jesús en el desierto.",
            crossReferences = listOf("Hebreos 4:12", "Mateo 4:4", "Isaías 59:17", "1 Tesalonicenses 5:8"),
            strongCodes = listOf("G4991", "G3162", "G4151", "G3056"),
            fallbackVerseText = "Y tomad el yelmo de la salvación, y la espada del Espíritu, que es la palabra de Dios;"
        ),
        BibleCommentaryEntry(
            id = "2_timoteo_3_16",
            reference = "2 Timoteo 3:16",
            sectionTitle = "Inspiración divina y suficiencia de la Escritura",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Escritura", "Palabra de Dios", "Verdad", "Espíritu"),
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
            practicalApplication = "Toda enseñanza espiritual debe evaluarse bajo la autoridad de la Escritura y buscar no solo información sino corrección de carácter.",
            crossReferences = listOf("2 Pedro 1:20-21", "Salmos 19:7-11", "Hebreos 4:12"),
            strongCodes = listOf("G2316", "G4151", "G225", "G3056"),
            fallbackVerseText = "Toda la Escritura es inspirada por Dios, y útil para enseñar, para redargüir, para corregir, para instruir en justicia,"
        ),
        BibleCommentaryEntry(
            id = "hebreos_11_1",
            reference = "Hebreos 11:1",
            sectionTitle = "Naturaleza bíblica de la fe perseverante",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Fe", "Esperanza", "Verdad", "Pacto"),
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
            practicalApplication = "Cultiva la fe recordando las promesas pasadas ya cumplidas por Dios en Cristo; así resistirás firme cuando las circunstancias visibles parezcan contrarias.",
            crossReferences = listOf("Romanos 8:24-25", "2 Corintios 5:7", "Santiago 2:17"),
            strongCodes = listOf("G4102", "G225"),
            fallbackVerseText = "Es, pues, la fe la certeza de lo que se espera, la convicción de lo que no se ve."
        ),
        BibleCommentaryEntry(
            id = "filipenses_4_13",
            reference = "Filipenses 4:13",
            sectionTitle = "Contentamiento fortalecido en Cristo",
            sourceAuthor = "Exégesis JASIFÁ · Histórico-Gramatical",
            topics = listOf("Gracia", "Fortaleza", "Fe", "Cristología"),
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
            practicalApplication = "Pide a Cristo contentamiento y fidelidad tanto en días de abundancia como en temporadas de limitación.",
            crossReferences = listOf("Filipenses 4:11-12", "2 Corintios 12:9", "Juan 15:5"),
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
        "sois", "tenga", "sean", "mas", "cuyos", "cuya", "nunca", "entonces",
        "conforme", "este", "esos", "esas", "algo", "nada", "bien", "eres"
    )

    private val indexedCommentaryBlobs: Map<String, String> by lazy {
        entries.associate { entry ->
            val blob = SearchTextUtils.normalizeForSearch(
                buildString {
                    append(entry.reference).append(' ')
                    append(entry.canonicalKey).append(' ')
                    append(entry.sectionTitle).append(' ')
                    append(entry.sourceAuthor).append(' ')
                    entry.topics.forEach { append(it).append(' ') }
                    append(entry.contextualSummary).append(' ')
                    append(entry.practicalApplication).append(' ')
                    entry.crossReferences.forEach { append(it).append(' ') }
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

    private val curatedTopicSummaries: List<Pair<String, String>> by lazy {
        val counts = linkedMapOf<String, Int>()
        entries.forEach { entry ->
            entry.topics.forEach { topic ->
                counts[topic] = (counts[topic] ?: 0) + 1
            }
        }
        counts.entries
            .sortedByDescending { it.value }
            .map { (topic, count) ->
                topic to "$count comentario(s) temáticos"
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
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return resolvedEntries

        val parsedRef = BibleCatalog.parseReference(trimmed)
        if (parsedRef != null) {
            val canonicalMatches = resolvedEntries.filter { it.entry.matchesCanonical(parsedRef) }
            if (canonicalMatches.isNotEmpty()) {
                return canonicalMatches
            }
        }

        val normQuery = SearchTextUtils.normalizeForSearch(trimmed)
        if (normQuery.isEmpty()) return resolvedEntries

        return resolvedEntries.filter { resolved ->
            val normVerse = SearchTextUtils.normalizeForSearch(resolved.verseText)
            val commentaryBlob = indexedCommentaryBlobs[resolved.entry.id].orEmpty()
            normVerse.contains(normQuery) || commentaryBlob.contains(normQuery)
        }
    }

    fun groupByCanonicalPassage(
        resolvedEntries: List<ResolvedBibleCommentary>
    ): List<CommentaryPassageGroup> {
        val grouped = LinkedHashMap<String, MutableList<ResolvedBibleCommentary>>()
        resolvedEntries.forEach { item ->
            grouped.getOrPut(item.entry.canonicalKey) { mutableListOf() }.add(item)
        }
        return grouped.entries.map { (canonicalKey, items) ->
            val primary = items.first()
            CommentaryPassageGroup(
                canonicalKey = canonicalKey,
                displayReference = primary.entry.reference,
                versionCode = primary.versionCode,
                verseText = primary.verseText,
                sources = items
            )
        }
    }

    fun buildSmartSuggestions(
        resolvedEntries: List<ResolvedBibleCommentary>,
        rawQuery: String,
        limit: Int = 8
    ): List<CommentarySearchSuggestion> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty() || limit <= 0) return emptyList()

        val suggestions = ArrayList<CommentarySearchSuggestion>(limit)
        val seenIds = HashSet<String>()

        // 1. Detectar referencia exacta o parcial (ej. "heb 4 12", "Apoc 3.20", "1 Cor 13:4-7", "apoc")
        val parsedRef = BibleCatalog.parseReference(trimmed)
        if (parsedRef != null) {
            val matchingCommentaries = resolvedEntries.filter { it.entry.matchesCanonical(parsedRef) }
            val refLabel = formatCanonicalReference(parsedRef)
            val subtitle = if (matchingCommentaries.isNotEmpty()) {
                val primary = matchingCommentaries.first().entry
                val sourceHint = if (matchingCommentaries.size > 1) {
                    " · ${matchingCommentaries.size} fuentes disponibles"
                } else {
                    " · ${primary.sourceAuthor}"
                }
                "${primary.sectionTitle}$sourceHint"
            } else {
                "Abrir análisis contextual y raíces Strong del versículo"
            }
            val id = "verse_${refLabel}"
            if (seenIds.add(id)) {
                suggestions.add(
                    CommentarySearchSuggestion(
                        id = id,
                        displayTitle = refLabel,
                        subtitle = subtitle,
                        kind = CommentarySuggestionKind.VERSE,
                        queryValue = refLabel,
                        canonicalRef = parsedRef
                    )
                )
            }
        } else {
            val bookRefSuggestions = BibleCatalog.suggestReferences(trimmed, limit = 4)
            bookRefSuggestions.forEach { refStr ->
                val parsed = BibleCatalog.parsePassageStart(refStr)
                val matched = if (parsed != null) {
                    resolvedEntries.filter { it.entry.matchesCanonical(parsed) }
                } else {
                    emptyList()
                }
                val subtitle = if (matched.isNotEmpty()) {
                    val primary = matched.first().entry
                    if (matched.size > 1) {
                        "${primary.sectionTitle} · ${matched.size} fuentes"
                    } else {
                        primary.sectionTitle
                    }
                } else {
                    "Consultar texto bíblico y referencias"
                }
                val id = "verse_$refStr"
                if (seenIds.add(id)) {
                    suggestions.add(
                        CommentarySearchSuggestion(
                            id = id,
                            displayTitle = refStr,
                            subtitle = subtitle,
                            kind = CommentarySuggestionKind.VERSE,
                            queryValue = refStr,
                            canonicalRef = parsed
                        )
                    )
                }
            }
        }

        // 2. Detectar coincidencias por Palabra / Tema
        val normQuery = SearchTextUtils.normalizeForSearch(trimmed)
        if (normQuery.isNotEmpty()) {
            curatedTopicSummaries.forEach { (topic, sub) ->
                if (suggestions.size >= limit) return@forEach
                val normTopic = SearchTextUtils.normalizeForSearch(topic)
                if (normTopic.contains(normQuery)) {
                    val id = "topic_$normTopic"
                    if (seenIds.add(id)) {
                        suggestions.add(
                            CommentarySearchSuggestion(
                                id = id,
                                displayTitle = topic,
                                subtitle = sub,
                                kind = CommentarySuggestionKind.TOPIC_WORD,
                                queryValue = topic
                            )
                        )
                    }
                }
            }

            val keywordChips = extractKeywordChips(resolvedEntries, maxChips = 20)
            keywordChips.forEach { kw ->
                if (suggestions.size >= limit) return@forEach
                val normKw = SearchTextUtils.normalizeForSearch(kw)
                if (normKw.contains(normQuery)) {
                    val count = filter(resolvedEntries, kw)
                        .distinctBy { it.entry.canonicalKey }
                        .size
                    val id = "topic_$normKw"
                    if (seenIds.add(id)) {
                        suggestions.add(
                            CommentarySearchSuggestion(
                                id = id,
                                displayTitle = kw.replaceFirstChar { it.uppercaseChar() },
                                subtitle = "$count pasaje(s) con «$kw» en texto o comentario",
                                kind = CommentarySuggestionKind.TOPIC_WORD,
                                queryValue = kw
                            )
                        )
                    }
                }
            }

            // Si el usuario escribió una palabra libre que coincide dentro de comentarios aunque no sea tópico listado
            if (parsedRef == null && suggestions.none { it.kind == CommentarySuggestionKind.TOPIC_WORD }) {
                val matchingCount = filter(resolvedEntries, trimmed)
                    .distinctBy { it.entry.canonicalKey }
                    .size
                if (matchingCount > 0) {
                    val id = "topic_free_$normQuery"
                    if (seenIds.add(id)) {
                        suggestions.add(
                            CommentarySearchSuggestion(
                                id = id,
                                displayTitle = trimmed,
                                subtitle = "$matchingCount pasaje(s) comentados relacionados",
                                kind = CommentarySuggestionKind.TOPIC_WORD,
                                queryValue = trimmed
                            )
                        )
                    }
                }
            }
        }

        return suggestions.take(limit)
    }

    /**
     * Si el usuario busca una referencia válida que aún no tiene entrada curada en el catálogo,
     * construye una ficha de estudio real respaldada por el texto activo, StrongLexicon y CrossReferencesCatalog.
     */
    fun buildDynamicReferenceFallback(
        parsedRef: ParsedBibleReference,
        previewState: ActiveBiblePreviewState
    ): ResolvedBibleCommentary? {
        val targetVerse = parsedRef.verse ?: 1
        val refStr = formatCanonicalReference(parsedRef)
        val preview = previewState.lookupVersePreview("${parsedRef.book} ${parsedRef.chapter}:$targetVerse")
            ?: return null
        val (versionCode, verseText) = preview

        val strongCodes = BibleCatalog.strongCodesFor(parsedRef.book, parsedRef.chapter, targetVerse)
        val phraseNotes = strongCodes.mapNotNull { code ->
            val strongEntry = StrongLexicon.entries.firstOrNull { it.code == code } ?: return@mapNotNull null
            CommentaryPhraseNote(
                phrase = "${strongEntry.originalWord} (${strongEntry.transliteration})",
                grammaticalAndLiterarySense = strongEntry.definition,
                strongCode = strongEntry.code
            )
        }.ifEmpty {
            listOf(
                CommentaryPhraseNote(
                    phrase = refStr,
                    grammaticalAndLiterarySense = "Lectura en contexto dentro de ${parsedRef.book} capítulo ${parsedRef.chapter}. Observa los versículos anteriores y posteriores para precisar la intención del autor."
                )
            )
        }

        val matchingCrossRefs = CrossReferencesCatalog.defaultEntries
            .filter { entry ->
                entry.allRefs.any { ref ->
                    val p = BibleCatalog.parsePassageStart(ref)
                    p?.book == parsedRef.book && p.chapter == parsedRef.chapter
                }
            }
            .flatMap { it.allRefs }
            .filterNot { it.equals(refStr, ignoreCase = true) }
            .distinct()
            .take(4)

        val spec = BibleCatalog.bookSpec(parsedRef.book)
        val testamentLabel = spec?.testament?.label ?: "Escritura"

        val dynamicEntry = BibleCommentaryEntry(
            id = "dynamic_${parsedRef.book}_${parsedRef.chapter}_$targetVerse",
            reference = refStr,
            sectionTitle = "Estudio contextual de $refStr",
            sourceAuthor = "Análisis Textual JASIFÁ · $versionCode",
            topics = listOf(parsedRef.book, testamentLabel),
            contextualSummary = "$refStr pertenece a ${parsedRef.book} ($testamentLabel, ${spec?.chapterCount ?: 1} capítulos). Este resumen reúne el texto activo ($versionCode), las raíces Strong asociadas y las armonías vinculadas en tu estudio.",
            phraseNotes = phraseNotes,
            practicalApplication = "Lee $refStr junto con el párrafo completo en la pestaña Biblia y compara distintas traducciones para captar matices gramaticales.",
            crossReferences = matchingCrossRefs,
            strongCodes = strongCodes,
            fallbackVerseText = verseText
        )
        return ResolvedBibleCommentary(
            entry = dynamicEntry,
            versionCode = versionCode,
            verseText = verseText
        )
    }

    fun formatCanonicalReference(parsed: ParsedBibleReference): String {
        val v = parsed.verse
        val end = parsed.endVerse
        return when {
            v == null -> "${parsed.book} ${parsed.chapter}"
            end != null && end > v -> "${parsed.book} ${parsed.chapter}:$v-$end"
            else -> "${parsed.book} ${parsed.chapter}:$v"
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
            "gracia", "fe", "pacto", "amor", "dios", "principio", "pastor",
            "lampara", "luz", "camino", "verdad", "vida", "escritura", "cristo", "paz"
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
