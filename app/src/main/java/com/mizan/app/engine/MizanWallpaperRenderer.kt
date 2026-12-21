package com.mizan.app.engine

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

object MizanWallpaperRenderer {

    fun renderWallpaperBitmap(
        context: Context,
        suggestion: AutoSuggestion,
        forLockScreen: Boolean = true
    ): Bitmap {
        val w = 1080
        val h = 2400
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // 1. Chiaroscuro background photo (center-crop)
        val rawBg = BitmapFactory.decodeResource(context.resources, suggestion.backgroundResId)
        if (rawBg != null) {
            val scale = maxOf(w.toFloat() / rawBg.width, h.toFloat() / rawBg.height)
            val dx = (w - rawBg.width * scale) / 2f
            val dy = (h - rawBg.height * scale) / 2f
            val matrix = Matrix().apply {
                postScale(scale, scale)
                postTranslate(dx, dy)
            }
            canvas.drawBitmap(rawBg, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
            rawBg.recycle()
        } else {
            canvas.drawColor(Color.parseColor("#090A0D"))
        }

        // 2. Editorial dark scrim for effortless readability
        val scrim = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(
                    Color.argb(135, 5, 6, 9),
                    Color.argb(95, 5, 6, 9),
                    Color.argb(225, 5, 6, 9)
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), scrim)

        val cardMargin = 72f
        val padX = 56f
        val padY = 52f
        val textWidth = (w - (cardMargin + padX) * 2).toInt()

        // 3. Text layouts
        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F2ECE1")
            textSize = 46f
            typeface = Typeface.SERIF
        }
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F2ECE1")
            textSize = 42f
            typeface = Typeface.SERIF
        }
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CFAF7E")
            textSize = 28f
            typeface = Typeface.SANS_SERIF
        }

        val arabicLayout = if (suggestion.quote.arabic.isNotBlank()) {
            StaticLayout.Builder.obtain(
                suggestion.quote.arabic, 0, suggestion.quote.arabic.length, arabicPaint, textWidth
            ).setAlignment(Layout.Alignment.ALIGN_OPPOSITE).setLineSpacing(10f, 1.15f).build()
        } else null

        val quoteText = "“${suggestion.quote.text}”"
        val quoteLayout = StaticLayout.Builder.obtain(
            quoteText, 0, quoteText.length, quotePaint, textWidth
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(10f, 1.15f).build()

        val refText = "— ${suggestion.quote.ref}"
        val refLayout = StaticLayout.Builder.obtain(
            refText, 0, refText.length, refPaint, textWidth
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        val contentHeight = (arabicLayout?.height?.plus(28) ?: 0) + quoteLayout.height + 34 + refLayout.height
        val cardHeight = contentHeight + padY * 2
        val cardTop = if (forLockScreen) h - cardHeight - 230f else (h - cardHeight) / 2f
        val cardRect = RectF(cardMargin, cardTop, w - cardMargin, cardTop + cardHeight)

        // 4. Frosted dark card container
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(155, 10, 12, 16)
        }
        val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(42, 242, 236, 225)
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardBgPaint)
        canvas.drawRoundRect(cardRect, 44f, 44f, cardStrokePaint)

        // 5. Draw Arabic, Quote, and Ref
        var curY = cardTop + padY
        canvas.save()
        canvas.translate(cardMargin + padX, curY)
        if (arabicLayout != null) {
            arabicLayout.draw(canvas)
            canvas.translate(0f, arabicLayout.height + 28f)
        }
        quoteLayout.draw(canvas)
        canvas.translate(0f, quoteLayout.height + 34f)
        refLayout.draw(canvas)
        canvas.restore()

        return bmp
    }
}
