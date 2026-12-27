package com.example.data

import com.example.ui.ActiveBiblePreviewState

data class ExtractCrossRefItem(
    val reference: String,
    val versionCode: String,
    val previewText: String,
    val themeNote: String
)

data class ExtractCustomItem(
    val title: String,
    val periodTag: String,
    val summary: String,
    val historicalDetail: String,
    val interpretiveRelevance: String
)

data class ExtractPhraseBreakdown(
    val phrase: String,
    val explanation: String,
    val strongCode: String? = null
)

data class BibleExtractAnalysis(
    val book: String,
    val chapter: Int,
    val verse: Int,
    val referenceLabel: String,
    val activeVersionCode: String,
    val activeVerseText: String,
    val comparisons: List<ComparedVerseTranslation>,
    val differingNormalizedWords: Set<String>,
    val historicalEra: String,
    val politicalSocialSituation: String,
    val spiritualSituation: String,
    val momentInBook: String,
    val periodCulturalSummary: String,
    val customsItems: List<ExtractCustomItem>,
    val traditionalAuthor: String,
    val authorshipDebate: String?,
    val placeAndDate: String,
    val authorPurpose: String,
    val centralIdea: String,
    val phraseBreakdowns: List<ExtractPhraseBreakdown>,
    val immediateParagraphSense: String,
    val strongCodes: List<String>,
    val crossReferences: List<ExtractCrossRefItem>
)

data class ExtractChapterVerseItem(
    val verseNumber: Int,
    val previewText: String?
)

data class ExtractBrowserUiState(
    val isExpanded: Boolean = false,
    val step: ExtractBrowserStep = ExtractBrowserStep.BOOKS,
    val testamentFilter: Testament? = null,
    val bookFilterQuery: String = "",
    val selectedBook: String? = null,
    val selectedChapter: Int? = null,
    val selectedVerse: Int? = null,
    val showVersePreviews: Boolean = true,
    val chapterVerses: List<ExtractChapterVerseItem> = emptyList()
)

object BibleExtractCatalog {

    val quickExampleReferences: List<String> = listOf(
        "Hebreos 4:12",
        "Salmos 23:1",
        "Juan 3:16",
        "Romanos 8:28",
        "Efesios 2:8",
        "Apocalipsis 3:20",
        "Génesis 1:1"
    )

