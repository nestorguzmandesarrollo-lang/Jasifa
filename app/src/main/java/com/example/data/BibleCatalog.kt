package com.example.data

object BibleCatalog {

    val defaultVersions: List<BibleVersionOption> = listOf(
        BibleVersionOption(
            code = "RVR1960",
            name = "Reina-Valera 1960",
            description = "Traducción clásica española de referencia histórica y estudio doctrinal.",
            assetFileName = "rvr1960.json"
        ),
        BibleVersionOption(
            code = "NVI",
            name = "Nueva Versión Internacional",
            description = "Equivalencia dinámica clara y fiel a los manuscritos originales.",
            assetFileName = "nvi.json"
        ),
        BibleVersionOption(
            code = "LBLA",
            name = "La Biblia de las Américas",
            description = "Traducción formal altamente literal ideal para estudio exegético.",
            assetFileName = "lbla.json"
        ),
        BibleVersionOption(
            code = "NTV",
            name = "Nueva Traducción Viviente",
            description = "Lenguaje contemporáneo fluido que conserva el sentido teológico.",
            assetFileName = "ntv.json"
        ),
        BibleVersionOption(
            code = "DHH",
            name = "Dios Habla Hoy",
            description = "Versión ecuménica en español accesible para lectura devocional.",
            assetFileName = "dhh.json"
        ),
        BibleVersionOption(
            code = "TLA",
            name = "Traducción en Lenguaje Actual",
            description = "Redacción sencilla y directa para comprensión inmediata.",
            assetFileName = "tla.json"
        )
    )

