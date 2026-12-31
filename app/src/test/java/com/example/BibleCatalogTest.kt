package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BibleCatalog
import com.example.data.BibleJsonRepository
import com.example.data.SystematicTheologyCatalog
import com.example.data.Testament
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BibleCatalogTest {

    @Test
    fun `catalog contains all 66 canonical books with exact chapter counts`() {
        assertEquals(66, BibleCatalog.allBooks.size)
        assertEquals(39, BibleCatalog.allBooks.count { it.testament == Testament.OT })
        assertEquals(27, BibleCatalog.allBooks.count { it.testament == Testament.NT })
        assertEquals(50, BibleCatalog.bookSpec("Génesis")?.chapterCount)
        assertEquals(150, BibleCatalog.bookSpec("Salmos")?.chapterCount)
        assertEquals(13, BibleCatalog.bookSpec("Hebreos")?.chapterCount)
        assertEquals(22, BibleCatalog.bookSpec("Apocalipsis")?.chapterCount)
        assertEquals("Jueces", BibleCatalog.normalizeBookName("jud", canonicalIndexHint = 6))
        assertEquals("Judas", BibleCatalog.normalizeBookName("jud", canonicalIndexHint = 64))
        assertEquals("Hebreos", BibleCatalog.normalizeBookName("he", canonicalIndexHint = 57))
    }

    @Test
    fun `parseReference resolves full and abbreviated references`() {
        val heb = BibleCatalog.parseReference("Hebreos 4:12")
        assertNotNull(heb)
        assertEquals("Hebreos", heb?.book)
        assertEquals(4, heb?.chapter)
        assertEquals(12, heb?.verse)

        val sal = BibleCatalog.parseReference("Salmos 23")
        assertNotNull(sal)
        assertEquals("Salmos", sal?.book)
        assertEquals(23, sal?.chapter)
        assertNull(sal?.verse)

        val jn = BibleCatalog.parseReference("juan 3:16")
        assertNotNull(jn)
        assertEquals("Juan", jn?.book)
        assertEquals(3, jn?.chapter)
        assertEquals(16, jn?.verse)

        val gen = BibleCatalog.parseReference("gn 1 1")
        assertNotNull(gen)
        assertEquals("Génesis", gen?.book)
        assertEquals(1, gen?.chapter)
        assertEquals(1, gen?.verse)

        assertNull(BibleCatalog.parseReference("Judas 2"))
        assertNull(BibleCatalog.parseReference("espada"))
    }

    @Test
    fun `bundled rvr1909 asset provides all 66 books offline including Genesis 4 and Hebreos 1`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)

        val fullMap = repo.loadFallbackRvr1909()
        assertEquals(66, fullMap.size)
        assertTrue(fullMap["Génesis"]?.get(4)?.isNotEmpty() == true)
        assertTrue(fullMap["Hebreos"]?.get(1)?.isNotEmpty() == true)
        assertTrue(fullMap["Apocalipsis"]?.get(22)?.isNotEmpty() == true)
    }

    @Test
    fun `repository strips UTF-8 BOM, supports all 3 json formats and SharedPreferences persistence`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)

        // Formato 1 con BOM UTF-8 y abreviatura "he"
        val format1 = "\uFEFF" + """
            [
              { "abbrev": "he", "chapters": [ ["Dios, habiendo hablado...", "en estos postreros días..."] ] }
            ]
        """.trimIndent()
        val v1 = repo.saveCustomVersion("F1", "Formato Libros", "", format1).getOrThrow()
        val m1 = repo.loadVersion(v1)
        assertEquals("Dios, habiendo hablado...", m1["Hebreos"]?.get(1)?.get(1))

        // Formato 2: objeto anidado
        val format2 = """
            { "Hebreos": { "1": { "1": "Versículo uno formato objeto", "2": "Versículo dos" } } }
        """.trimIndent()
        val v2 = repo.saveCustomVersion("F2", "Formato Objeto", "", format2).getOrThrow()
        val m2 = repo.loadVersion(v2)
        assertEquals("Versículo uno formato objeto", m2["Hebreos"]?.get(1)?.get(1))

        // Formato 3: arreglo plano de versículos
        val format3 = "\uFEFF" + """
            [
              { "book": "hebrews", "chapter": 1, "verse": 1, "text": "Versículo plano uno" }
            ]
        """.trimIndent()
        val v3 = repo.saveCustomVersion("F3", "Formato Plano", "", format3).getOrThrow()
        val m3 = repo.loadVersion(v3)
        assertEquals("Versículo plano uno", m3["Hebreos"]?.get(1)?.get(1))

        val stored = repo.getCustomVersions().map { it.code }
        assertTrue(stored.containsAll(listOf("F1", "F2", "F3")))
        assertFalse(stored.isEmpty())
    }

    @Test
    fun `systematic theology catalog has 10 divisions, valid citations, and working search`() {
        assertEquals(10, SystematicTheologyCatalog.divisions.size)

        SystematicTheologyCatalog.divisions.forEach { division ->
            assertTrue("Missing bibleRefs in ${division.title}", division.bibleRefs.isNotEmpty())
            division.bibleRefs.forEach { ref ->
                val parsed = BibleCatalog.parseReference(ref)
                assertNotNull("Failed to parse citation '$ref' in ${division.title}", parsed)
            }
        }

        val trinityResults = SystematicTheologyCatalog.filter("Trinidad", null)
        assertTrue(trinityResults.any { it.id == "teologia_propia" })

        val justificationResults = SystematicTheologyCatalog.filter("justificacion", null)
        assertTrue(justificationResults.any { it.id == "soteriologia" })

        val hebrewsResults = SystematicTheologyCatalog.filter("Hebreos 4:12", null)
        assertEquals(listOf("bibliologia", "antropologia_biblica"), hebrewsResults.map { it.id })

        val singleDivision = SystematicTheologyCatalog.filter("", "escatologia")
        assertEquals(1, singleDivision.size)
        assertEquals("Escatología", singleDivision.first().title)
    }

    @Test
    fun `hermeneutics catalog has 5 blocks, valid citations, and working search`() {
        assertEquals(5, com.example.data.HermeneuticsCatalog.sections.size)

        com.example.data.HermeneuticsCatalog.sections.forEach { section ->
            assertTrue("Missing bibleRefs in ${section.title}", section.bibleRefs.isNotEmpty())
            section.bibleRefs.forEach { ref ->
                val parsed = BibleCatalog.parseReference(ref)
                assertNotNull("Failed to parse citation '$ref' in ${section.title}", parsed)
            }
        }

        val contextResults = com.example.data.HermeneuticsCatalog.filter("contexto", null)
        assertTrue(contextResults.any { it.id == "principios_fundamentales" })
        assertTrue(contextResults.any { it.id == "errores_comunes" })

        val parableResults = com.example.data.HermeneuticsCatalog.filter("parábola", null)
        assertTrue(parableResults.any { it.id == "generos_literarios" })

        val metaphorResults = com.example.data.HermeneuticsCatalog.filter("metáfora", null)
        assertTrue(metaphorResults.any { it.id == "figuras_lenguaje" })

        val nehemiahResults = com.example.data.HermeneuticsCatalog.filter("Nehemías 8:8", null)
        assertEquals(
            listOf("principios_fundamentales", "estudio_inductivo"),
            nehemiahResults.map { it.id }
        )
    }

    @Test
    fun `hexegesis catalog has 7 steps, valid citations, and working search`() {
        assertEquals(7, com.example.data.HexegesisCatalog.steps.size)

        com.example.data.HexegesisCatalog.steps.forEach { step ->
            assertTrue("Missing bibleRefs in ${step.title}", step.bibleRefs.isNotEmpty())
            step.bibleRefs.forEach { ref ->
                val parsed = BibleCatalog.parseReference(ref)
                assertNotNull("Failed to parse citation '$ref' in ${step.title}", parsed)
            }
        }

        val lexicalResults = com.example.data.HexegesisCatalog.filter("léxico", null)
        assertTrue(lexicalResults.any { it.id == "analisis_lexico" && it.strongLinkCode == "G3056" })

        val syntaxResults = com.example.data.HexegesisCatalog.filter("sintaxis", null)
        assertTrue(syntaxResults.any { it.id == "analisis_gramatical" })

        val esdrasResults = com.example.data.HexegesisCatalog.filter("Esdras 7:10", null)
        assertEquals(
            listOf("trasfondo_historico", "sintesis_aplicacion"),
            esdrasResults.map { it.id }
        )
    }

    @Test
    fun `bible dictionary catalog has 50 entries, valid citations and Strong links, and accent-insensitive title-first search`() {
        val entries = com.example.data.BibleDictionaryCatalog.defaultEntries
        assertTrue(entries.size >= 45)
        assertEquals(4, com.example.data.DictionaryCategory.entries.size)

        entries.forEach { entry ->
            assertTrue("Missing bibleRefs in ${entry.term}", entry.bibleRefs.isNotEmpty())
            entry.bibleRefs.forEach { ref ->
                val parsed = BibleCatalog.parseReference(ref)
                assertNotNull("Failed to parse citation '$ref' in ${entry.term}", parsed)
            }
            entry.strongCode?.let { code ->
                assertTrue(
                    "Strong code $code in ${entry.term} missing from StrongLexicon",
                    com.example.data.StrongLexicon.entries.any { it.code == code }
                )
            }
        }

        val expiationResults = com.example.data.BibleDictionaryCatalog.filter(entries, "expiacion", null, null)
        assertEquals("Expiación", expiationResults.first().term)

        val pactoResults = com.example.data.BibleDictionaryCatalog.filter(entries, "pacto", null, null)
        assertEquals("Alianza / Pacto", pactoResults.first().term)

        val davidResults = com.example.data.BibleDictionaryCatalog.filter(entries, "david", null, null)
        assertEquals("David", davidResults.first().term)

        val jerusalemResults = com.example.data.BibleDictionaryCatalog.filter(entries, "jerusalen", null, null)
        assertEquals("Jerusalén", jerusalemResults.first().term)

        val letterA = com.example.data.BibleDictionaryCatalog.filter(
            entries,
            query = "",
            selectedCategory = null,
            selectedLetter = 'A'
        )
        assertTrue(letterA.all { com.example.data.BibleDictionaryCatalog.initialLetter(it.term) == 'A' })
        assertTrue(letterA.any { it.term == "Abraham" })
    }

    @Test
    fun `verse comparison helper detects differing normalized words ignoring accents and punctuation`() {
        val diff = com.example.data.VerseComparisonHelper.computeDifferingNormalizedWords(
            listOf(
                "Porque la palabra de Dios es viva y eficaz,",
                "Ciertamente la palabra de Dios es viva y poderosa;"
            )
        )
        assertTrue("porque" in diff)
        assertTrue("eficaz" in diff)
        assertTrue("ciertamente" in diff)
        assertTrue("poderosa" in diff)
        assertFalse("palabra" in diff)
        assertFalse("dios" in diff)
        assertFalse("viva" in diff)

        assertTrue(
            com.example.data.VerseComparisonHelper.computeDifferingNormalizedWords(
                listOf("Solo una versión cargada")
            ).isEmpty()
        )
    }

    @Test
    fun `cross references and harmonies catalog covers all 4 categories, parses every citation, and filters accurately`() {
        val entries = com.example.data.CrossReferencesCatalog.defaultEntries
        assertEquals(4, com.example.data.CrossReferenceCategory.entries.size)
        com.example.data.CrossReferenceCategory.entries.forEach { cat ->
            assertTrue(
                "Missing entries for category ${cat.label}",
                entries.any { it.category == cat }
            )
        }

        entries.forEach { entry ->
            assertTrue("Missing parallelRefs in ${entry.title}", entry.parallelRefs.isNotEmpty())
            entry.allRefs.forEach { ref ->
                val parsed = BibleCatalog.parsePassageStart(ref)
                assertNotNull("Failed to parsePassageStart('$ref') in ${entry.title}", parsed)
            }
        }

        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(entries, "espada", null)
                .any { it.id == "palabra_viva_espada" }
        )
        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(entries, "pacto", null)
                .any { it.id == "pacto_davidico" || it.id == "nuevo_pacto_corazon" }
        )
        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(entries, "multiplicacion", null)
                .any { it.id == "alimentacion_cinco_mil" }
        )
        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(entries, "sermon", null)
                .any { it.id == "sermon_del_monte_llanura" }
        )
        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(entries, "hebreos 4:12", null)
                .any { it.id == "palabra_viva_espada" }
        )
        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(entries, "salmos 110", null)
                .any { it.id == "mesias_sacerdote_melquisedec" }
        )
        assertTrue(
            com.example.data.CrossReferencesCatalog.filter(
                entries,
                "david",
                com.example.data.CrossReferenceCategory.REYES_Y_CRONICAS
            ).all { it.category == com.example.data.CrossReferenceCategory.REYES_Y_CRONICAS }
        )
    }

    @Test
    fun `canonical verse counts cover all 1189 chapters and 31102 verses and contain all bundled rvr1909 verses`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)
        val rvr1909 = repo.loadFallbackRvr1909()

        var totalChapters = 0
        var totalVerses = 0
        BibleCatalog.allBooks.forEach { spec ->
            assertEquals(spec.chapterCount, com.example.data.BibleCanonVerseCounts.chapterCountFromCanon(spec.name))
            totalChapters += spec.chapterCount
            for (ch in 1..spec.chapterCount) {
                val canonCount = BibleCatalog.verseCount(spec.name, ch)
                val rvrChapter = rvr1909[spec.name]?.get(ch).orEmpty()
                val rvrMaxVerse = rvrChapter.keys.maxOrNull() ?: 0
                assertTrue("Bundled RVR1909 chapter missing at ${spec.name} $ch", rvrChapter.isNotEmpty())
                assertTrue(
                    "Canonical count $canonCount < RVR1909 max verse $rvrMaxVerse at ${spec.name} $ch",
                    canonCount >= rvrMaxVerse
                )
                totalVerses += canonCount
            }
        }
        assertEquals(1189, totalChapters)
        assertEquals(31102, totalVerses)
    }

    @Test
    fun `previousReference and nextReference navigate seamlessly across verses, chapters, and all 66 books`() {
        assertNull(BibleCatalog.previousReference("Génesis", 1, 1))
        assertEquals("Génesis", BibleCatalog.nextReference("Génesis", 1, 1)?.book)
        assertEquals(2, BibleCatalog.nextReference("Génesis", 1, 1)?.verse)

        val genEndNext = BibleCatalog.nextReference("Génesis", 50, 26)
        assertEquals("Éxodo", genEndNext?.book)
        assertEquals(1, genEndNext?.chapter)
        assertEquals(1, genEndNext?.verse)

        val matPrev = BibleCatalog.previousReference("Mateo", 1, 1)
        assertEquals("Malaquías", matPrev?.book)
        assertEquals(4, matPrev?.chapter)
        assertEquals(6, matPrev?.verse)

        val revPrev = BibleCatalog.previousReference("Apocalipsis", 1, 1)
        assertEquals("Judas", revPrev?.book)
        assertEquals(1, revPrev?.chapter)
        assertEquals(25, revPrev?.verse)

        assertNull(BibleCatalog.nextReference("Apocalipsis", 22, 21))
    }

    @Test
    fun `BibleComparisonRepository indexes all default translations and handles partial local verses cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val jsonRepo = BibleJsonRepository(context)
        val comparisonRepo = com.example.data.BibleComparisonRepository(jsonRepo)

        val rvr1909Option = com.example.data.BibleVersionOption(
            code = BibleJsonRepository.FALLBACK_CODE,
            name = "Reina-Valera 1909",
            description = "Offline",
            assetFileName = "rvr1909.json"
        )
        comparisonRepo.ensureLoaded(BibleCatalog.defaultVersions + rvr1909Option)
        val indexed = comparisonRepo.indexedVersions.value

        assertTrue(indexed.containsKey("RVR1960"))
        assertTrue(indexed.containsKey("NVI"))
        assertTrue(indexed.containsKey("LBLA"))
        assertTrue(indexed.containsKey("NTV"))
        assertTrue(indexed.containsKey("DHH"))
        assertTrue(indexed.containsKey("TLA"))
        assertTrue(indexed.containsKey("RVR1909"))

        // Hebreos 4:12 está en todas las traducciones de muestra y RVR1909
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1960", "Hebreos", 4, 12))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "NVI", "Hebreos", 4, 12))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1909", "Hebreos", 4, 12))

        // Un capítulo sin JSON completo en NVI devuelve null sin inventar texto, mientras RVR1909 sí lo tiene (incluyendo Abdías 1:1 y Números 1:1)
        assertNull(comparisonRepo.lookupVerse(indexed, "NVI", "Abdías", 1, 1))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1909", "Abdías", 1, 1))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1909", "Números", 1, 1))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1909", "Numeros", 1, 1))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1909", "NUM", 1, 1))
        assertNotNull(comparisonRepo.lookupVerse(indexed, "RVR1909", "4", 1, 1))
        assertEquals(21, comparisonRepo.chapterVerseCount(indexed, "Abdías", 1))
    }

    @Test
    fun `bookNumber and normalizeBookName resolve accents, abbreviations, and numeric book codes`() {
        assertEquals(4, BibleCatalog.bookNumber("Números"))
        assertEquals(4, BibleCatalog.bookNumber("Numeros"))
        assertEquals(4, BibleCatalog.bookNumber("num"))
        assertEquals(4, BibleCatalog.bookNumber("4"))
        assertEquals("Números", BibleCatalog.normalizeBookName("4"))
        assertEquals("Números", BibleCatalog.normalizeBookName("numeros"))
        assertEquals("Números", BibleCatalog.bookByNumber(4)?.name)
    }

    @Test
    fun `BibleRemoteChapterProvider strips HTML cleanly and rejects DMCA ablated notices`() {
        val sampleResponse = """
            [
              {"pk":1,"verse":1,"text":"Habló Jehová a Moisés<sup>[a]</sup> en el <i>desierto</i> de Sinaí,<br/>el día primero."},
              {"pk":2,"verse":2,"text":"Tomad el censo &laquo;por familias&raquo;."}
            ]
        """.trimIndent()

        val parsed = com.example.data.BibleRemoteChapterProvider.parseBollsChapterJson(sampleResponse)
        assertEquals(2, parsed.size)
        assertEquals("Habló Jehová a Moisés en el desierto de Sinaí, el día primero.", parsed[1])
        assertEquals("Tomad el censo «por familias».", parsed[2])

        val ablatedDmca = """
            [
              {"pk":1,"verse":1,"text":"Biblica, Inc. me prohibió usar la traducción NIV en Bolls.life."}
            ]
        """.trimIndent()
        assertTrue(com.example.data.BibleRemoteChapterProvider.parseBollsChapterJson(ablatedDmca).isEmpty())
    }

    @Test
    fun `BibleLocalDatabase shares synced chapters across both Biblia and Comparar repositories`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = com.example.data.BibleLocalDatabase(context)
        db.saveChapterVerses(
            versionCode = "RVR1960",
            versionName = "Reina-Valera 1960",
            bookNumber = 4,
            chapter = 1,
            verses = mapOf(1 to "Habló Jehová a Moisés en el desierto de Sinaí, en el tabernáculo de reunión.")
        )

        val repo = BibleJsonRepository(context)
        repo.initializeUnifiedIndex(BibleCatalog.defaultVersions)
        val comparisonRepo = com.example.data.BibleComparisonRepository(repo)

        val fromCompare = comparisonRepo.lookupVerse(
            repo.indexedVersions.value,
            "RVR1960",
            "Números",
            1,
            1
        )
        val fromBibliaLoad = repo.loadVersion(BibleCatalog.defaultVersions.first())["Números"]?.get(1)?.get(1)

        assertEquals("Habló Jehová a Moisés en el desierto de Sinaí, en el tabernáculo de reunión.", fromCompare)
        assertEquals(fromCompare, fromBibliaLoad)
    }

    @Test
    fun `typology catalog covers all 5 categories, valid OT and NT citations in RVR1909, Strong links, and accent-insensitive search`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)
        val rvr1909 = repo.loadFallbackRvr1909()
        val entries = com.example.data.BibleTypologyCatalog.entries

        assertTrue(entries.size >= 15)
        assertEquals(5, com.example.data.TypologyCategory.entries.size)
        com.example.data.TypologyCategory.entries.forEach { cat ->
            assertTrue(
                "Missing entries for category ${cat.label}",
                entries.any { it.category == cat }
            )
        }

        assertTrue(entries.any { it.basisKind == com.example.data.TypologyBasisKind.EXPLICIT_TYPOLOGY })
        assertTrue(entries.any { it.basisKind == com.example.data.TypologyBasisKind.THEMATIC_PARALLEL })

        entries.forEach { entry ->
            assertTrue("Missing OT refs in ${entry.id}", entry.typeRefs.isNotEmpty())
            assertTrue("Missing NT refs in ${entry.id}", entry.antitypeRefs.isNotEmpty())
            entry.allRefs.forEach { ref ->
                val parsed = BibleCatalog.parsePassageStart(ref)
                assertNotNull("Failed to parsePassageStart('$ref') in ${entry.id}", parsed)
                val vNum = parsed!!.verse ?: 1
                assertNotNull(
                    "Missing RVR1909 verse for '$ref' in ${entry.id}",
                    rvr1909[parsed.book]?.get(parsed.chapter)?.get(vNum)
                )
            }
            entry.strongCodes.forEach { code ->
                assertTrue(
                    "Strong code $code in ${entry.id} missing from StrongLexicon",
                    com.example.data.StrongLexicon.entries.any { it.code == code }
                )
            }
        }

        assertTrue(
            com.example.data.BibleTypologyCatalog.filter("mana", null)
                .any { it.id == "mana_pan_de_vida" }
        )
        assertTrue(
            com.example.data.BibleTypologyCatalog.filter("adan", null)
                .any { it.id == "adan_cristo" }
        )
        assertTrue(
            com.example.data.BibleTypologyCatalog.filter("exodo 12", null)
                .any { it.id == "cordero_pascual_cristo" }
        )
        assertTrue(
            com.example.data.BibleTypologyCatalog.filter("juan 1:29", null)
                .any { it.id == "cordero_pascual_cristo" }
        )
        assertTrue(
            com.example.data.BibleTypologyCatalog.filter("hebreos", null).size >= 4
        )
        assertTrue(
            com.example.data.StrongLexicon.search("G5179", null).any { it.code == "G5179" }
        )
        assertTrue(
            com.example.data.StrongLexicon.search("G499", null).any { it.code == "G499" }
        )
        assertTrue(
            com.example.data.BibleTypologyCatalog.filter(
                "melquisedec",
                com.example.data.TypologyCategory.PERSONAS
            ).single().id == "melquisedec_sumo_sacerdote"
        )
        assertTrue(
            com.example.data.BibleTypologyCatalog.filter("inexistente_xyz", null).isEmpty()
        )
    }

    @Test
    fun `SearchTextUtils normalizes accents, whitespace, combining marks, and computes exact highlight spans`() {
        val utils = com.example.data.SearchTextUtils
        assertEquals("expiacion senor jesus", utils.normalizeForSearch("  Expiación   SEÑOR  Jesús  "))
        assertEquals("abrahan", utils.normalizeSingleWord("¡Abrahán!"))
        assertEquals("espada", utils.normalizeForSearch("e\u0301spada"))

        val style = androidx.compose.ui.text.SpanStyle(
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        val highlighted = utils.buildHighlightedText(
            text = "Porque la Palabra de Dios es viva, y la palabra permanece.",
            rawQuery = "palábra",
            highlightStyle = style
        )
        assertEquals(2, highlighted.spanStyles.size)
        assertEquals("Palabra", highlighted.text.substring(highlighted.spanStyles[0].start, highlighted.spanStyles[0].end))
        assertEquals("palabra", highlighted.text.substring(highlighted.spanStyles[1].start, highlighted.spanStyles[1].end))

        // Ruta Unicode con marcas combinantes NFD
        val nfdHighlighted = utils.buildHighlightedText(
            text = "El maná del cielo",
            rawQuery = "mana",
            highlightStyle = style
        )
        assertEquals(1, nfdHighlighted.spanStyles.size)
        assertEquals("maná", nfdHighlighted.text.substring(nfdHighlighted.spanStyles[0].start, nfdHighlighted.spanStyles[0].end))
    }

    @Test
    fun `BibleJsonRepository searchVerses uses cached index across 66 books without blocking`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)
        val rvr1909 = repo.loadFallbackRvr1909()

        val results = repo.searchVerses(
            activeVersionCode = BibleJsonRepository.FALLBACK_CODE,
            activeMap = rvr1909,
            fallbackMap = emptyMap(),
            rawQuery = "espada de dos filos"
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.any { it.book == "Hebreos" && it.chapter == 4 && it.verse == 12 })

        // La segunda consulta reutiliza el snapshot precalculado en memoria (incluye acento circunflejo Melchîsedec)
        val secondResults = repo.searchVerses(
            activeVersionCode = BibleJsonRepository.FALLBACK_CODE,
            activeMap = rvr1909,
            fallbackMap = emptyMap(),
            rawQuery = "melchisedec"
        )
        assertTrue(secondResults.any { it.book == "Hebreos" })
    }

    @Test
    fun `RevelacionViewModel preserves tab, Bible position, and Compare selection in SavedStateHandle`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        vm1.selectTab(com.example.data.AppTab.COMPARAR_VERSICULO)
        vm1.selectCompareBook("Salmos")
        vm1.selectCompareChapter(23)
        vm1.selectCompareVerse(1)
        vm1.setCompareViewMode(com.example.data.CompareViewMode.PARALLEL)
        vm1.setHighlightCompareDifferences(false)
        vm1.selectBook("Romanos")
        vm1.selectChapter(8)

        // Simula recreación manteniendo el SavedStateHandle
        val vm2 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.COMPARAR_VERSICULO, vm2.activeTab.value)
        assertEquals("Salmos", vm2.compareBook.value)
        assertEquals(23, vm2.compareChapter.value)
        assertEquals(1, vm2.compareVerse.value)
        assertEquals(com.example.data.CompareViewMode.PARALLEL, vm2.compareViewMode.value)
        assertFalse(vm2.highlightCompareDifferences.value)
        assertEquals("Romanos", vm2.selectedBook.value)
        assertEquals(8, vm2.selectedChapter.value)
    }

    @Test
    fun `numerology catalog contains all 20 biblical numbers, valid RVR1909 citations, and exact-first numeric filtering`() = runBlocking {
        val catalog = com.example.data.BibleNumerologyCatalog
        val expectedNumbers = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 14, 24, 30, 40, 50, 70, 144, 666, 1000)
        assertEquals(expectedNumbers, catalog.entries.map { it.number })
        assertEquals(listOf(1, 3, 4, 6, 7, 8, 10, 12, 40, 70), catalog.quickAccessNumbers)
        assertTrue(catalog.disclaimerText.contains("no promueve adivinación", ignoreCase = true))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val rvr1909 = BibleJsonRepository(context).loadFallbackRvr1909()
        catalog.entries.forEach { entry ->
            assertTrue(entry.symbolicMeaning.isNotBlank())
            assertTrue(entry.oldTestamentUsage.isNotBlank())
            assertTrue(entry.newTestamentUsage.isNotBlank())
            assertTrue(entry.keyRefs.isNotEmpty())
            entry.keyRefs.forEach { ref ->
                val parsed = BibleCatalog.parsePassageStart(ref)
                assertNotNull("Failed to parse numerology citation '$ref'", parsed)
                val vNum = parsed?.verse ?: 1
                val verseText = rvr1909[parsed!!.book]?.get(parsed.chapter)?.get(vNum)
                assertTrue("Citation '$ref' missing in bundled RVR1909", !verseText.isNullOrBlank())
            }
        }

        // Coincidencia exacta primero (7 -> [7, 70])
        assertEquals(listOf(7, 70), catalog.filter("7").map { it.number })
        assertEquals(listOf(12), catalog.filter("12").map { it.number })
        assertEquals(listOf(40), catalog.filter("40").map { it.number })
        // Número sin registro produce lista vacía
        assertTrue(catalog.filter("77").isEmpty())
        assertTrue(catalog.filter("999").isEmpty())
        assertEquals(20, catalog.filter("").size)
    }

    @Test
    fun `RevelacionViewModel saves numerology search and opens numerology citation in Biblia`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        vm1.selectTab(com.example.data.AppTab.NUMEROLOGIA_BIBLICA)
        vm1.updateNumerologyQuery("12abc")
        assertEquals("12", vm1.numerologyQuery.value)

        val vm2 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.NUMEROLOGIA_BIBLICA, vm2.activeTab.value)
        assertEquals("12", vm2.numerologyQuery.value)

        vm2.openBibleReferenceFromNumerology("Apocalipsis 21:12-14")
        assertEquals(com.example.data.AppTab.BIBLIA, vm2.activeTab.value)
        assertEquals("Apocalipsis", vm2.selectedBook.value)
        assertEquals(21, vm2.selectedChapter.value)
        assertEquals(12, vm2.selectedVerseNumber.value)
    }

    @Test
    fun `commentary catalog resolves RVR1960 texts, extracts Hebreos 4_12 keyword chips, validates Strong codes, and filters case-insensitively`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)
        val rvr1960Option = BibleCatalog.defaultVersions.first { it.code == "RVR1960" }
        val rvr1960Map = repo.loadVersion(rvr1960Option)
        val rvr1909Map = repo.loadFallbackRvr1909()

        val previewState = com.example.ui.ActiveBiblePreviewState(
            selectedVersionCode = "RVR1960",
            activeMap = rvr1960Map,
            fallbackMap = rvr1909Map
        )

        val resolved = com.example.data.BibleCommentaryCatalog.resolveEntries(previewState)
        assertTrue(resolved.size >= 15)
        assertEquals("RVR1960", resolved.first { it.entry.id == "hebreos_4_12" }.versionCode)
        assertEquals("RVR1960", resolved.first { it.entry.id == "efesios_6_17" }.versionCode)
        assertEquals("RVR1960", resolved.first { it.entry.id == "juan_3_16" }.versionCode)
        resolved.forEach { item ->
            val parsed = item.entry.parsedCanonical
            val hasRvr1960 = parsed != null &&
                rvr1960Map[parsed.book]?.get(parsed.chapter)?.containsKey(parsed.verse ?: 1) == true
            val expectedCode = if (hasRvr1960) "RVR1960" else BibleJsonRepository.FALLBACK_CODE
            assertEquals(expectedCode, item.versionCode)
            assertTrue(item.verseText.isNotBlank())
            assertTrue(item.entry.phraseNotes.isNotEmpty())
            item.entry.strongCodes.forEach { code ->
                assertTrue(
                    "Strong code $code missing from StrongLexicon",
                    com.example.data.StrongLexicon.entries.any { it.code == code }
                )
            }
            item.entry.phraseNotes.forEach { note ->
                note.strongCode?.let { code ->
                    assertTrue(
                        "Phrase Strong code $code missing from StrongLexicon",
                        com.example.data.StrongLexicon.entries.any { it.code == code }
                    )
                }
            }
        }

        val chips = com.example.data.BibleCommentaryCatalog.extractKeywordChips(resolved)
        val normChips = chips.map { com.example.data.SearchTextUtils.normalizeSingleWord(it) }
        assertTrue(normChips.containsAll(listOf("palabra", "viva", "eficaz", "espada", "alma", "espiritu", "corazon")))

        // Búsqueda sin distinguir acentos ni mayúsculas tanto en versículo como en cuerpo del comentario
        val espadaMatches = com.example.data.BibleCommentaryCatalog.filter(resolved, "ESPADA")
        assertTrue(espadaMatches.any { it.entry.id == "hebreos_4_12" })
        assertTrue(espadaMatches.any { it.entry.id == "efesios_6_17" })

        val corazonMatches = com.example.data.BibleCommentaryCatalog.filter(resolved, "corazon")
        assertTrue(corazonMatches.any { it.entry.id == "hebreos_4_12" })

        val merismoMatches = com.example.data.BibleCommentaryCatalog.filter(resolved, "merismo")
        assertEquals(listOf("genesis_1_1"), merismoMatches.map { it.entry.id })

        assertTrue(com.example.data.BibleCommentaryCatalog.filter(resolved, "terminoinexistente123").isEmpty())
    }

    @Test
    fun `RevelacionViewModel preserves commentary tab and query and sends commentary to Notes`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        vm1.selectTab(com.example.data.AppTab.COMENTARIOS_BIBLICOS)
        vm1.updateCommentaryQuery("espíritu")

        val vm2 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.COMENTARIOS_BIBLICOS, vm2.activeTab.value)
        assertEquals("espíritu", vm2.commentaryQuery.value)

        val firstResolved = com.example.data.BibleCommentaryCatalog.resolveEntries(
            com.example.ui.ActiveBiblePreviewState()
        ).first()
        vm2.startNoteFromCommentary(firstResolved)
        assertEquals(com.example.data.AppTab.NOTAS, vm2.activeTab.value)
        assertTrue(vm2.noteDraft.value.titulo.contains("Hebreos 4:12"))
        assertTrue(vm2.noteDraft.value.contenido.contains("G3056"))
    }

    @Test
    fun `parseReference supports abbreviations, dots, commas, ranges, and compact notation while rejecting invalid inputs`() {
        val hebSpace = BibleCatalog.parseReference("heb 4 12")
        assertNotNull(hebSpace)
        assertEquals("Hebreos", hebSpace?.book)
        assertEquals(4, hebSpace?.chapter)
        assertEquals(12, hebSpace?.verse)

        val corRange = BibleCatalog.parseReference("1 Cor 13:4-7")
        assertNotNull(corRange)
        assertEquals("1 Corintios", corRange?.book)
        assertEquals(13, corRange?.chapter)
        assertEquals(4, corRange?.verse)
        assertEquals(7, corRange?.endVerse)

        val jnDot = BibleCatalog.parseReference("Jn 3.16")
        assertNotNull(jnDot)
        assertEquals("Juan", jnDot?.book)
        assertEquals(3, jnDot?.chapter)
        assertEquals(16, jnDot?.verse)

        val salDots = BibleCatalog.parseReference("Sal.23.1")
        assertNotNull(salDots)
        assertEquals("Salmos", salDots?.book)
        assertEquals(23, salDots?.chapter)
        assertEquals(1, salDots?.verse)

        val oneCo = BibleCatalog.parseReference("1Co 13:4")
        assertNotNull(oneCo)
        assertEquals("1 Corintios", oneCo?.book)
        assertEquals(13, oneCo?.chapter)
        assertEquals(4, oneCo?.verse)

        val jnCompact = BibleCatalog.parseReference("Jn3:16")
        assertNotNull(jnCompact)
        assertEquals("Juan", jnCompact?.book)
        assertEquals(3, jnCompact?.chapter)
        assertEquals(16, jnCompact?.verse)

        val hebComma = BibleCatalog.parseReference("Hebreos 4,12")
        assertNotNull(hebComma)
        assertEquals("Hebreos", hebComma?.book)
        assertEquals(4, hebComma?.chapter)
        assertEquals(12, hebComma?.verse)

        assertNull(BibleCatalog.parseReference("Judas 2"))
        assertNull(BibleCatalog.parseReference("espada"))
    }

    @Test
    fun `suggestReferences returns clickable canonical passages for partial book and chapter queries`() {
        val hebSuggestions = BibleCatalog.suggestReferences("heb")
        assertTrue(hebSuggestions.contains("Hebreos 4:12"))
        assertTrue(hebSuggestions.contains("Hebreos 11:1"))

        val corSuggestions = BibleCatalog.suggestReferences("1 cor")
        assertTrue(corSuggestions.any { it.startsWith("1 Corintios 13:4") })

        val salChapterSuggestions = BibleCatalog.suggestReferences("Sal 23")
        assertTrue(salChapterSuggestions.contains("Salmos 23:1"))

        val romSuggestions = BibleCatalog.suggestReferences("rom")
        assertTrue(romSuggestions.contains("Romanos 8:28"))

        assertTrue(BibleCatalog.suggestReferences("").isEmpty())
    }

    @Test
    fun `customs catalog covers all 6 categories, resolves all RVR1909 citations, and filters accent-insensitively`() = runBlocking {
        val catalog = com.example.data.BibleCustomsCatalog
        val entries = catalog.entries

        assertEquals(6, com.example.data.CustomsCategory.entries.size)
        com.example.data.CustomsCategory.entries.forEach { category ->
            assertTrue(
                "Missing customs entries for ${category.label}",
                entries.any { it.category == category }
            )
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val rvr1909 = BibleJsonRepository(context).loadFallbackRvr1909()
        entries.forEach { entry ->
            assertTrue(entry.summary.isNotBlank())
            assertTrue(entry.historicalCulturalContext.isNotBlank())
            assertTrue(entry.interpretiveRelevance.isNotBlank())
            assertTrue(entry.bibleRefs.isNotEmpty())
            entry.bibleRefs.forEach { ref ->
                val parsed = BibleCatalog.parsePassageStart(ref)
                assertNotNull("Failed to parsePassageStart('$ref') in ${entry.id}", parsed)
                val vNum = parsed?.verse ?: 1
                val verseText = rvr1909[parsed!!.book]?.get(parsed.chapter)?.get(vNum)
                assertTrue("Citation '$ref' missing in bundled RVR1909", !verseText.isNullOrBlank())
            }
        }

        assertTrue(catalog.filter("tzitzit", null).any { it.id == "tunicas_mantos_y_tzitzit" })
        assertTrue(catalog.filter("pascua", com.example.data.CustomsCategory.CULTO_FIESTAS).any { it.id == "pascua_pentecostes_tabernaculos" })
        assertTrue(catalog.filter("juan 2:6", null).any { it.id == "aceites_y_purificacion" })
        assertTrue(catalog.filter("consulta_inexistente_xyz", null).isEmpty())
    }

    @Test
    fun `RevelacionViewModel preserves customs state, handles range compare queries, and sends customs to Biblia and Notes`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        vm1.selectTab(com.example.data.AppTab.USOS_COSTUMBRES)
        vm1.updateCustomsQuery("desposorio")
        vm1.selectCustomsCategory(com.example.data.CustomsCategory.VIDA_FAMILIAR)
        vm1.selectCompareQuickReference("1 Cor 13:4-7")

        val vm2 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.USOS_COSTUMBRES, vm2.activeTab.value)
        assertEquals("desposorio", vm2.customsQuery.value)
        assertEquals(com.example.data.CustomsCategory.VIDA_FAMILIAR, vm2.selectedCustomsCategory.value)
        assertEquals("1 Corintios", vm2.compareBook.value)
        assertEquals(13, vm2.compareChapter.value)
        assertEquals(4, vm2.compareVerse.value)

        vm2.openBibleReferenceFromCustoms("Mateo 1:18-19")
        assertEquals(com.example.data.AppTab.BIBLIA, vm2.activeTab.value)
        assertEquals("Mateo", vm2.selectedBook.value)
        assertEquals(1, vm2.selectedChapter.value)
        assertEquals(18, vm2.selectedVerseNumber.value)

        val firstCustom = com.example.data.BibleCustomsCatalog.entries.first()
        vm2.startNoteFromCustoms(firstCustom)
        assertEquals(com.example.data.AppTab.NOTAS, vm2.activeTab.value)
        assertTrue(vm2.noteDraft.value.titulo.contains("Costumbres"))
        assertTrue(vm2.noteDraft.value.contenido.contains(firstCustom.interpretiveRelevance))
    }

    @Test
    fun `apocalipsis 3_20 parses from abbreviations, appears in suggestions and customs catalog, and opens in Compare`() = runBlocking {
        val apocAbbrev = BibleCatalog.parseReference("apoc 3 20")
        assertNotNull(apocAbbrev)
        assertEquals("Apocalipsis", apocAbbrev?.book)
        assertEquals(3, apocAbbrev?.chapter)
        assertEquals(20, apocAbbrev?.verse)

        val apocFull = BibleCatalog.parseReference("Apocalipsis 3:20")
        assertNotNull(apocFull)
        assertEquals("Apocalipsis", apocFull?.book)
        assertEquals(3, apocFull?.chapter)
        assertEquals(20, apocFull?.verse)

        val apocSuggestions = BibleCatalog.suggestReferences("apoc")
        assertTrue(apocSuggestions.contains("Apocalipsis 3:20"))

        val customsEntry = com.example.data.BibleCustomsCatalog.entries.firstOrNull {
            it.id == "pan_vino_comidas_comunidad"
        }
        assertNotNull(customsEntry)
        assertEquals(com.example.data.CustomsCategory.ALIMENTACION_VESTIMENTA, customsEntry?.category)
        assertTrue(customsEntry?.bibleRefs?.contains("Apocalipsis 3:20") == true)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val jsonRepo = BibleJsonRepository(context)
        val comparisonRepo = com.example.data.BibleComparisonRepository(jsonRepo)

        // Verifica normalización canónica cuando un JSON externo usa claves "Apoc." o "Revelation"
        comparisonRepo.registerVersionMap(
            "TEST_APOC",
            mapOf("Apoc." to mapOf(3 to mapOf(20 to "He aquí, yo estoy a la puerta y llamo.")))
        )
        comparisonRepo.registerVersionMap(
            "TEST_REV",
            mapOf("Revelation" to mapOf(3 to mapOf(20 to "Behold, I stand at the door, and knock.")))
        )
        val indexed = comparisonRepo.indexedVersions.value
        assertEquals(
            "He aquí, yo estoy a la puerta y llamo.",
            comparisonRepo.lookupVerse(indexed, "TEST_APOC", "Apocalipsis", 3, 20)
        )
        assertEquals(
            "Behold, I stand at the door, and knock.",
            comparisonRepo.lookupVerse(indexed, "TEST_REV", "Apocalipsis", 3, 20)
        )

        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val vm = com.example.ui.RevelacionViewModel(
            repository = app.revelacionRepository,
            bibleJsonRepository = jsonRepo,
            savedStateHandle = androidx.lifecycle.SavedStateHandle()
        )
        vm.openCompareReferenceFromCustoms("Apocalipsis 3:20")
        assertEquals(com.example.data.AppTab.COMPARAR_VERSICULO, vm.activeTab.value)
        assertEquals("Apocalipsis", vm.compareBook.value)
        assertEquals(3, vm.compareChapter.value)
        assertEquals(20, vm.compareVerse.value)

        // Al formatear para copiar sin texto cargado en traducciones faltantes, no incluye placeholders
        val copied = vm.formatComparisonForCopy()
        assertFalse(copied.contains("No disponible en", ignoreCase = true))
    }

    @Test
    fun `SearchTextUtils highlights multiple terms accent-insensitively and preserves short word boundaries`() {
        val style = androidx.compose.ui.text.SpanStyle(
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        val highlighted = com.example.data.SearchTextUtils.buildHighlightedTermsText(
            text = "La fe perfecta sin obras está muerta.",
            terms = listOf("fe", "obras"),
            exactPhrase = null,
            highlightStyle = style
        )
        assertEquals(2, highlighted.spanStyles.size)
        assertEquals(
            "fe",
            highlighted.text.substring(highlighted.spanStyles[0].start, highlighted.spanStyles[0].end)
        )
        assertEquals(
            "obras",
            highlighted.text.substring(highlighted.spanStyles[1].start, highlighted.spanStyles[1].end)
        )
    }

    @Test
    fun `BibleJsonRepository searchConcordance handles ALL_WORDS, ANY_WORD, EXACT_PHRASE, scopes, and counts`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BibleJsonRepository(context)
        val rvr1909 = repo.loadFallbackRvr1909()

        val exactPhrase = repo.searchConcordance(
            activeVersionCode = BibleJsonRepository.FALLBACK_CODE,
            activeMap = rvr1909,
            fallbackMap = emptyMap(),
            rawQuery = "palabra de Dios",
            mode = com.example.data.ConcordanceSearchMode.EXACT_PHRASE,
            scopeType = com.example.data.ConcordanceScopeType.NT,
            scopeBook = null
        )
        assertTrue(exactPhrase.matchedVersesCount > 0)
        assertTrue(exactPhrase.totalOccurrences >= exactPhrase.matchedVersesCount)
        assertTrue(exactPhrase.matches.all { BibleCatalog.bookSpec(it.verse.book)?.testament == Testament.NT })
        assertTrue(exactPhrase.matches.any { it.verse.book == "Hebreos" && it.verse.chapter == 4 && it.verse.verse == 12 })

        val allWordsBook = repo.searchConcordance(
            activeVersionCode = BibleJsonRepository.FALLBACK_CODE,
            activeMap = rvr1909,
            fallbackMap = emptyMap(),
            rawQuery = "fe obras",
            mode = com.example.data.ConcordanceSearchMode.ALL_WORDS,
            scopeType = com.example.data.ConcordanceScopeType.BOOK,
            scopeBook = "Santiago"
        )
        assertTrue(allWordsBook.matchedVersesCount > 0)
        assertEquals(1, allWordsBook.matchedBooksCount)
        assertTrue(allWordsBook.matches.all { it.verse.book == "Santiago" })

        val anyWordOt = repo.searchConcordance(
            activeVersionCode = BibleJsonRepository.FALLBACK_CODE,
            activeMap = rvr1909,
            fallbackMap = emptyMap(),
            rawQuery = "espada pacto",
            mode = com.example.data.ConcordanceSearchMode.ANY_WORD,
            scopeType = com.example.data.ConcordanceScopeType.OT,
            scopeBook = null
        )
        assertTrue(anyWordOt.matchedVersesCount > 10)
        assertTrue(anyWordOt.matches.all { BibleCatalog.bookSpec(it.verse.book)?.testament == Testament.OT })
    }

    @Test
    fun `BibleCommentaryCatalog smart suggestions differentiate Verse vs Word_Topic, resolve canonical queries, and group multiple authors`() {
        val resolved = com.example.data.BibleCommentaryCatalog.resolveEntries(
            com.example.ui.ActiveBiblePreviewState()
        )

        // Referencias con distintas abreviaturas/separadores/rangos
        val hebResolved = com.example.data.BibleCommentaryCatalog.filter(resolved, "heb 4 12")
        assertEquals(2, hebResolved.size)
        assertEquals(1, com.example.data.BibleCommentaryCatalog.groupByCanonicalPassage(hebResolved).size)

        val apocResolved = com.example.data.BibleCommentaryCatalog.filter(resolved, "Apoc 3.20")
        assertEquals(2, apocResolved.size)

        val corResolved = com.example.data.BibleCommentaryCatalog.filter(resolved, "1 Cor 13:4-7")
        assertEquals(2, corResolved.size)

        val graceMatches = com.example.data.BibleCommentaryCatalog.filter(resolved, "gracia")
        assertTrue(graceMatches.any { it.entry.id == "efesios_2_8_9" })

        val apocSuggestions = com.example.data.BibleCommentaryCatalog.buildSmartSuggestions(resolved, "Apoc 3.20")
        assertTrue(
            apocSuggestions.any {
                it.kind == com.example.data.CommentarySuggestionKind.VERSE &&
                    it.displayTitle == "Apocalipsis 3:20"
            }
        )

        val graceSuggestions = com.example.data.BibleCommentaryCatalog.buildSmartSuggestions(resolved, "gracia")
        assertTrue(
            graceSuggestions.any {
                it.kind == com.example.data.CommentarySuggestionKind.TOPIC_WORD &&
                    it.displayTitle.equals("Gracia", ignoreCase = true)
            }
        )
    }

    @Test
    fun `RevelacionViewModel Concordancia jumps to exact chapter and verse in Biblia and preserves SavedStateHandle`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        vm1.selectTab(com.example.data.AppTab.CONCORDANCIA)
        vm1.updateConcordanceQuery("espada")
        vm1.selectConcordanceMode(com.example.data.ConcordanceSearchMode.EXACT_PHRASE)
        vm1.selectConcordanceScopeBook("heb")

        val vm2 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.CONCORDANCIA, vm2.activeTab.value)
        assertEquals("espada", vm2.concordanceQuery.value)
        assertEquals(com.example.data.ConcordanceSearchMode.EXACT_PHRASE, vm2.concordanceMode.value)
        assertEquals(com.example.data.ConcordanceScopeType.BOOK, vm2.concordanceScopeType.value)
        assertEquals("Hebreos", vm2.concordanceScopeBook.value)

        val sampleMatch = com.example.data.ConcordanceMatch(
            verse = com.example.data.BibleVerse(
                book = "Hebreos",
                chapter = 4,
                verse = 12,
                textByVersion = mapOf("RVR1960" to "Porque la palabra de Dios es viva y eficaz...")
            ),
            versionCode = "RVR1960",
            occurrenceCount = 1,
            matchedTerms = listOf("espada")
        )
        vm2.openBibleReferenceFromConcordance(sampleMatch)
        assertEquals(com.example.data.AppTab.BIBLIA, vm2.activeTab.value)
        assertEquals("Hebreos", vm2.selectedBook.value)
        assertEquals(4, vm2.selectedChapter.value)
        assertEquals(12, vm2.selectedVerseNumber.value)
    }

    @Test
    fun `RevelacionViewModel global font size steps by 2sp, clamps 12 to 30, scales typography proportionally, and persists across tabs and restart`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        bibleRepo.setBibleFontSizeSp(BibleJsonRepository.DEFAULT_BIBLE_FONT_SIZE_SP)

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = androidx.lifecycle.SavedStateHandle()
        )
        assertEquals(18, vm1.bibleVerseFontSizeSp.value)

        vm1.decreaseBibleVerseFontSize()
        assertEquals(16, vm1.bibleVerseFontSizeSp.value)
        vm1.decreaseBibleVerseFontSize()
        assertEquals(14, vm1.bibleVerseFontSizeSp.value)
        vm1.decreaseBibleVerseFontSize()
        assertEquals(12, vm1.bibleVerseFontSizeSp.value)
        // Clamped at minimum 12
        vm1.decreaseBibleVerseFontSize()
        assertEquals(12, vm1.bibleVerseFontSizeSp.value)

        val minTypography = com.example.ui.theme.scaledTypography(12)
        assertEquals(12f, minTypography.bodyLarge.fontSize.value, 0.01f)
        assertEquals(12f * 1.55f, minTypography.bodyLarge.lineHeight.value, 0.05f)

        repeat(10) { vm1.increaseBibleVerseFontSize() }
        assertEquals(30, vm1.bibleVerseFontSizeSp.value)
        val maxTypography = com.example.ui.theme.scaledTypography(30)
        assertEquals(30f, maxTypography.bodyLarge.fontSize.value, 0.01f)
        assertEquals(30f * 1.55f, maxTypography.bodyLarge.lineHeight.value, 0.05f)
        assertTrue(maxTypography.bodyMedium.fontSize.value > 20f)
        assertTrue(maxTypography.titleMedium.fontSize.value > 24f)

        // Step down to 22 and switch sections/chapters
        repeat(4) { vm1.decreaseBibleVerseFontSize() }
        assertEquals(22, vm1.bibleVerseFontSizeSp.value)
        vm1.selectTab(com.example.data.AppTab.STRONG)
        assertEquals(22, vm1.bibleVerseFontSizeSp.value)
        vm1.selectTab(com.example.data.AppTab.TEOLOGIA)
        assertEquals(22, vm1.bibleVerseFontSizeSp.value)
        vm1.selectTab(com.example.data.AppTab.BIBLIA)
        vm1.selectBook("Salmos")
        vm1.selectChapter(23)
        assertEquals(22, vm1.bibleVerseFontSizeSp.value)

        // Fresh ViewModel & fresh SavedStateHandle simulates closing and reopening app
        val vmReopened = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = BibleJsonRepository(app),
            savedStateHandle = androidx.lifecycle.SavedStateHandle()
        )
        assertEquals(22, vmReopened.bibleVerseFontSizeSp.value)
    }

    @Test
    fun `BibleExtractCatalog covers all 66 books and extracts complete 6-card analysis for Hebreos 4_12 and Numeros 1_1`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val jsonRepo = BibleJsonRepository(context)
        val comparisonRepo = com.example.data.BibleComparisonRepository(jsonRepo)
        val rvr1909Option = com.example.data.BibleVersionOption(
            code = BibleJsonRepository.FALLBACK_CODE,
            name = "Reina-Valera 1909",
            description = "Offline",
            assetFileName = "rvr1909.json"
        )
        val allVersions = BibleCatalog.defaultVersions + rvr1909Option
        comparisonRepo.ensureLoaded(allVersions)
        val indexed = comparisonRepo.indexedVersions.value

        BibleCatalog.books.forEach { bookName ->
            val meta = com.example.data.BibleExtractBookMeta.forBook(bookName)
            assertTrue("Missing historicalEra for $bookName", meta.historicalEra.isNotBlank())
            assertTrue("Missing traditionalAuthor for $bookName", meta.traditionalAuthor.isNotBlank())
            assertTrue("Missing authorPurpose for $bookName", meta.authorPurpose.isNotBlank())
            assertTrue("Missing bookCrossRefs for $bookName", meta.bookCrossRefs.isNotEmpty())
        }

        val hebRef = BibleCatalog.parseReference("Hebreos 4:12")!!
        val hebAnalysis = com.example.data.BibleExtractCatalog.buildAnalysis(
            targetRef = hebRef,
            preferredVersionCode = "RVR1960",
            availableVersions = allVersions,
            indexedMaps = indexed,
            loadingChapterKeys = emptySet()
        )
        assertEquals("Hebreos 4:12", hebAnalysis.referenceLabel)
        assertTrue(hebAnalysis.comparisons.count { !it.text.isNullOrBlank() } >= 2)
        assertTrue(hebAnalysis.differingNormalizedWords.isNotEmpty())
        assertTrue(!hebAnalysis.authorshipDebate.isNullOrBlank())
        assertTrue(hebAnalysis.customsItems.isNotEmpty())
        assertTrue(hebAnalysis.phraseBreakdowns.isNotEmpty())
        assertTrue(hebAnalysis.immediateParagraphSense.contains("4:11") || hebAnalysis.immediateParagraphSense.contains("4:13"))
        assertTrue(hebAnalysis.strongCodes.isNotEmpty())
        assertTrue(hebAnalysis.crossReferences.isNotEmpty())

        com.example.data.ExtractCardId.entries.forEach { cardId ->
            val copied = com.example.data.BibleExtractCatalog.formatSectionForCopy(hebAnalysis, cardId)
            assertTrue(
                "Unexpected copy output for $cardId: $copied",
                copied.contains(cardId.title, ignoreCase = true) && copied.contains("Hebreos 4:12")
            )
        }

        val numRef = BibleCatalog.parseReference("num 1 1")!!
        val numAnalysis = com.example.data.BibleExtractCatalog.buildAnalysis(
            targetRef = numRef,
            preferredVersionCode = "RVR1960",
            availableVersions = allVersions,
            indexedMaps = indexed,
            loadingChapterKeys = emptySet()
        )
        assertEquals("Números 1:1", numAnalysis.referenceLabel)
        assertTrue(numAnalysis.activeVerseText.isNotBlank())
        assertTrue(numAnalysis.traditionalAuthor.contains("Moisés"))
        assertTrue(numAnalysis.crossReferences.isNotEmpty())
    }

    @Test
    fun `RevelacionViewModel Extraer starts empty, resolves suggestions and cards independently, and preserves SavedStateHandle`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm1 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        vm1.selectTab(com.example.data.AppTab.EXTRAER)
        assertEquals("", vm1.extractQuery.value)
        assertNull(vm1.extractAnalysis.value)
        assertTrue(vm1.expandedExtractCards.value.isEmpty())

        val suggestions = com.example.data.BibleExtractCatalog.suggestReferences("Heb 4:12")
        assertTrue(suggestions.contains("Hebreos 4:12"))

        vm1.selectExtractReference("heb 4 12")
        assertEquals("Hebreos 4:12", vm1.extractQuery.value)

        vm1.toggleExtractCard(com.example.data.ExtractCardId.COMPARAR)
        vm1.toggleExtractCard(com.example.data.ExtractCardId.REFERENCIA_BIBLICA)
        assertEquals(
            setOf(
                com.example.data.ExtractCardId.COMPARAR,
                com.example.data.ExtractCardId.REFERENCIA_BIBLICA
            ),
            vm1.expandedExtractCards.value
        )

        // Independent toggle closes only one card
        vm1.toggleExtractCard(com.example.data.ExtractCardId.COMPARAR)
        assertEquals(
            setOf(com.example.data.ExtractCardId.REFERENCIA_BIBLICA),
            vm1.expandedExtractCards.value
        )

        // Restore across configuration / SavedStateHandle recreation
        val vm2 = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.EXTRAER, vm2.activeTab.value)
        assertEquals("Hebreos 4:12", vm2.extractQuery.value)
        assertEquals(
            setOf(com.example.data.ExtractCardId.REFERENCIA_BIBLICA),
            vm2.expandedExtractCards.value
        )

        vm2.clearExtractSelection()
        assertEquals("", vm2.extractQuery.value)
        assertNull(vm2.extractAnalysis.value)
    }

    @Test
    fun `BibleExtractCatalog filterBooks and buildChapterVerseItems cover OT_NT and verse previews`() = runBlocking {
        assertEquals(66, com.example.data.BibleExtractCatalog.filterBooks(null, "").size)
        assertEquals(39, com.example.data.BibleExtractCatalog.filterBooks(com.example.data.Testament.OT, "").size)
        assertEquals(27, com.example.data.BibleExtractCatalog.filterBooks(com.example.data.Testament.NT, "").size)

        val numFiltered = com.example.data.BibleExtractCatalog.filterBooks(com.example.data.Testament.OT, "num")
        assertTrue(numFiltered.any { it.name == "Números" })
        val hebFiltered = com.example.data.BibleExtractCatalog.filterBooks(com.example.data.Testament.NT, "heb")
        assertEquals(listOf("Hebreos"), hebFiltered.map { it.name })

        val context = ApplicationProvider.getApplicationContext<Context>()
        val jsonRepo = BibleJsonRepository(context)
        val comparisonRepo = com.example.data.BibleComparisonRepository(jsonRepo)
        val rvr1909Option = com.example.data.BibleVersionOption(
            code = BibleJsonRepository.FALLBACK_CODE,
            name = "Reina-Valera 1909",
            description = "Offline",
            assetFileName = "rvr1909.json"
        )
        comparisonRepo.ensureLoaded(BibleCatalog.defaultVersions + rvr1909Option)
        val indexed = comparisonRepo.indexedVersions.value

        val hebChapter4 = com.example.data.BibleExtractCatalog.buildChapterVerseItems(
            book = "Hebreos",
            chapter = 4,
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        assertEquals(16, hebChapter4.size)
        val v12 = hebChapter4.first { it.verseNumber == 12 }
        assertTrue(!v12.previewText.isNullOrBlank())

        val abdias1 = com.example.data.BibleExtractCatalog.buildChapterVerseItems(
            book = "Abdías",
            chapter = 1,
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        assertEquals(21, abdias1.size)
        assertTrue(!abdias1.first().previewText.isNullOrBlank())
    }

    @Test
    fun `RevelacionViewModel Extraer Book-Chapter-Verse browser syncs bidirectionally with search and cross-references`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )

        vm.toggleExtractBrowserExpanded()
        vm.selectExtractBrowserTestament(com.example.data.Testament.OT)
        vm.selectExtractBrowserBook("Salmos")
        vm.selectExtractBrowserChapter(23)

        var latest = withTimeout(3000) {
            vm.extractBrowserState.first {
                it.isExpanded &&
                    it.selectedBook == "Salmos" &&
                    it.selectedChapter == 23 &&
                    it.step == com.example.data.ExtractBrowserStep.VERSES &&
                    it.chapterVerses.size >= 6
            }
        }
        assertTrue(latest.isExpanded)

        // Selecting a verse updates search bar, closes browser for reading space, and marks verse active
        vm.selectExtractBrowserVerse(1)
        latest = withTimeout(3000) {
            vm.extractBrowserState.first { !it.isExpanded && it.selectedVerse == 1 }
        }
        assertEquals("Salmos 23:1", vm.extractQuery.value)
        assertFalse(latest.isExpanded)
        assertEquals(1, latest.selectedVerse)

        // Selecting a reference via search or Card 6 cross-reference synchronizes the browser breadcrumb
        vm.selectExtractReference("Juan 3:16")
        latest = withTimeout(3000) {
            vm.extractBrowserState.first {
                it.selectedBook == "Juan" &&
                    it.selectedChapter == 3 &&
                    it.selectedVerse == 16
            }
        }
        assertEquals("Juan 3:16", vm.extractQuery.value)
        assertEquals(com.example.data.Testament.NT, latest.testamentFilter)

        // Clearing resets both search and browser route
        vm.clearExtractSelection()
        latest = withTimeout(3000) {
            vm.extractBrowserState.first {
                it.selectedBook == null &&
                    it.selectedChapter == null &&
                    it.selectedVerse == null &&
                    it.step == com.example.data.ExtractBrowserStep.BOOKS
            }
        }
        assertEquals("", vm.extractQuery.value)
    }

    @Test
    fun `Biblia hierarchical selection resets chapter and verse properly and preserves SavedStateHandle`() {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        val savedState = androidx.lifecycle.SavedStateHandle()

        val vm = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )

        assertEquals(66, BibleCatalog.allBooks.size)

        vm.selectBook("Salmos")
        assertEquals("Salmos", vm.selectedBook.value)
        assertEquals(1, vm.selectedChapter.value)
        assertEquals(1, vm.selectedVerseNumber.value)

        vm.selectChapter(23)
        assertEquals(23, vm.selectedChapter.value)
        assertEquals(1, vm.selectedVerseNumber.value)

        vm.selectVerse(4)
        assertEquals(4, vm.selectedVerseNumber.value)

        // Changing chapter resets verse back to 1
        vm.selectChapter(19)
        assertEquals(19, vm.selectedChapter.value)
        assertEquals(1, vm.selectedVerseNumber.value)

        // Selecting another book resets both chapter and verse to 1
        vm.selectBook("Juan")
        assertEquals("Juan", vm.selectedBook.value)
        assertEquals(1, vm.selectedChapter.value)
        assertEquals(1, vm.selectedVerseNumber.value)

        vm.selectChapter(3)
        vm.selectVerse(16)

        val restoredVm = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals("Juan", restoredVm.selectedBook.value)
        assertEquals(3, restoredVm.selectedChapter.value)
        assertEquals(16, restoredVm.selectedVerseNumber.value)
        assertEquals(6, BibleCatalog.verseCount("Salmos", 23))
    }

    @Test
    fun `Genesis 1 loads all 31 RVR1960 verses and ViewModel emits full chapters without 5-verse truncation`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        bibleRepo.initializeUnifiedIndex(BibleCatalog.defaultVersions)
        val rvr1960Option = BibleCatalog.defaultVersions.first { it.code == "RVR1960" }
        val rvr1960Map = bibleRepo.loadVersion(rvr1960Option)
        val genesis1 = rvr1960Map["Génesis"]?.get(1).orEmpty()
        assertEquals(31, genesis1.size)
        assertTrue(genesis1[31]?.contains("bueno en gran manera", ignoreCase = true) == true)

        val vm = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = androidx.lifecycle.SavedStateHandle()
        )

        suspend fun awaitFilteredVerses(
            book: String,
            chapter: Int,
            expectedSize: Int
        ): List<com.example.data.BibleVerse> = kotlinx.coroutines.coroutineScope {
            val deadline = System.currentTimeMillis() + 15_000L
            val collectorJob = launch(
                context = kotlinx.coroutines.Dispatchers.Unconfined,
                start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED
            ) {
                vm.filteredVerses.collect { }
            }
            try {
                while (true) {
                    org.robolectric.shadows.ShadowLooper.idleMainLooper()
                    val current = vm.filteredVerses.value
                    if (current.firstOrNull()?.book == book &&
                        current.firstOrNull()?.chapter == chapter &&
                        current.size == expectedSize
                    ) {
                        return@coroutineScope current
                    }
                    if (System.currentTimeMillis() > deadline) {
                        throw AssertionError(
                            "Timed out waiting for $book $chapter ($expectedSize verses); " +
                                "last=${current.firstOrNull()?.book} ${current.firstOrNull()?.chapter} size=${current.size}"
                        )
                    }
                    kotlinx.coroutines.delay(25)
                }
            } finally {
                collectorJob.cancel()
            }
            @Suppress("UNREACHABLE_CODE")
            emptyList()
        }

        // Hebreos 4 debe combinar los 16 versículos completos (1-11 de respaldo + 12-16 de RVR1960)
        val heb4 = awaitFilteredVerses("Hebreos", 4, 16)
        assertEquals((1..16).toList(), heb4.map { it.verse })
        assertEquals("RVR1960", heb4.first { it.verse == 12 }.activeVersionKey("RVR1960"))

        // Génesis 1 debe emitir todos los 31 versículos reales en RVR1960
        vm.selectBook("Génesis")
        val gen1 = awaitFilteredVerses("Génesis", 1, 31)
        assertEquals((1..31).toList(), gen1.map { it.verse })
        assertEquals(31, BibleCatalog.verseCount("Génesis", 1))
        assertTrue(gen1.all { it.activeVersionKey("RVR1960") == "RVR1960" })

        // Salmos 119 debe emitir todos los 176 versículos
        vm.selectBook("Salmos")
        vm.selectChapter(119)
        val ps119 = awaitFilteredVerses("Salmos", 119, 176)
        assertEquals((1..176).toList(), ps119.map { it.verse })
        assertEquals(176, BibleCatalog.verseCount("Salmos", 119))
    }

    @Test
    fun `BibleParallelsCatalog and RevelacionViewModel support abbreviated search, bidirectional parallels, active version previews, and error states`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<JasifaApplication>()
        if (com.google.firebase.FirebaseApp.getApps(app).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(app)
        }
        val repo = app.revelacionRepository
        val bibleRepo = BibleJsonRepository(app)
        bibleRepo.initializeUnifiedIndex(BibleCatalog.defaultVersions)
        val indexed = bibleRepo.indexedVersions.value

        // 1. Sugerencias con abreviaturas y vista previa del versículo en la versión activa
        val matSuggestions = com.example.data.BibleParallelsCatalog.suggestVerseMatches(
            rawQuery = "mt 28",
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        assertTrue(matSuggestions.any { it.reference == "Mateo 28:19" && it.previewText.isNotBlank() })

        val hebSuggestions = com.example.data.BibleParallelsCatalog.suggestVerseMatches(
            rawQuery = "heb 4 12",
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        val heb12Suggestion = hebSuggestions.firstOrNull { it.reference == "Hebreos 4:12" }
        assertNotNull(heb12Suggestion)
        assertEquals("RVR1960", heb12Suggestion?.versionCode)
        assertTrue(heb12Suggestion?.previewText?.contains("viva y eficaz", ignoreCase = true) == true)

        // 2. Resolución de paralelos directos y navegación bidireccional
        val mat2819 = com.example.data.BibleParallelsCatalog.buildParallelsLookup(
            referenceInput = "Mateo 28:19",
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        assertFalse(mat2819.hasInvalidFormat)
        assertEquals("Mateo 28:19", mat2819.selectedReference)
        assertTrue(mat2819.selectedVerseText.isNotBlank())
        assertTrue(mat2819.parallels.any {
            it.reference == "Marcos 16:15" &&
                it.relationType == com.example.data.ParallelRelationType.DIRECT_PARALLEL &&
                it.verseText.isNotBlank()
        })
        assertTrue(mat2819.parallels.any { it.reference == "Lucas 24:47" && it.verseText.isNotBlank() })

        val mar1615 = com.example.data.BibleParallelsCatalog.buildParallelsLookup(
            referenceInput = "Marcos 16:15",
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        assertTrue(mar1615.parallels.any { it.reference == "Mateo 28:19" })

        // 3. Manejo de formato inválido o cita fuera de rango
        val invalid = com.example.data.BibleParallelsCatalog.buildParallelsLookup(
            referenceInput = "LibroInexistente 99:1",
            preferredVersionCode = "RVR1960",
            indexedMaps = indexed
        )
        assertTrue(invalid.hasInvalidFormat)
        assertTrue(invalid.parallels.isEmpty())

        // 4. Flujo en RevelacionViewModel + SavedStateHandle + navegación al lector de Biblia
        val savedState = androidx.lifecycle.SavedStateHandle()
        val vm = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )

        vm.selectTab(com.example.data.AppTab.PARALELOS)
        vm.selectParallelsReference("jn 3 16")
        assertEquals("Juan 3:16", vm.parallelsQuery.value)

        val restoredVm = com.example.ui.RevelacionViewModel(
            repository = repo,
            bibleJsonRepository = bibleRepo,
            savedStateHandle = savedState
        )
        assertEquals(com.example.data.AppTab.PARALELOS, restoredVm.activeTab.value)
        assertEquals("Juan 3:16", restoredVm.parallelsQuery.value)

        restoredVm.openBibleReferenceFromParallels("Marcos 16:15")
        assertEquals(com.example.data.AppTab.BIBLIA, restoredVm.activeTab.value)
        assertEquals("Marcos", restoredVm.selectedBook.value)
        assertEquals(16, restoredVm.selectedChapter.value)
        assertEquals(15, restoredVm.selectedVerseNumber.value)

        restoredVm.clearParallelsSelection()
        assertEquals("", restoredVm.parallelsQuery.value)
    }
}
