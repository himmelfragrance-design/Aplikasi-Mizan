package com.mizan.app.data

import android.content.Context
import org.json.JSONArray

data class MizanQuote(
    val id: Int,
    val mode: String,
    val sourceType: String,
    val grade: String,
    val ref: String,
    val arabic: String,
    val text: String,
    val tafsirId: String?
)

data class MizanTafsir(
    val id: String,
    val surah: String,
    val theme: String,
    val arabic: String,
    val translation: String,
    val summary: String,
    val reflection: String
)

object MizanRepository {
    @Volatile
    private var cachedQuotes: List<MizanQuote>? = null
    @Volatile
    private var cachedTafsirs: List<MizanTafsir>? = null

    fun loadQuotes(context: Context): List<MizanQuote> {
        cachedQuotes?.let { return it }
        val json = context.assets.open("mizan_quotes_500.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        val list = ArrayList<MizanQuote>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                MizanQuote(
                    id = o.getInt("id"),
                    mode = o.getString("mode"),
                    sourceType = o.getString("source_type"),
                    grade = o.getString("grade"),
                    ref = o.getString("ref"),
                    arabic = o.optString("arabic", ""),
                    text = o.getString("text"),
                    tafsirId = if (o.isNull("tafsir_id")) null else o.optString("tafsir_id")
                )
            )
        }
        cachedQuotes = list
        return list
    }

    fun loadTafsirs(context: Context): List<MizanTafsir> {
        cachedTafsirs?.let { return it }
        val json = context.assets.open("mizan_tafsir_12.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        val list = ArrayList<MizanTafsir>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                MizanTafsir(
                    id = o.getString("id"),
                    surah = o.getString("surah"),
                    theme = o.optString("theme", "Tafsir"),
                    arabic = o.getString("arabic"),
                    translation = o.getString("translation"),
                    summary = o.getString("tafsir_summary"),
                    reflection = o.getString("daily_reflection")
                )
            )
        }
        cachedTafsirs = list
        return list
    }
}
