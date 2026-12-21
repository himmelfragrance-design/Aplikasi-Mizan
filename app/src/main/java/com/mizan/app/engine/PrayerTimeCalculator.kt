package com.mizan.app.engine

import android.content.Context
import android.text.format.DateFormat
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

data class ComputedPrayer(val name: String, val totalMinutes: Int, val obligatory: Boolean)
data class QiblaResult(val bearingDeg: Double, val distanceKm: Int)

object PrayerTimeCalculator {

    fun computeKemenagSchedule(
        cal: Calendar = Calendar.getInstance(),
        lat: Double = -6.2088,
        lon: Double = 106.8456,
        tzHours: Double = TimeZone.getDefault().getOffset(cal.timeInMillis) / 3600000.0
    ): List<ComputedPrayer> {
        var y = cal.get(Calendar.YEAR)
        var m = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        if (m <= 2) { y -= 1; m += 12 }
        val a = y / 100
        val b = 2 - a + a / 4
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
        val d = jd - 2451545.0

        val g = Math.toRadians((357.529 + 0.98560028 * d) % 360.0)
        val q = (280.459 + 0.98564736 * d) % 360.0
        val l = Math.toRadians((q + 1.915 * sin(g) + 0.020 * sin(2 * g)) % 360.0)
        val e = Math.toRadians(23.439 - 0.00000036 * d)
        var ra = Math.toDegrees(atan2(cos(e) * sin(l), cos(l))) / 15.0
        ra = (ra + 24.0) % 24.0
        val decl = asin(sin(e) * sin(l))
        var eqt = q / 15.0 - ra
        if (eqt > 12.0) eqt -= 24.0
        if (eqt < -12.0) eqt += 24.0

        val dhuhr = 12.0 + tzHours - lon / 15.0 - eqt
        val latR = Math.toRadians(lat)

        fun hourAngle(altDeg: Double): Double {
            val cosH = (sin(Math.toRadians(altDeg)) - sin(latR) * sin(decl)) / (cos(latR) * cos(decl))
            return Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0))) / 15.0
        }

        val fajr = dhuhr - hourAngle(-20.0)
        val sunrise = dhuhr - hourAngle(-0.833)
        val asrAlt = Math.toDegrees(atan(1.0 / (1.0 + tan(abs(latR - decl)))))
        val asr = dhuhr + hourAngle(asrAlt)
        val maghrib = dhuhr + hourAngle(-0.833)
        val isha = dhuhr + hourAngle(-18.0)

        fun slot(name: String, hours: Double, ihtiyat: Int, ob: Boolean): ComputedPrayer {
            val mins = ((hours * 60.0).roundToInt() + ihtiyat + 1440) % 1440
            return ComputedPrayer(name, mins, ob)
        }

        return listOf(
            slot("Subuh", fajr, 2, true),
            slot("Terbit", sunrise, 0, false),
            slot("Dzuhur", dhuhr, 2, true),
            slot("Ashar", asr, 2, true),
            slot("Maghrib", maghrib, 2, true),
            slot("Isya", isha, 2, true)
        )
    }

    fun formatTime(context: Context, totalMinutes: Int): String {
        val h24 = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        return if (DateFormat.is24HourFormat(context)) {
            "%02d:%02d".format(h24, m)
        } else {
            val ampm = if (h24 >= 12) "PM" else "AM"
            val h12 = if (h24 % 12 == 0) 12 else h24 % 12
            "%d:%02d %s".format(h12, m, ampm)
        }
    }

    fun computeQibla(lat: Double = -6.2088, lon: Double = 106.8456): QiblaResult {
        val kLat = Math.toRadians(21.4225)
        val kLon = Math.toRadians(39.8262)
        val lat1 = Math.toRadians(lat)
        val lon1 = Math.toRadians(lon)
        val dLon = kLon - lon1
        val bearing = (Math.toDegrees(atan2(sin(dLon), cos(lat1) * tan(kLat) - sin(lat1) * cos(dLon))) + 360.0) % 360.0
        val a = sin((kLat - lat1) / 2).pow(2) + cos(lat1) * cos(kLat) * sin(dLon / 2).pow(2)
        val dist = (6371.0 * 2.0 * asin(sqrt(a))).roundToInt()
        return QiblaResult(bearing, dist)
    }
}
