package com.mizan.app.screensaver

import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.widget.TextView
import com.mizan.app.R
import com.mizan.app.engine.MizanSuggestionEngine

class MizanDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private val rotateRunnable = object : Runnable {
        override fun run() {
            bindSuggestion()
            handler.postDelayed(this, 60_000L) // Rotasi otomatis setiap 1 menit
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        setContentView(R.layout.mizan_dream_layout)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.post(rotateRunnable)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(rotateRunnable)
        super.onDreamingStopped()
    }

    private fun bindSuggestion() {
        val suggestion = MizanSuggestionEngine.pickAutomaticSuggestion(this, forceNext = true)
        findViewById<TextView>(R.id.dream_prayer)?.text = suggestion.nextPrayerLabel.uppercase()
        findViewById<TextView>(R.id.dream_arabic)?.text = suggestion.quote.arabic
        findViewById<TextView>(R.id.dream_quote)?.text = "“${suggestion.quote.text}”"
        findViewById<TextView>(R.id.dream_ref)?.text = "— ${suggestion.quote.ref}"
    }
}
