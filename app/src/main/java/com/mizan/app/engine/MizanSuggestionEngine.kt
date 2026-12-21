package com.mizan.app.engine

import android.content.Context
import com.mizan.app.R
import com.mizan.app.data.MizanQuote
import com.mizan.app.data.MizanRepository
import java.util.Calendar

data class AutoSuggestion(
    val quote: MizanQuote,
    val reason: String,
    val modeLabel: String,
    val nextPrayerLabel: String,
    val backgroundResId: Int,
    val styleVariant: Int
)

object MizanPrefs {
    private const val PREF_NAME = "mizan_auto_prefs"
    private const val KEY_AUTO_LOCK = "auto_lockscreen"
    private const val KEY_AUTO_HOME = "auto_homescreen"
    private const val KEY_AUTO_WIDGET = "auto_widget"
    private const val KEY_LAST_QUOTE_ID = "last_quote_id"
    private const val KEY_STYLE_VARIANT = "style_variant"
    private const val KEY_INTERVAL_HOURS = "interval_hours"

    private fun prefs(c: Context) = c.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isAutoLockEnabled(c: Context) = prefs(c).getBoolean(KEY_AUTO_LOCK, true)
    fun setAutoLockEnabled(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_AUTO_LOCK, v).apply()
    fun isAutoHomeEnabled(c: Context) = prefs(c).getBoolean(KEY_AUTO_HOME, false)
    fun setAutoHomeEnabled(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_AUTO_HOME, v).apply()
    fun isAutoWidgetEnabled(c: Context) = prefs(c).getBoolean(KEY_AUTO_WIDGET, true)
    fun setAutoWidgetEnabled(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_AUTO_WIDGET, v).apply()
    fun getIntervalHours(c: Context) = prefs(c).getLong(KEY_INTERVAL_HOURS, 3L)
    fun getLastQuoteId(c: Context) = prefs(c).getInt(KEY_LAST_QUOTE_ID, -1)
    fun setLastQuoteId(c: Context, id: Int) = prefs(c).edit().putInt(KEY_LAST_QUOTE_ID, id).apply()
    fun getStyleVariant(c: Context) = prefs(c).getInt(KEY_STYLE_VARIANT, 0)
    fun nextStyleVariant(c: Context): Int {
        val next = (getStyleVariant(c) + 1) % 4
        prefs(c).edit().putInt(KEY_STYLE_VARIANT, next).apply()
        return next
    }
}

object MizanSuggestionEngine {
    fun pickAutomaticSuggestion(context: Context, forceNext: Boolean = false): AutoSuggestion {
        val cal = Calendar.getInstance()
        val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val obPrayers = PrayerTimeCalculator.computeKemenagSchedule(cal).filter { it.obligatory }

        val nextPrayer = obPrayers.firstOrNull { it.totalMinutes > mins } ?: obPrayers.first()
        val diffMins = if (nextPrayer.totalMinutes > mins) {
            nextPrayer.totalMinutes - mins
        } else {
            (1440 - mins) + nextPrayer.totalMinutes
        }

        val (autoMode, reason) = when {
            diffMins <= 30 -> "sholat" to "Saran Otomatis · $diffMins menit menuju ${nextPrayer.name}"
            mins in obPrayers[0].totalMinutes until 480 -> "tilawah" to "Saran Otomatis · Awal Hari & Tilawah Pagi"
            mins in 480 until (obPrayers[1].totalMinutes - 15) -> "ikhtiar" to "Saran Otomatis · Fokus Ikhtiar Pagi"
            mins in (obPrayers[1].totalMinutes - 15) until (obPrayers[1].totalMinutes + 90) -> "sholat" to "Saran Otomatis · Jeda Dzuhur"
            mins in (obPrayers[1].totalMinutes + 90) until obPrayers[2].totalMinutes -> "zuhud" to "Saran Otomatis · Menjaga Hati"
            mins in obPrayers[2].totalMinutes until (obPrayers[3].totalMinutes + 30) -> "sholat" to "Saran Otomatis · Sore Menuju Maghrib"
            else -> "tilawah" to "Saran Otomatis · Muhasabah & Tilawah Malam"
        }

        val allQuotes = MizanRepository.loadQuotes(context)
        val lastId = MizanPrefs.getLastQuoteId(context)
        val variant = if (forceNext) MizanPrefs.nextStyleVariant(context) else MizanPrefs.getStyleVariant(context)

        val chosen = if (!forceNext && lastId > 0) {
            allQuotes.firstOrNull { it.id == lastId }
        } else null
            ?: allQuotes.filter { it.mode == autoMode && it.id != lastId }.ifEmpty { allQuotes }.random().also {
                MizanPrefs.setLastQuoteId(context, it.id)
            }

        val (modeLabel, bgRes) = when (chosen.mode) {
            "ikhtiar" -> "Ikhtiar & Itqan" to R.drawable.bg_flower
            "sholat" -> "Jeda Sholat" to R.drawable.bg_sajadah
            "zuhud" -> "Zuhud & Hati" to R.drawable.bg_masjid
            else -> "Tilawah & Malam" to R.drawable.bg_mushaf
        }

        val hrs = diffMins / 60
        val rem = diffMins % 60
        val countdown = if (hrs > 0) "${hrs}j ${rem}m lagi" else "$rem mnt lagi"
        val timeFmt = PrayerTimeCalculator.formatTime(context, nextPrayer.totalMinutes)

        return AutoSuggestion(
            quote = chosen,
            reason = reason,
            modeLabel = modeLabel,
            nextPrayerLabel = "${nextPrayer.name} $timeFmt · $countdown",
            backgroundResId = bgRes,
            styleVariant = variant
        )
    }
}
