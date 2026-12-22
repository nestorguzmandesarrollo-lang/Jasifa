package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class CrossReferencesRepository(private val context: Context) {

    suspend fun loadEntries(): List<CrossReferenceHarmonyEntry> = withContext(Dispatchers.IO) {
        val merged = CrossReferencesCatalog.defaultEntries.associateBy { it.id }.toMutableMap()

        runCatching {
            context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { reader ->
                val raw = reader.readText().removePrefix("\uFEFF").trim()
                if (raw.isNotEmpty()) {
                    parseJsonEntries(raw).forEach { custom ->
                        merged[custom.id] = custom
                    }
                }
            }
        }.onFailure { err ->
            Log.d(TAG, "Optional $ASSET_FILE_NAME not bundled or skipped: ${err.javaClass.simpleName}")
        }

        merged.values.toList()
    }

    private fun parseJsonEntries(rawJson: String): List<CrossReferenceHarmonyEntry> {
        val array = when {
            rawJson.startsWith("[") -> JSONArray(rawJson)
            rawJson.startsWith("{") -> {
                val obj = JSONObject(rawJson)
                obj.optJSONArray("entries")
                    ?: obj.optJSONArray("referencias")
                    ?: obj.optJSONArray("armonias")
                    ?: return emptyList()
            }
            else -> return emptyList()
        }

        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val title = obj.optString("title").ifBlank { obj.optString("titulo") }.trim()
                val explanation = obj.optString("explanation")
                    .ifBlank { obj.optString("explicacion") }
                    .trim()
                val baseRef = obj.optString("baseRef")
                    .ifBlank { obj.optString("citaBase") }
                    .trim()
                if (title.isEmpty() || explanation.isEmpty() || baseRef.isEmpty()) continue

                val theme = obj.optString("theme").ifBlank { obj.optString("tema") }.trim()
                val categoryRaw = obj.optString("category").ifBlank { obj.optString("categoria") }.trim()
                val category = parseCategory(categoryRaw)

                val parallelsArray = obj.optJSONArray("parallelRefs") ?: obj.optJSONArray("pasajesParalelos")
                val parallelRefs = buildList {
                    if (parallelsArray != null) {
                        for (j in 0 until parallelsArray.length()) {
                            val r = parallelsArray.optString(j).trim()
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
                    CrossReferencesCatalog.normalizeForSearch(title).replace(Regex("[^a-z0-9]+"), "_")
                }

                add(
                    CrossReferenceHarmonyEntry(
                        id = id,
                        title = title,
                        theme = theme.ifBlank { category.label },
                        category = category,
                        explanation = explanation,
                        baseRef = baseRef,
                        parallelRefs = parallelRefs,
                        keywords = keywords
                    )
                )
            }
        }
    }

    private fun parseCategory(raw: String): CrossReferenceCategory {
        val norm = CrossReferencesCatalog.normalizeForSearch(raw)
        return when {
            norm.contains("evangelio") || norm.contains("armonia") -> CrossReferenceCategory.ARMONIA_EVANGELIOS
            norm.contains("at") || norm.contains("antiguo") -> CrossReferenceCategory.AT_EN_EL_NT
            norm.contains("reyes") || norm.contains("cronicas") -> CrossReferenceCategory.REYES_Y_CRONICAS
            else -> CrossReferenceCategory.REFERENCIAS_CRUZADAS
        }
    }

    private companion object {
        const val ASSET_FILE_NAME = "referencias_armonias.json"
        const val TAG = "CrossRefsRepo"
    }
}
