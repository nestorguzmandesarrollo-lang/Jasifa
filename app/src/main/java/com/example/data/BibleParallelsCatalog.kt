package com.example.data

enum class ParallelRelationType(val label: String) {
    DIRECT_PARALLEL("Paralelo directo"),
    QUOTATION("Cita"),
    RELATED_THEME("Tema afín")
}

data class ParallelVerseSuggestion(
    val reference: String,
    val previewText: String,
    val versionCode: String,
    val hasRegisteredParallels: Boolean
)

data class ParallelPassageItem(
    val reference: String,
    val book: String,
    val chapter: Int,
    val verse: Int,
    val relationType: ParallelRelationType,
    val verseText: String,
    val versionCode: String,
    val isFallbackTranslation: Boolean
)

data class ParallelsLookupResult(
    val selectedReference: String,
    val selectedBook: String,
    val selectedChapter: Int,
    val selectedVerse: Int,
    val selectedVerseText: String,
    val selectedVersionCode: String,
    val isSelectedFallback: Boolean,
    val parallels: List<ParallelPassageItem>,
    val hasInvalidFormat: Boolean = false
)

private data class ParallelEdgeSpec(
    val targetRef: String,
    val relationType: ParallelRelationType
)

private data class ParallelGroupSpec(
    val relationType: ParallelRelationType,
    val refs: List<String>
)

object BibleParallelsCatalog {

    val quickExampleReferences: List<String> = listOf(
        "Mateo 28:19",
        "Hebreos 4:12",
        "Salmos 23:1",
        "Juan 3:16"
    )