    val allBooks: List<BibleBookSpec> = listOf(
        // Antiguo Testamento (1 - 39)
        BibleBookSpec("Génesis", Testament.OT, 50, listOf("gen", "gn", "genesis")),
        BibleBookSpec("Éxodo", Testament.OT, 40, listOf("ex", "exo", "exodus", "exodo")),
        BibleBookSpec("Levítico", Testament.OT, 27, listOf("lev", "lv", "leviticus", "levitico")),
        BibleBookSpec("Números", Testament.OT, 36, listOf("num", "nm", "numbers", "numeros")),
        BibleBookSpec("Deuteronomio", Testament.OT, 34, listOf("deut", "dt", "deuteronomy")),
        BibleBookSpec("Josué", Testament.OT, 24, listOf("jos", "js", "joshua", "josue")),
        BibleBookSpec("Jueces", Testament.OT, 21, listOf("jue", "jc", "jdg", "judges")),
        BibleBookSpec("Rut", Testament.OT, 4, listOf("rt", "ruth")),
        BibleBookSpec("1 Samuel", Testament.OT, 31, listOf("1 sam", "1sam", "1 s", "1s", "1sm", "1 samuel")),
        BibleBookSpec("2 Samuel", Testament.OT, 24, listOf("2 sam", "2sam", "2 s", "2s", "2sm", "2 samuel")),
        BibleBookSpec("1 Reyes", Testament.OT, 22, listOf("1 rey", "1rey", "1 r", "1r", "1kgs", "1 kings")),
        BibleBookSpec("2 Reyes", Testament.OT, 25, listOf("2 rey", "2rey", "2 r", "2r", "2kgs", "2 kings")),
        BibleBookSpec("1 Crónicas", Testament.OT, 29, listOf("1 cro", "1cro", "1 cr", "1cr", "1ch", "1 chronicles")),
        BibleBookSpec("2 Crónicas", Testament.OT, 36, listOf("2 cro", "2cro", "2 cr", "2cr", "2ch", "2 chronicles")),
        BibleBookSpec("Esdras", Testament.OT, 10, listOf("esd", "ezr", "ezra")),
        BibleBookSpec("Nehemías", Testament.OT, 13, listOf("neh", "ne", "nehemiah", "nehemias")),
        BibleBookSpec("Ester", Testament.OT, 10, listOf("est", "et", "esther")),
        BibleBookSpec("Job", Testament.OT, 42, listOf("jb")),
        BibleBookSpec("Salmos", Testament.OT, 150, listOf("sal", "salmo", "sl", "ps", "psalms", "psalm")),
        BibleBookSpec("Proverbios", Testament.OT, 31, listOf("prov", "pr", "prv", "proverbs")),
        BibleBookSpec("Eclesiastés", Testament.OT, 12, listOf("ecl", "ec", "ecclesiastes", "eclesiastes")),
        BibleBookSpec("Cantares", Testament.OT, 8, listOf("cant", "cnt", "ct", "so", "cantar de los cantares", "song of solomon", "songs")),
        BibleBookSpec("Isaías", Testament.OT, 66, listOf("is", "isa", "isaiah", "isaias")),
        BibleBookSpec("Jeremías", Testament.OT, 52, listOf("jer", "jr", "jeremiah", "jeremias")),
        BibleBookSpec("Lamentaciones", Testament.OT, 5, listOf("lam", "lm", "lamentations")),
        BibleBookSpec("Ezequiel", Testament.OT, 48, listOf("ez", "ezeq", "ezekiel")),
        BibleBookSpec("Daniel", Testament.OT, 12, listOf("dan", "dn")),
        BibleBookSpec("Oseas", Testament.OT, 14, listOf("os", "ho", "hosea")),
        BibleBookSpec("Joel", Testament.OT, 3, listOf("jl")),
        BibleBookSpec("Amós", Testament.OT, 9, listOf("am", "amos")),
        BibleBookSpec("Abdías", Testament.OT, 1, listOf("abd", "ab", "ob", "obadiah", "abdias")),
        BibleBookSpec("Jonás", Testament.OT, 4, listOf("jon", "jn_ot", "jonah", "jonas")),
        BibleBookSpec("Miqueas", Testament.OT, 7, listOf("miq", "mi", "micah")),
        BibleBookSpec("Nahúm", Testament.OT, 3, listOf("nah", "na", "nahum")),
        BibleBookSpec("Habacuc", Testament.OT, 3, listOf("hab", "hk", "habakkuk")),
        BibleBookSpec("Sofonías", Testament.OT, 3, listOf("sof", "zp", "zephaniah", "sofonias")),
        BibleBookSpec("Hageo", Testament.OT, 2, listOf("hag", "hg", "haggai")),
        BibleBookSpec("Zacarías", Testament.OT, 14, listOf("zac", "zc", "zechariah", "zacarias")),
        BibleBookSpec("Malaquías", Testament.OT, 4, listOf("mal", "ml", "malachi", "malaquias")),

        // Nuevo Testamento (40 - 66)
        BibleBookSpec("Mateo", Testament.NT, 28, listOf("mat", "mt", "matthew")),
        BibleBookSpec("Marcos", Testament.NT, 16, listOf("mar", "mc", "mr", "mk", "mark")),
        BibleBookSpec("Lucas", Testament.NT, 24, listOf("luc", "lc", "lk", "luke")),
        BibleBookSpec("Juan", Testament.NT, 21, listOf("jn", "jua", "jo", "john")),
        BibleBookSpec("Hechos", Testament.NT, 28, listOf("hch", "hec", "hech", "act", "acts", "hechos de los apostoles")),
        BibleBookSpec("Romanos", Testament.NT, 16, listOf("rom", "rm", "ro", "romans")),
        BibleBookSpec("1 Corintios", Testament.NT, 16, listOf("1 cor", "1cor", "1 co", "1co", "1 corinthians")),
        BibleBookSpec("2 Corintios", Testament.NT, 13, listOf("2 cor", "2cor", "2 co", "2co", "2 corinthians")),
        BibleBookSpec("Gálatas", Testament.NT, 6, listOf("gal", "ga", "gl", "galatians", "galatas")),
        BibleBookSpec("Efesios", Testament.NT, 6, listOf("ef", "efe", "eph", "ephesians")),
        BibleBookSpec("Filipenses", Testament.NT, 4, listOf("fil", "filip", "flp", "ph", "phil", "philippians")),
        BibleBookSpec("Colosenses", Testament.NT, 4, listOf("col", "cl", "colossians")),
        BibleBookSpec("1 Tesalonicenses", Testament.NT, 5, listOf("1 tes", "1tes", "1 ts", "1ts", "1th", "1 thessalonians")),
        BibleBookSpec("2 Tesalonicenses", Testament.NT, 3, listOf("2 tes", "2tes", "2 ts", "2ts", "2th", "2 thessalonians")),
        BibleBookSpec("1 Timoteo", Testament.NT, 6, listOf("1 tim", "1tim", "1 ti", "1ti", "1tm", "1 timothy")),
        BibleBookSpec("2 Timoteo", Testament.NT, 4, listOf("2 tim", "2tim", "2 ti", "2ti", "2tm", "2 timothy")),
        BibleBookSpec("Tito", Testament.NT, 3, listOf("tit", "tt", "titus")),
        BibleBookSpec("Filemón", Testament.NT, 1, listOf("flm", "fln", "filem", "phm", "philemon", "filemon")),
        BibleBookSpec("Hebreos", Testament.NT, 13, listOf("heb", "hb", "he", "hebrews")),
        BibleBookSpec("Santiago", Testament.NT, 5, listOf("sant", "stgo", "sgo", "stg", "jm", "james")),
        BibleBookSpec("1 Pedro", Testament.NT, 5, listOf("1 ped", "1ped", "1 p", "1p", "1 pe", "1pe", "1 peter")),
        BibleBookSpec("2 Pedro", Testament.NT, 3, listOf("2 ped", "2ped", "2 p", "2p", "2 pe", "2pe", "2 peter")),
        BibleBookSpec("1 Juan", Testament.NT, 5, listOf("1 jn", "1jn", "1 jua", "1jo", "1 john")),
        BibleBookSpec("2 Juan", Testament.NT, 1, listOf("2 jn", "2jn", "2 jua", "2jo", "2 john")),
        BibleBookSpec("3 Juan", Testament.NT, 1, listOf("3 jn", "3jn", "3 jua", "3jo", "3 john")),
        BibleBookSpec("Judas", Testament.NT, 1, listOf("jud", "jd", "jude")),
        BibleBookSpec("Apocalipsis", Testament.NT, 22, listOf("ap", "apoc", "re", "rev", "revelation", "revelation of john", "revelacion", "revelaciones"))
    )

