package com.mizan.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.mizan.app.MainActivity
import com.mizan.app.R
import com.mizan.app.engine.AutoSuggestion
import com.mizan.app.engine.MizanSuggestionEngine

class MizanAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val suggestion = MizanSuggestionEngine.pickAutomaticSuggestion(context, forceNext = false)
        updateAllWidgets(context, suggestion)
    }

    companion object {
        fun updateAllWidgets(context: Context, suggestion: AutoSuggestion) {
            updateAllWidgetsDirect(
                context,
                suggestion.modeLabel,
                suggestion.nextPrayerLabel,
                suggestion.quote.arabic,
                suggestion.quote.text,
                suggestion.quote.ref
            )
        }

        fun updateAllWidgetsDirect(
            context: Context,
            modeLabel: String,
            prayerLabel: String,
            arabic: String,
            text: String,
            ref: String
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, MizanAppWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val openIntent = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.mizan_widget_layout)
                views.setTextViewText(R.id.widget_mode, modeLabel.uppercase())
                views.setTextViewText(R.id.widget_prayer, prayerLabel)
                views.setTextViewText(R.id.widget_arabic, arabic)
                views.setTextViewText(R.id.widget_quote, "“$text”")
                views.setTextViewText(R.id.widget_ref, "— $ref")
                views.setOnClickPendingIntent(R.id.widget_root, openIntent)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