    fun suggestReferences(query: String): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val parsed = BibleCatalog.parseReference(trimmed)
        val suggestions = BibleCatalog.suggestReferences(trimmed)
        val exactFormatted = parsed?.let { ref ->
            val v = ref.verse ?: 1
            val maxV = BibleCatalog.verseCount(ref.book, ref.chapter)
            "${ref.book} ${ref.chapter}:${v.coerceIn(1, maxV)}"
        }
        return buildList {
            if (exactFormatted != null) add(exactFormatted)
            suggestions.forEach { s ->
                if (none { it.equals(s, ignoreCase = true) }) add(s)
            }
        }.take(8)
    }

    fun filterBooks(
        testamentFilter: Testament?,
        bookFilterQuery: String
    ): List<BibleBookSpec> {
        val normQuery = SearchTextUtils.normalizeForSearch(bookFilterQuery.trim())
        return BibleCatalog.allBooks.filter { spec ->
            val matchesTestament = testamentFilter == null || spec.testament == testamentFilter
            if (!matchesTestament) return@filter false
            if (normQuery.isEmpty()) return@filter true
            val normName = SearchTextUtils.normalizeForSearch(spec.name)
            normName.contains(normQuery) || spec.abbreviations.any { abbr ->
                SearchTextUtils.normalizeForSearch(abbr).contains(normQuery)
            }
        }
    }

    fun buildChapterVerseItems(
        book: String,
        chapter: Int,
        preferredVersionCode: String,
        indexedMaps: Map<String, BibleBookTextMap>
    ): List<ExtractChapterVerseItem> {
        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: book
        val maxChapters = BibleCatalog.bookSpec(canonicalBook)?.chapterCount ?: 1
        val safeChapter = chapter.coerceIn(1, maxChapters)
        val canonicalCount = BibleCatalog.verseCount(canonicalBook, safeChapter)
        val loadedMax = indexedMaps.values.maxOfOrNull { bookMap ->
            (bookMap[canonicalBook]?.get(safeChapter) ?: bookMap[book]?.get(safeChapter))
                ?.keys
                ?.maxOrNull()
                ?: 0
        } ?: 0
        val totalVerses = maxOf(canonicalCount, loadedMax, 1)
        return (1..totalVerses).map { verseNum ->
            val preview = lookupBestVerseText(
                indexedMaps = indexedMaps,
                preferredVersionCode = preferredVersionCode,
                book = canonicalBook,
                chapter = safeChapter,
                verse = verseNum
            )?.second
            ExtractChapterVerseItem(
                verseNumber = verseNum,
                previewText = preview
            )
        }
    }

    fun buildAnalysis(
        targetRef: ParsedBibleReference,
        preferredVersionCode: String,
        availableVersions: List<BibleVersionOption>,
        indexedMaps: Map<String, BibleBookTextMap>,
        loadingChapterKeys: Set<String>,
        crossRefEntries: List<CrossReferenceHarmonyEntry> = CrossReferencesCatalog.defaultEntries
    ): BibleExtractAnalysis {
        val canonicalBook = BibleCatalog.normalizeBookName(targetRef.book) ?: targetRef.book
        val maxChapters = BibleCatalog.bookSpec(canonicalBook)?.chapterCount ?: 1
        val chapter = targetRef.chapter.coerceIn(1, maxChapters)
        val maxVerses = BibleCatalog.verseCount(canonicalBook, chapter)
        val verse = (targetRef.verse ?: 1).coerceIn(1, maxVerses)
        val referenceLabel = "$canonicalBook $chapter:$verse"

        val normalizedTarget = ParsedBibleReference(canonicalBook, chapter, verse)
        val meta = BibleExtractBookMeta.forBook(canonicalBook)

        // 1. Comparación entre todas las traducciones disponibles
        val comparisons = availableVersions.map { option ->
            val text = lookupExactVerse(indexedMaps, option.code, canonicalBook, chapter, verse)
            val syncKey = "${option.code}|$canonicalBook|$chapter"
            val isLoading = text == null && syncKey in loadingChapterKeys
            ComparedVerseTranslation(
                version = option,
                text = text,
                isMissingLocalFile = text == null && !isLoading,
                isLoading = isLoading
            )
        }

        val loadedComparisons = comparisons.filter { !it.text.isNullOrBlank() }
        val activeTranslation = loadedComparisons.firstOrNull { it.version.code == preferredVersionCode }
            ?: loadedComparisons.firstOrNull { it.version.code == BibleJsonRepository.FALLBACK_CODE }
            ?: loadedComparisons.firstOrNull()

        val activeVersionCode = activeTranslation?.version?.code ?: preferredVersionCode
        val activeVerseText = activeTranslation?.text
            ?: "Texto local en sincronización para $referenceLabel."

        val differingWords = VerseComparisonHelper.computeDifferingNormalizedWords(
            loadedComparisons.mapNotNull { it.text }
        )

        // 2. Comentario canónico coincidente (si existe en el catálogo enriquecido)
        val commentaryMatches = BibleCommentaryCatalog.entries.filter {
            it.matchesCanonical(normalizedTarget)
        }
        val primaryCommentary = commentaryMatches.firstOrNull()

        // 3. Contexto Histórico enriquecido por capítulo/libro
        val chapterMomentNote = buildMomentInBook(
            canonicalBook = canonicalBook,
            chapter = chapter,
            verse = verse,
            maxChapters = maxChapters,
            meta = meta,
            primaryCommentary = primaryCommentary
        )

        // 4. Usos y Costumbres relevantes para el versículo o su época
        val customsItems = resolveRelevantCustoms(
            canonicalBook = canonicalBook,
            chapter = chapter,
            verse = verse,
            verseText = activeVerseText,
            meta = meta
        )

        // 5. Extracción del versículo (idea central, frases clave, párrafo inmediato)
        val strongCodes = buildStrongCodes(canonicalBook, chapter, verse, activeVerseText, commentaryMatches)
        val centralIdea = primaryCommentary?.sectionTitle?.let { title ->
            "$title — ${firstSentence(primaryCommentary.contextualSummary)}"
        } ?: buildDynamicCentralIdea(canonicalBook, chapter, verse, activeVerseText, meta)

        val phraseBreakdowns = buildPhraseBreakdowns(
            verseText = activeVerseText,
            commentaryMatches = commentaryMatches,
            strongCodes = strongCodes
        )

        val immediateParagraphSense = buildImmediateParagraphSense(
            canonicalBook = canonicalBook,
            chapter = chapter,
            verse = verse,
            activeVersionCode = activeVersionCode,
            indexedMaps = indexedMaps,
            primaryCommentary = primaryCommentary,
            meta = meta
        )

        // 6. Referencias Cruzadas con texto breve y navegación directa
        val crossReferences = buildCrossReferences(
            canonicalBook = canonicalBook,
            chapter = chapter,
            verse = verse,
            referenceLabel = referenceLabel,
            activeVersionCode = activeVersionCode,
            activeVerseText = activeVerseText,
            indexedMaps = indexedMaps,
            crossRefEntries = crossRefEntries,
            commentaryMatches = commentaryMatches,
            meta = meta
        )

        return BibleExtractAnalysis(
            book = canonicalBook,
            chapter = chapter,
            verse = verse,
            referenceLabel = referenceLabel,
            activeVersionCode = activeVersionCode,
            activeVerseText = activeVerseText,
            comparisons = comparisons,
            differingNormalizedWords = differingWords,
            historicalEra = meta.historicalEra,
            politicalSocialSituation = meta.politicalSocialContext,
            spiritualSituation = meta.spiritualContext,
            momentInBook = chapterMomentNote,
            periodCulturalSummary = meta.culturalBackdrop,
            customsItems = customsItems,
            traditionalAuthor = meta.traditionalAuthor,
            authorshipDebate = meta.authorshipDebate,
            placeAndDate = meta.placeAndDate,
            authorPurpose = meta.authorPurpose,
            centralIdea = centralIdea,
            phraseBreakdowns = phraseBreakdowns,
            immediateParagraphSense = immediateParagraphSense,
            strongCodes = strongCodes,
            crossReferences = crossReferences
        )
    }

    fun formatSectionForCopy(analysis: BibleExtractAnalysis, cardId: ExtractCardId): String = buildString {
        appendLine("${analysis.referenceLabel} (${analysis.activeVersionCode}) · ${cardId.title.uppercase()}")
        appendLine("«${analysis.activeVerseText}»")
        appendLine()
        when (cardId) {
            ExtractCardId.COMPARAR -> {
                val loaded = analysis.comparisons.filter { !it.text.isNullOrBlank() }
                if (loaded.isEmpty()) {
                    appendLine("Sin traducciones locales disponibles todavía.")
                } else {
                    loaded.forEach { item ->
                        appendLine("[${item.version.code}] ${item.text}")
                    }
                }
            }
            ExtractCardId.CONTEXTO_HISTORICO -> {
                appendLine("Época aproximada: ${analysis.historicalEra}")
                appendLine("Situación política y social: ${analysis.politicalSocialSituation}")
                appendLine("Situación espiritual: ${analysis.spiritualSituation}")
                appendLine("Momento en el libro: ${analysis.momentInBook}")
            }
            ExtractCardId.USOS_COSTUMBRES -> {
                appendLine("Panorama cultural: ${analysis.periodCulturalSummary}")
                analysis.customsItems.forEach { item ->
                    appendLine("- ${item.title}: ${item.summary}")
                    appendLine("  Sentido bíblico: ${item.interpretiveRelevance}")
                }
            }
            ExtractCardId.QUIEN_LO_ESCRIBIO -> {
                appendLine("Autor tradicional: ${analysis.traditionalAuthor}")
                analysis.authorshipDebate?.let { appendLine("Posturas académicas: $it") }
                appendLine("Lugar y fecha aproximada: ${analysis.placeAndDate}")
                appendLine("Propósito del autor: ${analysis.authorPurpose}")
            }
            ExtractCardId.EXTRACCION_VERSICULO -> {
                appendLine("Idea central: ${analysis.centralIdea}")
                appendLine("Desglose por frases:")
                analysis.phraseBreakdowns.forEach { phrase ->
                    val strongTag = phrase.strongCode?.let { " [$it]" }.orEmpty()
                    appendLine("- «${phrase.phrase}»$strongTag: ${phrase.explanation}")
                }
                appendLine("Sentido en el párrafo inmediato: ${analysis.immediateParagraphSense}")
            }
            ExtractCardId.REFERENCIA_BIBLICA -> {
                analysis.crossReferences.forEach { item ->
                    appendLine("- ${item.reference} (${item.versionCode}): «${item.previewText}»")
                }
            }
        }
    }.trim()

    private fun lookupExactVerse(
        indexedMaps: Map<String, BibleBookTextMap>,
        versionCode: String,
        book: String,
        chapter: Int,
        verse: Int
    ): String? {
        val map = indexedMaps[versionCode] ?: return null
        return (map[book]?.get(chapter)?.get(verse))
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun lookupBestVerseText(
        indexedMaps: Map<String, BibleBookTextMap>,
        preferredVersionCode: String,
        book: String,
        chapter: Int,
        verse: Int
    ): Pair<String, String>? {
        lookupExactVerse(indexedMaps, preferredVersionCode, book, chapter, verse)?.let {
            return preferredVersionCode to it
        }
        lookupExactVerse(indexedMaps, "RVR1960", book, chapter, verse)?.let {
            return "RVR1960" to it
        }
        lookupExactVerse(indexedMaps, BibleJsonRepository.FALLBACK_CODE, book, chapter, verse)?.let {
            return BibleJsonRepository.FALLBACK_CODE to it
        }
        indexedMaps.forEach { (code, map) ->
            map[book]?.get(chapter)?.get(verse)?.trim()?.takeIf { it.isNotEmpty() }?.let {
                return code to it
            }
        }
        return null
    }

    private fun buildMomentInBook(
        canonicalBook: String,
        chapter: Int,
        verse: Int,
        maxChapters: Int,
        meta: BookExtractMetadata,
        primaryCommentary: BibleCommentaryEntry?
    ): String {
        val stageLabel = when {
            maxChapters <= 1 -> "En esta obra breve de un solo capítulo"
            chapter <= (maxChapters / 3).coerceAtLeast(1) -> "En la sección inicial del libro (capítulo $chapter de $maxChapters)"
            chapter <= ((maxChapters * 2) / 3).coerceAtLeast(2) -> "En el desarrollo central del libro (capítulo $chapter de $maxChapters)"
            else -> "En la etapa culminante del libro (capítulo $chapter de $maxChapters)"
        }
        return if (primaryCommentary != null) {
            "$stageLabel ($canonicalBook $chapter:$verse): ${primaryCommentary.contextualSummary}"
        } else {
            "$stageLabel ($canonicalBook $chapter:$verse): ${meta.bookNarrativeSummary}"
        }
    }

    private fun resolveRelevantCustoms(
        canonicalBook: String,
        chapter: Int,
        verse: Int,
        verseText: String,
        meta: BookExtractMetadata
    ): List<ExtractCustomItem> {
        val target = ParsedBibleReference(canonicalBook, chapter, verse)
        val normVerse = SearchTextUtils.normalizeForSearch(verseText)
        val normBook = SearchTextUtils.normalizeForSearch(canonicalBook)
        val spec = BibleCatalog.bookSpec(canonicalBook)

        val scored = BibleCustomsCatalog.entries.mapNotNull { entry ->
            var score = 0
            val exactRefMatch = entry.bibleRefs.any { refStr ->
                val parsed = BibleCatalog.parsePassageStart(refStr) ?: return@any false
                if (parsed.book != canonicalBook) return@any false
                if (parsed.chapter == chapter) {
                    val start = parsed.verse ?: 1
                    val end = parsed.endVerse ?: start
                    if (verse in start..end) return@any true
                    score += 30
                    false
                } else {
                    score += 12
                    false
                }
            }
            if (exactRefMatch) score += 100

            val entryNorm = SearchTextUtils.normalizeForSearch(
                "${entry.title} ${entry.summary} ${entry.historicalCulturalContext} ${entry.interpretiveRelevance}"
            )
            if (entryNorm.contains(normBook)) score += 20

            val verseWords = SearchTextUtils.splitNormalizedTerms(normVerse).filter { it.length >= 4 }
            val hits = verseWords.count { w -> entryNorm.contains(w) }
            score += hits * 10

            // Filtrar por periodo AT / NT cuando no hay coincidencia directa
            if (spec?.testament == Testament.OT && entry.periodTag == "NT") score -= 15
            if (spec?.testament == Testament.NT && entry.periodTag == "AT") score -= 10

            if (score > 0) score to entry else null
        }.sortedByDescending { it.first }
            .map { (_, entry) ->
                ExtractCustomItem(
                    title = entry.title,
                    periodTag = entry.periodTag,
                    summary = entry.summary,
                    historicalDetail = entry.historicalCulturalContext,
                    interpretiveRelevance = entry.interpretiveRelevance
                )
            }
            .take(3)

        if (scored.isNotEmpty()) return scored

        return listOf(
            ExtractCustomItem(
                title = "Costumbres de la época en $canonicalBook",
                periodTag = if (spec?.testament == Testament.NT) "NT" else "AT",
                summary = meta.culturalBackdrop,
                historicalDetail = meta.politicalSocialContext,
                interpretiveRelevance = "Comprender el entorno cotidiano y litúrgico de $canonicalBook $chapter:$verse evita lecturas anacrónicas y aclara el alcance original del texto."
            )
        )
    }

    private fun buildStrongCodes(
        book: String,
        chapter: Int,
        verse: Int,
        verseText: String,
        commentaryMatches: List<BibleCommentaryEntry>
    ): List<String> {
        val fromCatalog = BibleCatalog.strongCodesFor(book, chapter, verse)
        val fromCommentary = commentaryMatches.flatMap { it.strongCodes }
        val combined = (fromCatalog + fromCommentary).distinct()
        if (combined.isNotEmpty()) return combined

        val spec = BibleCatalog.bookSpec(book)
        val expectedLang = if (spec?.testament == Testament.NT) StrongLanguage.GREEK else StrongLanguage.HEBREW
        val normVerse = SearchTextUtils.toPaddedPlainWords(verseText)

        return StrongLexicon.entries
            .filter { it.language == expectedLang }
            .filter { entry ->
                val defWords = SearchTextUtils.splitNormalizedTerms(
                    "${entry.definition} ${entry.usageExample}"
                ).filter { it.length >= 4 }.take(4)
                defWords.any { w -> normVerse.contains(" $w ") }
            }
            .map { it.code }
            .distinct()
            .take(5)
    }

    private fun buildDynamicCentralIdea(
        book: String,
        chapter: Int,
        verse: Int,
        verseText: String,
        meta: BookExtractMetadata
    ): String {
        val cleanText = verseText.trim()
        return "$book $chapter:$verse expresa una verdad central acorde al propósito del libro (${meta.authorPurpose.replaceFirstChar { it.lowercase() }}) " +
            "al declarar: «${cleanText.take(150)}${if (cleanText.length > 150) "…" else ""}»."
    }

    private fun buildPhraseBreakdowns(
        verseText: String,
        commentaryMatches: List<BibleCommentaryEntry>,
        strongCodes: List<String>
    ): List<ExtractPhraseBreakdown> {
        val curatedNotes = commentaryMatches.firstOrNull()?.phraseNotes.orEmpty()
        if (curatedNotes.isNotEmpty()) {
            return curatedNotes.map { note ->
                ExtractPhraseBreakdown(
                    phrase = note.phrase,
                    explanation = note.grammaticalAndLiterarySense,
                    strongCode = note.strongCode
                )
            }
        }

        val clauses = verseText
            .split(Regex("[;:.!?]+"))
            .flatMap { part ->
                val trimmed = part.trim()
                if (trimmed.length > 75 && trimmed.contains(",")) {
                    trimmed.split(",").map { it.trim() }
                } else {
                    listOf(trimmed)
                }
            }
            .filter { it.length >= 4 }
            .take(5)

        val lexiconByCode = StrongLexicon.entries.associateBy { it.code }
        if (clauses.isEmpty()) {
            return listOf(
                ExtractPhraseBreakdown(
                    phrase = verseText.trim(),
                    explanation = "Cláusula unitaria del versículo que comunica de manera directa la acción o declaración principal del pasaje.",
                    strongCode = strongCodes.firstOrNull()
                )
            )
        }

        return clauses.mapIndexed { idx, clause ->
            val matchedStrong = strongCodes.firstOrNull { code ->
                val strong = lexiconByCode[code] ?: return@firstOrNull false
                val normClause = SearchTextUtils.normalizeForSearch(clause)
                val terms = SearchTextUtils.splitNormalizedTerms(strong.definition).filter { it.length >= 4 }
                terms.any { normClause.contains(it) }
            } ?: strongCodes.getOrNull(idx)

            val strongInfo = matchedStrong?.let { lexiconByCode[it] }
            val roleLabel = when {
                idx == 0 -> "Apertura o premisa principal de la declaración"
                idx == clauses.lastIndex -> "Conclusión o consecuencia directa del enunciado"
                else -> "Desarrollo explicativo que precisa el sentido de la oración"
            }
            val extraStrong = if (strongInfo != null) {
                " Se vincula con la raíz ${strongInfo.language.label.lowercase()} «${strongInfo.transliteration}» (${strongInfo.code}): ${firstSentence(strongInfo.definition)}"
            } else {
                "."
            }
            ExtractPhraseBreakdown(
                phrase = clause,
                explanation = "$roleLabel.$extraStrong",
                strongCode = matchedStrong
            )
        }
    }

    private fun buildImmediateParagraphSense(
        canonicalBook: String,
        chapter: Int,
        verse: Int,
        activeVersionCode: String,
        indexedMaps: Map<String, BibleBookTextMap>,
        primaryCommentary: BibleCommentaryEntry?,
        meta: BookExtractMetadata
    ): String {
        val prevRef = if (verse > 1) ParsedBibleReference(canonicalBook, chapter, verse - 1) else null
        val maxV = BibleCatalog.verseCount(canonicalBook, chapter)
        val nextRef = if (verse < maxV) ParsedBibleReference(canonicalBook, chapter, verse + 1) else null

        val prevText = prevRef?.let {
            lookupBestVerseText(indexedMaps, activeVersionCode, it.book, it.chapter, it.verse ?: 1)?.second
        }
        val nextText = nextRef?.let {
            lookupBestVerseText(indexedMaps, activeVersionCode, it.book, it.chapter, it.verse ?: 1)?.second
        }

        return buildString {
            primaryCommentary?.let {
                append(it.practicalApplication)
                append(" ")
            }
            if (prevText != null && prevRef != null) {
                append("Precedido por ${prevRef.book} ${prevRef.chapter}:${prevRef.verse} («${shortenQuote(prevText)}»), ")
            } else {
                append("Al abrir el capítulo $chapter de $canonicalBook, ")
            }
            append("este versículo $verse articula el argumento inmediato")
            if (nextText != null && nextRef != null) {
                append(" y da paso a ${nextRef.book} ${nextRef.chapter}:${nextRef.verse} («${shortenQuote(nextText)}»).")
            } else {
                append(" como cierre de la unidad en $canonicalBook $chapter (${meta.bookNarrativeSummary}).")
            }
        }.trim()
    }

    private fun buildCrossReferences(
        canonicalBook: String,
        chapter: Int,
        verse: Int,
        referenceLabel: String,
        activeVersionCode: String,
        activeVerseText: String,
        indexedMaps: Map<String, BibleBookTextMap>,
        crossRefEntries: List<CrossReferenceHarmonyEntry>,
        commentaryMatches: List<BibleCommentaryEntry>,
        meta: BookExtractMetadata
    ): List<ExtractCrossRefItem> {
        val collected = linkedMapOf<String, String>() // canonicalRef -> themeNote

        // 1. De Comentarios del pasaje
        commentaryMatches.forEach { comm ->
            comm.crossReferences.forEach { ref ->
                if (!isSameStartRef(ref, canonicalBook, chapter, verse)) {
                    collected.putIfAbsent(ref, comm.sectionTitle)
                }
            }
        }

        // 2. De CrossReferencesCatalog / Repository
        crossRefEntries.forEach { harmony ->
            val refs = harmony.allRefs
            val touchesPassage = refs.any { r ->
                val p = BibleCatalog.parsePassageStart(r)
                p != null && p.book == canonicalBook && p.chapter == chapter && (p.verse == null || p.verse == verse)
            } || refs.any { r ->
                BibleCatalog.parsePassageStart(r)?.book == canonicalBook
            }
            if (touchesPassage) {
                refs.forEach { ref ->
                    if (!isSameStartRef(ref, canonicalBook, chapter, verse)) {
                        collected.putIfAbsent(ref, "${harmony.title} (${harmony.theme})")
                    }
                }
            }
        }

        // 3. De palabras clave del versículo contra CrossReferencesCatalog
        if (collected.size < 4) {
            val normVerse = SearchTextUtils.toPaddedPlainWords(activeVerseText)
            crossRefEntries.forEach { harmony ->
                val hits = harmony.keywords.any { kw ->
                    val normKw = SearchTextUtils.normalizeForSearch(kw)
                    normKw.isNotBlank() && normVerse.contains(" $normKw")
                }
                if (hits) {
                    harmony.allRefs.forEach { ref ->
                        if (!isSameStartRef(ref, canonicalBook, chapter, verse)) {
                            collected.putIfAbsent(ref, harmony.title)
                        }
                    }
                }
            }
        }

        // 4. Respaldo de referencias clave del libro desde BibleExtractBookMeta
        meta.bookCrossRefs.forEach { ref ->
            if (!isSameStartRef(ref, canonicalBook, chapter, verse)) {
                collected.putIfAbsent(ref, "Conexión bíblica directa con $canonicalBook")
            }
        }

        val fallbackPreview = ActiveBiblePreviewState(
            selectedVersionCode = activeVersionCode,
            activeMap = indexedMaps[activeVersionCode].orEmpty(),
            fallbackMap = indexedMaps[BibleJsonRepository.FALLBACK_CODE].orEmpty()
        )

        return collected.entries
            .take(8)
            .map { (ref, themeNote) ->
                val parsed = BibleCatalog.parsePassageStart(ref)
                val lookup = if (parsed != null) {
                    lookupBestVerseText(
                        indexedMaps = indexedMaps,
                        preferredVersionCode = activeVersionCode,
                        book = parsed.book,
                        chapter = parsed.chapter,
                        verse = parsed.verse ?: 1
                    )
                } else null
                val previewLookup = lookup ?: fallbackPreview.lookupVersePreview(ref)
                ExtractCrossRefItem(
                    reference = ref,
                    versionCode = previewLookup?.first ?: activeVersionCode,
                    previewText = previewLookup?.second ?: "Toca para cargar y analizar $ref en Extraer.",
                    themeNote = themeNote
                )
            }
    }

    private fun isSameStartRef(
        rawRef: String,
        book: String,
        chapter: Int,
        verse: Int
    ): Boolean {
        val parsed = BibleCatalog.parsePassageStart(rawRef) ?: return false
        return parsed.book == book && parsed.chapter == chapter && (parsed.verse ?: 1) == verse
    }

    private fun firstSentence(text: String): String {
        val dot = text.indexOf('.')
        return if (dot in 12..180) text.substring(0, dot + 1) else text.take(160)
    }

    private fun shortenQuote(text: String): String {
        val trimmed = text.trim()
        return if (trimmed.length <= 92) trimmed else trimmed.take(90).trimEnd() + "…"
    }
}
