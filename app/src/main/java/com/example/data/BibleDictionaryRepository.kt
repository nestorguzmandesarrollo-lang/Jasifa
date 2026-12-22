package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BibleDictionaryRepository(private val context: Context) {

    suspend fun loadEntries(): List<BibleDictionaryEntry> = withContext(Dispatchers.IO) {
        val base = BibleDictionaryCatalog.defaultEntries.associateBy {
            BibleDictionaryCatalog.normalizeForSearch(it.term)
        }.toMutableMap()

        runCatching {
            context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { reader ->
                val raw = reader.readText().removePrefix("\uFEFF").trim()
                if (raw.isNotEmpty()) {
                    parseJsonEntries(raw).forEach { custom ->
                        val key = BibleDictionaryCatalog.normalizeForSearch(custom.term)
                        if (key.isNotEmpty()) {
                            base[key] = custom
                        }
                    }
                }
            }
        }.onFailure { err ->
            // El archivo JSON en assets es opcional; las 50 entradas en Kotlin están siempre disponibles offline.
            Log.d(TAG, "Optional $ASSET_FILE_NAME not bundled or skipped: ${err.javaClass.simpleName}")
        }

        base.values.sortedBy { BibleDictionaryCatalog.normalizeForSearch(it.term) }
    }

    private fun parseJsonEntries(rawJson: String): List<BibleDictionaryEntry> {
        val array = when {
            rawJson.startsWith("[") -> JSONArray(rawJson)
            rawJson.startsWith("{") -> {
                val obj = JSONObject(rawJson)
                obj.optJSONArray("entries")
                    ?: obj.optJSONArray("entradas")
                    ?: obj.optJSONArray("diccionario")
                    ?: return emptyList()
            }
            else -> return emptyList()
        }

        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val term = obj.optString("term").ifBlank { obj.optString("termino") }.trim()
                val definition = obj.optString("definition").ifBlank { obj.optString("definicion") }.trim()
                if (term.isEmpty() || definition.isEmpty()) continue

                val categoryRaw = obj.optString("category").ifBlank { obj.optString("categoria") }.trim()
                val category = parseCategory(categoryRaw)
                val etymology = obj.optString("etymology").ifBlank { obj.optString("etimologia") }.trim()
                val strongCode = obj.optString("strongCode")
                    .ifBlank { obj.optString("codigoStrong") }
                    .trim()
                    .takeIf { it.isNotEmpty() }

                val refsArray = obj.optJSONArray("bibleRefs") ?: obj.optJSONArray("citas")
                val refs = buildList {
                    if (refsArray != null) {
                        for (j in 0 until refsArray.length()) {
                            val r = refsArray.optString(j).trim()
                            if (r.isNotEmpty()) add(r)
                        }
                    }
                }

                val kwArray = obj.optJSONArray("keywords") ?: obj.optJSONArray("palabrasClave")
                val keywords = buildList {
                    if (kwArray != null) {
                        for (j in 0 until kwArray.length()) {
                            val kw = kwArray.optString(j).trim()
                            if (kw.isNotEmpty()) add(kw)
                        }
                    }
                }

                val id = obj.optString("id").trim().ifBlank {
                    BibleDictionaryCatalog.normalizeForSearch(term).replace(Regex("[^a-z0-9]+"), "_")
                }

                add(
                    BibleDictionaryEntry(
                        id = id,
                        term = term,
                        category = category,
                        etymology = etymology,
                        definition = definition,
                        bibleRefs = refs,
                        strongCode = strongCode,
                        keywords = keywords
                    )
                )
            }
        }
    }

    private fun parseCategory(raw: String): DictionaryCategory {
        val norm = BibleDictionaryCatalog.normalizeForSearch(raw)
        return when {
            norm.contains("personaje") -> DictionaryCategory.PERSONAJES
            norm.contains("lugar") -> DictionaryCategory.LUGARES
            norm.contains("costumbre") || norm.contains("objeto") -> DictionaryCategory.COSTUMBRES
            else -> DictionaryCategory.CONCEPTOS
        }
    }

    private companion object {
        const val ASSET_FILE_NAME = "diccionario_biblico.json"
        const val TAG = "BibleDictRepo"
    }
}
