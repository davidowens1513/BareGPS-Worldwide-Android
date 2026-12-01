package ie.baregps.worldwide

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

object ScaleBarMath {
    fun niceScaleDistance(rawMeters: Double): Double {
        if (rawMeters <= 0.0 || rawMeters.isNaN()) return 100.0
        val exponent = floor(log10(rawMeters)).toInt()
        val base = 10.0.pow(exponent)
        val normalized = rawMeters / base
        val nice = when {
            normalized >= 5.0 -> 5.0
            normalized >= 2.0 -> 2.0
            else -> 1.0
        }
        return nice * base
    }
}