    val books: List<String> = allBooks.map { it.name }

    val bookOrderMap: Map<String, Int> by lazy {
        allBooks.withIndex().associate { it.value.name to it.index }
    }

    val quickBooks: List<String> = listOf(
        "Hebreos",
        "Génesis",
        "Salmos",
        "Proverbios",
        "Juan",
        "Romanos",
        "Efesios",
        "Filipenses",
        "2 Timoteo",
        "Apocalipsis"
    )

    private val parseRefWhitespaceRegex = Regex("\\s+")
    private val parseRefRegex = Regex(
        """^([1-3]?\s*[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+(?:\.?)(?:\s+(?:de\s+(?:los\s+)?)?[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+\.?)*)(?:[\s.]+|(?=\d))(\d{1,3})(?:[:.,\s]+(\d{1,3})(?:\s*-\s*(\d{1,3}))?)?$"""
    )

    private val popularRefsByBook: Map<String, List<String>> = mapOf(
        "Génesis" to listOf("Génesis 1:1", "Génesis 3:15", "Génesis 12:3"),
        "Éxodo" to listOf("Éxodo 12:13", "Éxodo 20:1-3", "Éxodo 34:6"),
        "Levítico" to listOf("Levítico 17:11", "Levítico 19:18"),
        "Números" to listOf("Números 6:24-26", "Números 21:8-9"),
        "Deuteronomio" to listOf("Deuteronomio 6:4-5", "Deuteronomio 31:6"),
        "Josué" to listOf("Josué 1:8", "Josué 24:15"),
        "Salmos" to listOf("Salmos 23:1", "Salmos 119:105", "Salmos 91:1", "Salmos 1:1-2"),
        "Proverbios" to listOf("Proverbios 3:5-6", "Proverbios 1:7", "Proverbios 9:10"),
        "Isaías" to listOf("Isaías 53:5", "Isaías 40:31", "Isaías 9:6"),
        "Jeremías" to listOf("Jeremías 29:11", "Jeremías 31:31-33"),
        "Mateo" to listOf("Mateo 5:3-10", "Mateo 11:28", "Mateo 28:19-20"),
        "Marcos" to listOf("Marcos 10:45", "Marcos 12:30-31"),
        "Lucas" to listOf("Lucas 19:10", "Lucas 24:27"),
        "Juan" to listOf("Juan 3:16", "Juan 1:1", "Juan 14:6", "Juan 1:14"),
        "Hechos" to listOf("Hechos 1:8", "Hechos 2:38", "Hechos 4:12"),
        "Romanos" to listOf("Romanos 8:28", "Romanos 3:23", "Romanos 12:1-2", "Romanos 8:1"),
        "1 Corintios" to listOf("1 Corintios 13:4-7", "1 Corintios 10:13", "1 Corintios 15:58"),
        "2 Corintios" to listOf("2 Corintios 5:17", "2 Corintios 12:9"),
        "Gálatas" to listOf("Gálatas 2:20", "Gálatas 5:22-23"),
        "Efesios" to listOf("Efesios 2:8-9", "Efesios 6:17", "Efesios 4:11-13"),
        "Filipenses" to listOf("Filipenses 4:13", "Filipenses 4:6-7", "Filipenses 2:5-8"),
        "Colosenses" to listOf("Colosenses 1:16-17", "Colosenses 3:23"),
        "1 Timoteo" to listOf("1 Timoteo 3:16", "1 Timoteo 4:12"),
        "2 Timoteo" to listOf("2 Timoteo 3:16", "2 Timoteo 2:15"),
        "Hebreos" to listOf("Hebreos 4:12", "Hebreos 11:1", "Hebreos 12:1-2"),
        "Santiago" to listOf("Santiago 1:5", "Santiago 2:17"),
        "1 Pedro" to listOf("1 Pedro 2:9", "1 Pedro 5:7"),
        "1 Juan" to listOf("1 Juan 1:9", "1 Juan 4:8"),
        "Apocalipsis" to listOf("Apocalipsis 3:20", "Apocalipsis 1:16", "Apocalipsis 21:4")
    )

