package ie.baregps.worldwide

import kotlin.math.pow
import kotlin.math.roundToInt

object CompassDamping {
    const val NONE = 0f
    const val HEAVY = 1f
    const val DEFAULT = 0.25f
    const val PREVIOUS_MAXIMUM = 0.5f
    const val MAX_PROGRESS = 100
    const val SCALE_VERSION = 2

    fun normalized(value: Float): Float =
        value.takeIf(Float::isFinite)?.coerceIn(NONE, HEAVY) ?: DEFAULT

    fun smoothingFactor(value: Float): Double =
        DEFAULT_SMOOTHING_FACTOR.pow((normalized(value) / DEFAULT).toDouble())

    fun progress(value: Float): Int =
        (normalized(value) * MAX_PROGRESS).roundToInt()

    fun fromProgress(progress: Int): Float =
        progress.coerceIn(0, MAX_PROGRESS).toFloat() / MAX_PROGRESS

    fun migratedLegacyValue(value: Float): Float =
        normalized(value / 2f)

    private const val DEFAULT_SMOOTHING_FACTOR = 0.18
}
