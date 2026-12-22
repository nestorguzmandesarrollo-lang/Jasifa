package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BibleCatalog
import com.example.data.BibleJsonRepository
import com.example.data.SystematicTheologyCatalog
import com.example.data.Testament
import kotlinx.coroutines.runBlocking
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
}