    private val normalizedBookSearchEntries: List<Triple<BibleBookSpec, String, List<String>>> by lazy {
        allBooks.map { spec ->
            Triple(
                spec,
                SearchTextUtils.normalizeForSearch(spec.name),
                spec.abbreviations.map { SearchTextUtils.normalizeForSearch(it) }
            )
        }
    }

    private val bookByNormalizedKey: Map<String, BibleBookSpec> by lazy {
        buildMap {
            normalizedBookSearchEntries.forEach { (spec, normName, normAbbrs) ->
                put(normName, spec)
                normAbbrs.forEach { abbr -> put(abbr, spec) }
            }
        }
    }

    private val strongCodesByRef: Map<String, List<String>> = mapOf(
        "Génesis 1:1" to listOf("H7225", "H430"),
        "Génesis 1:2" to listOf("H7307", "H430"),
        "Génesis 1:3" to listOf("H430", "H216"),
        "Salmos 23:1" to listOf("H3068"),
        "Salmos 23:2" to listOf("H7965"),
        "Salmos 23:3" to listOf("H5315"),
        "Salmos 119:105" to listOf("H1697", "H216", "H8451"),
        "Proverbios 3:5" to listOf("H3068", "H3820", "H539"),
        "Proverbios 3:6" to listOf("H3068"),
        "Juan 1:1" to listOf("G3056", "G2316"),
        "Juan 1:14" to listOf("G3056", "G5485", "G225"),
        "Juan 3:16" to listOf("G26", "G2316", "G4102", "G2198"),
        "Romanos 8:28" to listOf("G26", "G2316"),
        "Efesios 6:17" to listOf("G4991", "G3162", "G4151", "G3056", "G2316"),
        "2 Timoteo 3:16" to listOf("G2316", "G4151"),
        "Hebreos 4:12" to listOf("G3056", "G2316", "G2198", "G1756", "G3162", "G5590", "G4151", "G2588"),
        "Hebreos 4:13" to listOf("G2316"),
        "Hebreos 4:14" to listOf("G2424", "G2316", "G4102"),
        "Hebreos 4:16" to listOf("G5485"),
        "Hebreos 11:1" to listOf("G4102"),
        "Apocalipsis 1:16" to listOf("G3162", "G1411")
    )

    fun bookSpec(book: String): BibleBookSpec? {
        bookByNormalizedKey[normalizeText(book)]?.let { return it }
        val resolved = normalizeBookName(book) ?: return null
        return bookByNormalizedKey[normalizeText(resolved)]
    }