    private val curatedGroups: List<ParallelGroupSpec> = listOf(
        // Gran Comisión y testimonio apostólico
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 28:19", "Marcos 16:15", "Lucas 24:47", "Hechos 1:8")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Mateo 28:19", "Mateo 28:20", "Josué 1:9", "Juan 20:21")
        ),

        // Palabra de Dios viva y cortante
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf(
                "Hebreos 4:12",
                "Efesios 6:17",
                "Isaías 49:2",
                "Isaías 55:11",
                "Jeremías 23:29",
                "Apocalipsis 1:16",
                "2 Timoteo 3:16",
                "Salmos 119:105"
            )
        ),

        // Amor de Dios, redención y salvación
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf(
                "Juan 3:16",
                "Juan 3:17",
                "Romanos 5:8",
                "1 Juan 4:9",
                "1 Juan 4:10",
                "Efesios 2:8",
                "Juan 14:6",
                "Hechos 4:12"
            )
        ),

        // El Buen Pastor
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf(
                "Salmos 23:1",
                "Juan 10:11",
                "Juan 10:14",
                "Ezequiel 34:11",
                "Isaías 40:11",
                "Salmos 100:3",
                "1 Pedro 5:4"
            )
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Salmos 23:4", "Isaías 43:2", "Salmos 91:1", "Mateo 28:20")
        ),

        // Creación y el Verbo eterno
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Génesis 1:1", "Juan 1:1", "1 Juan 1:1")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf(
                "Génesis 1:1",
                "Génesis 1:3",
                "Juan 1:3",
                "Colosenses 1:16",
                "Hebreos 11:3",
                "Salmos 33:6",
                "2 Corintios 4:6"
            )
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Juan 1:1", "Juan 1:14", "Colosenses 1:17", "Apocalipsis 19:13")
        ),

        // Evangelios sinópticos y armonía evangélica
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 3:16", "Marcos 1:10", "Lucas 3:22", "Juan 1:32")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 5:3", "Lucas 6:20")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 5:4", "Lucas 6:21")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 5:6", "Lucas 6:21")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Mateo 5:14", "Juan 8:12", "Filipenses 2:15", "Isaías 60:1")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 6:33", "Lucas 12:31")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 7:7", "Lucas 11:9", "Jeremías 29:13")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 14:19", "Marcos 6:41", "Lucas 9:16", "Juan 6:11")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 17:2", "Marcos 9:2", "Lucas 9:29")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 21:9", "Marcos 11:9", "Lucas 19:38", "Juan 12:13")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Mateo 26:26", "Marcos 14:22", "Lucas 22:19", "1 Corintios 11:24")
        ),

        // Ley, amor y mandamientos (Éxodo / Deuteronomio / Levítico / Evangelios)
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Éxodo 20:1", "Deuteronomio 5:6")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("Éxodo 20:3", "Deuteronomio 5:7")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Levítico 19:18", "Mateo 22:39", "Marcos 12:31", "Romanos 13:9", "Gálatas 5:14", "Santiago 2:8")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Deuteronomio 6:5", "Mateo 22:37", "Marcos 12:30", "Lucas 10:27")
        ),

        // Citas mesiánicas y AT en el NT
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Isaías 53:4", "Mateo 8:17")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Isaías 53:5", "1 Pedro 2:24")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Isaías 53:5", "Romanos 4:25", "2 Corintios 5:21", "Isaías 53:6")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Salmos 118:22", "Mateo 21:42", "Marcos 12:10", "Lucas 20:17", "Hechos 4:11", "1 Pedro 2:7")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Salmos 110:4", "Hebreos 5:6", "Hebreos 7:17", "Hebreos 7:21")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Jeremías 31:31", "Hebreos 8:8", "Hebreos 10:16", "Lucas 22:20")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Joel 2:28", "Hechos 2:17")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Joel 2:32", "Hechos 2:21", "Romanos 10:13")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Habacuc 2:4", "Romanos 1:17", "Gálatas 3:11", "Hebreos 10:38")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Génesis 15:6", "Romanos 4:3", "Gálatas 3:6", "Santiago 2:23")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.QUOTATION,
            refs = listOf("Isaías 25:8", "Apocalipsis 21:4", "Apocalipsis 7:17", "1 Corintios 15:54")
        ),

        // Vida cristiana, oración, fe, fortaleza y consuelo
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Josué 1:8", "Salmos 1:2", "Salmos 119:11", "Colosenses 3:16")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Salmos 1:1", "Salmos 1:2", "Jeremías 17:7", "Salmos 119:1")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Salmos 91:1", "Salmos 121:7", "Proverbios 18:10", "Isaías 26:3")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Proverbios 3:5", "Proverbios 3:6", "Salmos 37:5", "Jeremías 17:7", "Santiago 1:5")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Isaías 40:31", "Salmos 27:14", "Filipenses 4:13", "2 Corintios 12:9")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Jeremías 29:11", "Romanos 8:28", "Salmos 138:8", "Proverbios 19:21")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Mateo 11:28", "Jeremías 6:16", "Salmos 55:22", "1 Pedro 5:7")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Romanos 3:23", "Romanos 6:23", "Eclesiastés 7:20", "1 Juan 1:8")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("1 Corintios 13:4", "1 Corintios 13:13", "Colosenses 3:14", "1 Juan 4:8", "Romanos 12:9")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("2 Corintios 5:17", "Gálatas 2:20", "Romanos 6:4", "Efesios 4:24")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Filipenses 4:6", "Filipenses 4:7", "Juan 14:27", "1 Pedro 5:7")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Filipenses 4:13", "Efesios 6:10", "Colosenses 1:11", "2 Timoteo 4:17")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Hebreos 11:1", "2 Corintios 5:7", "Romanos 8:24", "Hebreos 11:6")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("1 Juan 1:9", "Salmos 32:5", "Proverbios 28:13", "Hechos 3:19")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.RELATED_THEME,
            refs = listOf("Apocalipsis 3:20", "Juan 14:23", "Cantares 5:2", "Mateo 7:7")
        ),

        // Reyes y Crónicas
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("2 Samuel 6:1", "1 Crónicas 13:1", "1 Crónicas 15:1")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("2 Samuel 7:12", "1 Crónicas 17:11", "Salmos 89:3")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("1 Reyes 8:22", "2 Crónicas 6:12")
        ),
        ParallelGroupSpec(
            relationType = ParallelRelationType.DIRECT_PARALLEL,
            refs = listOf("2 Reyes 19:15", "Isaías 37:15", "2 Crónicas 32:20")
        )
    )

    private val curatedAdjacencyMap: Map<String, List<ParallelEdgeSpec>> by lazy {
        buildAdjacencyMap(emptyList())
    }

    private fun canonicalVerseKey(book: String, chapter: Int, verse: Int): String =
        "$book $chapter:$verse"

    private fun parseSingleCanonicalRef(rawRef: String): ParsedBibleReference? {
        val parsed = BibleCatalog.parsePassageStart(rawRef)
            ?: BibleCatalog.parseReference(rawRef)
            ?: return null
        val canonicalBook = BibleCatalog.normalizeBookName(parsed.book) ?: return null
        val spec = BibleCatalog.bookSpec(canonicalBook) ?: return null
        val safeChapter = parsed.chapter.coerceIn(1, spec.chapterCount)
        val maxV = BibleCatalog.verseCount(canonicalBook, safeChapter)
        val safeVerse = (parsed.verse ?: 1).coerceIn(1, maxV)
        val safeEndVerse = parsed.endVerse?.coerceIn(safeVerse, maxV)
        return ParsedBibleReference(
            book = canonicalBook,
            chapter = safeChapter,
            verse = safeVerse,
            endVerse = safeEndVerse
        )
    }

    private fun expandRefToKeys(rawRef: String, maxExpansion: Int = 6): List<String> {
        val parsed = parseSingleCanonicalRef(rawRef) ?: return emptyList()
        val start = parsed.verse ?: 1
        val end = parsed.endVerse ?: start
        if (end <= start) {
            return listOf(canonicalVerseKey(parsed.book, parsed.chapter, start))
        }
        val cappedEnd = (start + maxExpansion - 1).coerceAtMost(end)
        return (start..cappedEnd).map { v -> canonicalVerseKey(parsed.book, parsed.chapter, v) }
    }

    private fun buildAdjacencyMap(
        crossRefEntries: List<CrossReferenceHarmonyEntry>
    ): Map<String, List<ParallelEdgeSpec>> {
        val graph = linkedMapOf<String, LinkedHashMap<String, ParallelRelationType>>()

        fun addEdge(fromKey: String, toKey: String, relation: ParallelRelationType) {
            if (fromKey == toKey) return
            val map = graph.getOrPut(fromKey) { linkedMapOf() }
            val existing = map[toKey]
            if (existing == null || relation.ordinal < existing.ordinal) {
                map[toKey] = relation
            }
        }

        curatedGroups.forEach { group ->
            val keys = group.refs.mapNotNull { ref ->
                parseSingleCanonicalRef(ref)?.let { canonicalVerseKey(it.book, it.chapter, it.verse ?: 1) }
            }.distinct()
            for (i in keys.indices) {
                for (j in keys.indices) {
                    if (i != j) {
                        addEdge(keys[i], keys[j], group.relationType)
                    }
                }
            }
        }

        crossRefEntries.forEach { entry ->
            val relation = when (entry.category) {
                CrossReferenceCategory.ARMONIA_EVANGELIOS,
                CrossReferenceCategory.REYES_Y_CRONICAS -> ParallelRelationType.DIRECT_PARALLEL
                CrossReferenceCategory.AT_EN_EL_NT -> ParallelRelationType.QUOTATION
                CrossReferenceCategory.REFERENCIAS_CRUZADAS -> ParallelRelationType.RELATED_THEME
            }
            val baseKeys = expandRefToKeys(entry.baseRef)
            val parallelStartKeys = entry.parallelRefs.mapNotNull { ref ->
                parseSingleCanonicalRef(ref)?.let { canonicalVerseKey(it.book, it.chapter, it.verse ?: 1) }
            }
            val allPrimaryNodes = (baseKeys + parallelStartKeys).distinct()

            baseKeys.forEach { bKey ->
                parallelStartKeys.forEach { pKey ->
                    addEdge(bKey, pKey, relation)
                    addEdge(pKey, bKey, relation)
                }
            }

            // Enlaces cruzados entre los paralelos hermanos de la misma armonía
            for (i in parallelStartKeys.indices) {
                for (j in parallelStartKeys.indices) {
                    if (i != j) {
                        addEdge(parallelStartKeys[i], parallelStartKeys[j], relation)
                    }
                }
            }

            // Enlaces cuando el rango en parallelRefs es corto (ej. Juan 1:1-5)
            entry.parallelRefs.forEach { pRef ->
                val expandedP = expandRefToKeys(pRef)
                expandedP.drop(1).forEach { extraKey ->
                    allPrimaryNodes.firstOrNull()?.let { anchor ->
                        addEdge(extraKey, anchor, relation)
                    }
                }
            }
        }

        return graph.mapValues { (_, targetMap) ->
            targetMap.entries
                .sortedWith(
                    compareBy<Map.Entry<String, ParallelRelationType>> { it.value.ordinal }
                        .thenBy { entry ->
                            val parsed = parseSingleCanonicalRef(entry.key)
                            BibleCatalog.canonicalIndex(parsed?.book ?: "")
                        }
                )
                .map { (targetRef, relation) -> ParallelEdgeSpec(targetRef, relation) }
        }
    }

    fun hasRegisteredParallels(
        canonicalRef: String,
        crossRefEntries: List<CrossReferenceHarmonyEntry> = CrossReferencesCatalog.defaultEntries
    ): Boolean {
        val graph = if (crossRefEntries.isEmpty()) curatedAdjacencyMap else buildAdjacencyMap(crossRefEntries)
        return !graph[canonicalRef].isNullOrEmpty()
    }

    fun suggestVerseMatches(
        rawQuery: String,
        preferredVersionCode: String,
        indexedMaps: Map<String, BibleBookTextMap>,
        crossRefEntries: List<CrossReferenceHarmonyEntry> = CrossReferencesCatalog.defaultEntries
    ): List<ParallelVerseSuggestion> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return emptyList()

        val graph = if (crossRefEntries.isEmpty()) curatedAdjacencyMap else buildAdjacencyMap(crossRefEntries)
        val candidates = linkedSetOf<String>()

        val parsed = BibleCatalog.parseReference(trimmed)
        if (parsed != null) {
            val spec = BibleCatalog.bookSpec(parsed.book)
            if (spec != null) {
                val safeChapter = parsed.chapter.coerceIn(1, spec.chapterCount)
                val maxV = BibleCatalog.verseCount(spec.name, safeChapter)
                if (parsed.verse != null) {
                    val safeV = parsed.verse.coerceIn(1, maxV)
                    candidates.add(canonicalVerseKey(spec.name, safeChapter, safeV))
                    // Agregar otros versículos con paralelos del mismo capítulo
                    graph.keys
                        .filter { it.startsWith("${spec.name} $safeChapter:") }
                        .forEach { candidates.add(it) }
                } else {
                    // Usuario escribió libro y capítulo (ej. "Sal 23", "Jn 3", "Mat 28")
                    graph.keys
                        .filter { it.startsWith("${spec.name} $safeChapter:") }
                        .forEach { candidates.add(it) }
                    for (v in 1..maxV.coerceAtMost(8)) {
                        candidates.add(canonicalVerseKey(spec.name, safeChapter, v))
                    }
                }
            }
        } else {
            val normQuery = SearchTextUtils.normalizeForSearch(trimmed)
            // Coincidencias por nombre de libro o abreviatura
            val matchingBooks = BibleCatalog.allBooks.filter { spec ->
                val normName = SearchTextUtils.normalizeForSearch(spec.name)
                normName.startsWith(normQuery) ||
                    normName.contains(normQuery) ||
                    spec.abbreviations.any { abbr ->
                        val normAbbr = SearchTextUtils.normalizeForSearch(abbr)
                        normAbbr == normQuery || normAbbr.startsWith(normQuery)
                    }
            }
            matchingBooks.take(4).forEach { spec ->
                graph.keys
                    .filter { key -> key.startsWith("${spec.name} ") }
                    .take(4)
                    .forEach { candidates.add(it) }
                if (candidates.size < 8) {
                    candidates.add(canonicalVerseKey(spec.name, 1, 1))
                }
            }

            // Sugerencias generales del catálogo (soporta abreviaturas)
            BibleCatalog.suggestReferences(trimmed).forEach { refStr ->
                parseSingleCanonicalRef(refStr)?.let { ref ->
                    candidates.add(canonicalVerseKey(ref.book, ref.chapter, ref.verse ?: 1))
                }
            }

            // Si aún hay pocos resultados y la consulta tiene >= 3 letras, buscar dentro de los versículos indexados con paralelos
            if (candidates.size < 6 && normQuery.length >= 3) {
                graph.keys.forEach { refKey ->
                    if (candidates.size >= 8) return@forEach
                    val refParsed = parseSingleCanonicalRef(refKey) ?: return@forEach
                    val lookup = lookupBestVerseText(
                        indexedMaps = indexedMaps,
                        preferredVersionCode = preferredVersionCode,
                        book = refParsed.book,
                        chapter = refParsed.chapter,
                        verse = refParsed.verse ?: 1
                    )
                    val textNorm = lookup?.second?.let { SearchTextUtils.normalizeForSearch(it) }.orEmpty()
                    if (textNorm.contains(normQuery)) {
                        candidates.add(refKey)
                    }
                }
            }
        }

        return candidates.take(8).mapNotNull { refKey ->
            val refParsed = parseSingleCanonicalRef(refKey) ?: return@mapNotNull null
            val vNum = refParsed.verse ?: 1
            val lookup = lookupBestVerseText(
                indexedMaps = indexedMaps,
                preferredVersionCode = preferredVersionCode,
                book = refParsed.book,
                chapter = refParsed.chapter,
                verse = vNum
            )
            val previewRaw = lookup?.second.orEmpty()
            val preview = when {
                previewRaw.isBlank() -> "Toca para consultar paralelos"
                previewRaw.length <= 82 -> previewRaw
                else -> previewRaw.take(80).trimEnd() + "…"
            }
            ParallelVerseSuggestion(
                reference = refKey,
                previewText = preview,
                versionCode = lookup?.first ?: preferredVersionCode,
                hasRegisteredParallels = !graph[refKey].isNullOrEmpty()
            )
        }
    }

    fun buildParallelsLookup(
        referenceInput: String,
        preferredVersionCode: String,
        indexedMaps: Map<String, BibleBookTextMap>,
        crossRefEntries: List<CrossReferenceHarmonyEntry> = CrossReferencesCatalog.defaultEntries
    ): ParallelsLookupResult {
        val parsed = BibleCatalog.parsePassageStart(referenceInput)
            ?: BibleCatalog.parseReference(referenceInput)
        if (parsed == null) {
            return ParallelsLookupResult(
                selectedReference = referenceInput.trim(),
                selectedBook = "",
                selectedChapter = 0,
                selectedVerse = 0,
                selectedVerseText = "",
                selectedVersionCode = preferredVersionCode,
                isSelectedFallback = false,
                parallels = emptyList(),
                hasInvalidFormat = true
            )
        }

        val canonicalBook = BibleCatalog.normalizeBookName(parsed.book)
        val spec = canonicalBook?.let { BibleCatalog.bookSpec(it) }
        if (canonicalBook == null || spec == null) {
            return ParallelsLookupResult(
                selectedReference = referenceInput.trim(),
                selectedBook = "",
                selectedChapter = 0,
                selectedVerse = 0,
                selectedVerseText = "",
                selectedVersionCode = preferredVersionCode,
                isSelectedFallback = false,
                parallels = emptyList(),
                hasInvalidFormat = true
            )
        }

        val safeChapter = parsed.chapter
        val maxV = if (safeChapter in 1..spec.chapterCount) {
            BibleCatalog.verseCount(canonicalBook, safeChapter)
        } else {
            0
        }
        val requestedVerse = parsed.verse ?: 1
        if (safeChapter !in 1..spec.chapterCount || requestedVerse !in 1..maxV) {
            return ParallelsLookupResult(
                selectedReference = referenceInput.trim(),
                selectedBook = canonicalBook,
                selectedChapter = safeChapter,
                selectedVerse = requestedVerse,
                selectedVerseText = "",
                selectedVersionCode = preferredVersionCode,
                isSelectedFallback = false,
                parallels = emptyList(),
                hasInvalidFormat = true
            )
        }

        val selectedKey = canonicalVerseKey(canonicalBook, safeChapter, requestedVerse)
        val selectedLookup = lookupBestVerseText(
            indexedMaps = indexedMaps,
            preferredVersionCode = preferredVersionCode,
            book = canonicalBook,
            chapter = safeChapter,
            verse = requestedVerse
        )
        val selectedVersionUsed = selectedLookup?.first ?: preferredVersionCode
        val selectedText = selectedLookup?.second
            ?: "Texto completo disponible en lectura bíblica para $selectedKey."

        val graph = if (crossRefEntries.isEmpty()) curatedAdjacencyMap else buildAdjacencyMap(crossRefEntries)
        val edgeSpecs = graph[selectedKey].orEmpty()

        val parallelItems = edgeSpecs.mapNotNull { edge ->
            val targetParsed = parseSingleCanonicalRef(edge.targetRef) ?: return@mapNotNull null
            val targetVerse = targetParsed.verse ?: 1
            val lookup = lookupBestVerseText(
                indexedMaps = indexedMaps,
                preferredVersionCode = preferredVersionCode,
                book = targetParsed.book,
                chapter = targetParsed.chapter,
                verse = targetVerse
            )
            val versionUsed = lookup?.first ?: preferredVersionCode
            val text = lookup?.second
                ?: "Consulta este pasaje en el lector bíblico (${edge.targetRef})."
            ParallelPassageItem(
                reference = edge.targetRef,
                book = targetParsed.book,
                chapter = targetParsed.chapter,
                verse = targetVerse,
                relationType = edge.relationType,
                verseText = text,
                versionCode = versionUsed,
                isFallbackTranslation = versionUsed != preferredVersionCode
            )
        }

        return ParallelsLookupResult(
            selectedReference = selectedKey,
            selectedBook = canonicalBook,
            selectedChapter = safeChapter,
            selectedVerse = requestedVerse,
            selectedVerseText = selectedText,
            selectedVersionCode = selectedVersionUsed,
            isSelectedFallback = selectedVersionUsed != preferredVersionCode,
            parallels = parallelItems,
            hasInvalidFormat = false
        )
    }

    fun lookupBestVerseText(
        indexedMaps: Map<String, BibleBookTextMap>,
        preferredVersionCode: String,
        book: String,
        chapter: Int,
        verse: Int
    ): Pair<String, String>? {
        lookupExact(indexedMaps, preferredVersionCode, book, chapter, verse)?.let {
            return preferredVersionCode to it
        }
        if (preferredVersionCode != "RVR1960") {
            lookupExact(indexedMaps, "RVR1960", book, chapter, verse)?.let {
                return "RVR1960" to it
            }
        }
        if (preferredVersionCode != BibleJsonRepository.FALLBACK_CODE) {
            lookupExact(indexedMaps, BibleJsonRepository.FALLBACK_CODE, book, chapter, verse)?.let {
                return BibleJsonRepository.FALLBACK_CODE to it
            }
        }
        indexedMaps.forEach { (code, map) ->
            map[book]?.get(chapter)?.get(verse)?.trim()?.takeIf { it.isNotEmpty() }?.let {
                return code to it
            }
        }
        return null
    }

    private fun lookupExact(
        indexedMaps: Map<String, BibleBookTextMap>,
        versionCode: String,
        book: String,
        chapter: Int,
        verse: Int
    ): String? {
        val map = indexedMaps[versionCode] ?: return null
        val canonical = BibleCatalog.normalizeBookName(book) ?: book
        val chapters = map[canonical]
            ?: map[book]
            ?: map.entries.firstOrNull { (k, _) -> BibleCatalog.normalizeBookName(k) == canonical }?.value
        return chapters?.get(chapter)?.get(verse)?.trim()?.takeIf { it.isNotEmpty() }
    }
}
