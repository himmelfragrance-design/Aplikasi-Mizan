package com.mizan.app

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.provider.Settings
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.Toast
import com.mizan.app.widget.MizanAppWidgetProvider
import com.mizan.app.worker.MizanAutoApplyWorker

class MainActivity : Activity(), SensorEventListener {

    private lateinit var webView: WebView
    private lateinit var sensorManager: SensorManager
    private var rotationSensor: Sensor? = null
    private var lastHeadingPushMs = 0L

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#090A0D")
        window.navigationBarColor = Color.parseColor("#090A0D")

        MizanAutoApplyWorker.schedulePeriodic(this)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#090A0D"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            addJavascriptInterface(MizanAndroidBridge(this@MainActivity), "AndroidMizan")
            loadUrl("file:///android_asset/mizan_app.html")
        }
        setContentView(webView)
    }

    override fun onResume() {
        super.onResume()
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val now = System.currentTimeMillis()
            if (now - lastHeadingPushMs < 120L) return
            lastHeadingPushMs = now
            val rotMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
            SensorManager.getOrientation(rotMatrix, orientation)
            val azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0)
            webView.post {
                webView.evaluateJavascript("window.onAndroidHeading && window.onAndroidHeading($azimuthDeg);", null)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    class MizanAndroidBridge(private val activity: Activity) {

        @JavascriptInterface
        fun applyWallpaperNow(surface: String, dataUrl: String) {
            try {
                val base64Part = dataUrl.substringAfter(",")
                val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return
                val wm = WallpaperManager.getInstance(activity)
                val flag = if (surface == "lockscreen") WallpaperManager.FLAG_LOCK else WallpaperManager.FLAG_SYSTEM
                wm.setBitmap(bmp, null, true, flag)
                bmp.recycle()
            } catch (e: Exception) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "Gagal menerapkan wallpaper: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JavascriptInterface
        fun updateWidgetNow(mode: String, prayer: String, arabic: String, text: String, ref: String) {
            MizanAppWidgetProvider.updateAllWidgetsDirect(activity, mode, prayer, arabic, text, ref)
        }

        @JavascriptInterface
        fun setRotationInterval(intervalKey: String) {
            MizanAutoApplyWorker.scheduleWithIntervalKey(activity, intervalKey)
        }

        @JavascriptInterface
        fun openScreenSaverSettings() {
            activity.runOnUiThread {
                try {
                    activity.startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
                } catch (_: Exception) {
                    Toast.makeText(activity, "Buka Setelan → Layar → Penghemat Layar (Screen Saver)", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