    fun canonicalIndex(book: String): Int {
        val canonical = normalizeBookName(book) ?: book
        return bookOrderMap[canonical] ?: Int.MAX_VALUE
    }

    fun bookNumber(book: String): Int? {
        val canonical = normalizeBookName(book) ?: return null
        val idx = bookOrderMap[canonical] ?: return null
        return idx + 1
    }

    fun bookByNumber(number: Int): BibleBookSpec? {
        if (number !in 1..allBooks.size) return null
        return allBooks[number - 1]
    }

    fun chaptersForBook(book: String): List<Int> {
        val count = bookSpec(book)?.chapterCount ?: 1
        return (1..count).toList()
    }

    fun verseCount(book: String, chapter: Int): Int {
        val canonicalBook = bookSpec(book)?.name ?: book
        return BibleCanonVerseCounts.verseCount(canonicalBook, chapter)
    }

    fun previousReference(book: String, chapter: Int, verse: Int): ParsedBibleReference? {
        val canonicalBook = bookSpec(book)?.name ?: book
        if (verse > 1) {
            return ParsedBibleReference(canonicalBook, chapter, verse - 1)
        }
        if (chapter > 1) {
            val prevChapter = chapter - 1
            return ParsedBibleReference(canonicalBook, prevChapter, verseCount(canonicalBook, prevChapter))
        }
        val currentIdx = allBooks.indexOfFirst { it.name == canonicalBook }
        if (currentIdx > 0) {
            val prevBook = allBooks[currentIdx - 1]
            val lastChapter = prevBook.chapterCount
            return ParsedBibleReference(prevBook.name, lastChapter, verseCount(prevBook.name, lastChapter))
        }
        return null
    }

    fun nextReference(
        book: String,
        chapter: Int,
        verse: Int,
        maxVerseOverride: Int? = null
    ): ParsedBibleReference? {
        val spec = bookSpec(book) ?: return null
        val maxV = maxOf(verseCount(spec.name, chapter), maxVerseOverride ?: 0)
        if (verse < maxV) {
            return ParsedBibleReference(spec.name, chapter, verse + 1)
        }
        if (chapter < spec.chapterCount) {
            return ParsedBibleReference(spec.name, chapter + 1, 1)
        }
        val currentIdx = allBooks.indexOfFirst { it.name == spec.name }
        if (currentIdx in 0 until allBooks.lastIndex) {
            val nextBook = allBooks[currentIdx + 1]
            return ParsedBibleReference(nextBook.name, 1, 1)
        }
        return null
    }

    fun strongCodesFor(book: String, chapter: Int, verse: Int): List<String> {
        return strongCodesByRef["$book $chapter:$verse"].orEmpty()
    }

    fun normalizeBookName(raw: String, canonicalIndexHint: Int? = null): String? {
        var key = normalizeText(raw).replace(".", "")
        val numericCode = key.toIntOrNull()
        if (numericCode != null && numericCode in 1..allBooks.size) {
            return allBooks[numericCode - 1].name
        }
        key = when {
            key.startsWith("iii ") -> "3 " + key.removePrefix("iii ")
            key.startsWith("ii ") -> "2 " + key.removePrefix("ii ")
            key.startsWith("i ") -> "1 " + key.removePrefix("i ")
            else -> key
        }
        if (key.isNotBlank()) {
            // Caso especial en archivos thiagobodruk: "jud" puede ser Jueces (índice 6) o Judas (índice 64)
            if (key == "jud" && canonicalIndexHint == 6) {
                return "Jueces"
            }
            bookByNormalizedKey[key]?.let { return it.name }

            if (key.length >= 3) {
                val matches = normalizedBookSearchEntries.filter { it.second.startsWith(key) }
                if (matches.size == 1) return matches.first().first.name
            }
        }
        if (canonicalIndexHint != null && canonicalIndexHint in allBooks.indices) {
            return allBooks[canonicalIndexHint].name
        }
        return null
    }

    fun filterBooks(query: String, testament: Testament?): List<BibleBookSpec> {
        val normQuery = normalizeText(query)
        if (normQuery.isEmpty() && testament == null) return allBooks
        return normalizedBookSearchEntries.mapNotNull { (spec, normName, normAbbrs) ->
            val matchesTestament = testament == null || spec.testament == testament
            if (!matchesTestament) return@mapNotNull null
            val matchesQuery = normQuery.isEmpty() ||
                normName.contains(normQuery) ||
                normAbbrs.any { it.contains(normQuery) }
            if (matchesQuery) spec else null
        }
    }

    fun parseReference(query: String): ParsedBibleReference? {
        val cleaned = query.trim()
            .replace('–', '-')
            .replace('—', '-')
            .replace(parseRefWhitespaceRegex, " ")
        if (cleaned.isEmpty()) return null

        val match = parseRefRegex.matchEntire(cleaned) ?: return null

        val rawBook = match.groupValues[1].trim()
        val rawChapter = match.groupValues[2].toIntOrNull() ?: return null
        val rawVerse = match.groupValues[3].toIntOrNull()
        val rawEndVerse = match.groupValues[4].toIntOrNull()

        val canonicalBook = normalizeBookName(rawBook) ?: return null
        val spec = bookSpec(canonicalBook) ?: return null
        if (rawChapter !in 1..spec.chapterCount) return null

        val validVerse = rawVerse?.takeIf { it > 0 }
        val validEndVerse = rawEndVerse?.takeIf { validVerse != null && it >= validVerse }
        return ParsedBibleReference(
            book = spec.name,
            chapter = rawChapter,
            verse = validVerse,
            endVerse = validEndVerse
        )
    }

    fun parsePassageStart(reference: String): ParsedBibleReference? {
        val cleaned = reference.trim().replace('–', '-').replace('—', '-')
        if (cleaned.isEmpty()) return null
        return parseReference(cleaned) ?: parseReference(cleaned.substringBefore('-').trim())
    }

    fun suggestReferences(query: String, limit: Int = 6): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || limit <= 0) return emptyList()

        val parsed = parseReference(trimmed)
        if (parsed != null) {
            if (parsed.verse != null) {
                val base = "${parsed.book} ${parsed.chapter}:${parsed.verse}"
                val formatted = if (parsed.endVerse != null && parsed.endVerse > parsed.verse) {
                    "$base-${parsed.endVerse}"
                } else {
                    base
                }
                return listOf(formatted)
            }
            val curatedForChapter = popularRefsByBook[parsed.book].orEmpty()
                .filter { ref ->
                    val refParsed = parsePassageStart(ref)
                    refParsed?.chapter == parsed.chapter
                }
            val chapterFallback = "${parsed.book} ${parsed.chapter}:1"
            return (curatedForChapter + chapterFallback).distinct().take(limit)
        }

        val normQuery = normalizeText(trimmed).replace(".", "")
            .let { key ->
                when {
                    key.startsWith("iii ") -> "3 " + key.removePrefix("iii ")
                    key.startsWith("ii ") -> "2 " + key.removePrefix("ii ")
                    key.startsWith("i ") -> "1 " + key.removePrefix("i ")
                    else -> key
                }
            }
        if (normQuery.isBlank()) return emptyList()

        val scoredBooks = normalizedBookSearchEntries.mapNotNull { (spec, normName, normAbbrs) ->
            val score = when {
                normName == normQuery || normAbbrs.any { it == normQuery } -> 0
                normName.startsWith(normQuery) -> 1
                normAbbrs.any { it.startsWith(normQuery) } -> 2
                normQuery.length >= 2 && (normName.contains(normQuery) || normAbbrs.any { it.contains(normQuery) }) -> 3
                else -> return@mapNotNull null
            }
            score to spec
        }.sortedBy { it.first }

        if (scoredBooks.isEmpty()) return emptyList()

        val suggestions = LinkedHashSet<String>()
        scoredBooks.forEach { (_, spec) ->
            val popular = popularRefsByBook[spec.name].orEmpty()
            popular.forEach { ref ->
                if (suggestions.size < limit) suggestions.add(ref)
            }
            if (suggestions.size < limit) {
                suggestions.add("${spec.name} 1:1")
            }
            if (suggestions.size >= limit) return@forEach
        }
        return suggestions.take(limit)
    }

    fun normalizeText(input: String): String = SearchTextUtils.normalizeForSearch(input)
}
