package ie.baregps.worldwide

object RecordingLocationPolicy {
    const val MAXIMUM_HORIZONTAL_ACCURACY_METERS = 25f
    const val PREFERRED_START_HORIZONTAL_ACCURACY_METERS = 15f
    const val MAXIMUM_START_HORIZONTAL_ACCURACY_METERS = 35f
    const val MAXIMUM_SETTLING_HORIZONTAL_ACCURACY_METERS = 18f
    const val MAXIMUM_VERTICAL_ACCURACY_METERS = 10f
    const val MINIMUM_ASCENT_INCREMENT_METERS = 6.0
    const val ELEVATION_SMOOTHING_WINDOW = 6
    const val START_SETTLING_WINDOW_MILLIS = 30_000L
    const val MAXIMUM_START_LOCATION_AGE_MILLIS = 30_000L
    const val BREADCRUMB_TRAIL_DURATION_MILLIS = 150_000L
    const val BREADCRUMB_TRAIL_MAXIMUM_LENGTH_METERS = 200.0
    const val BREADCRUMB_MINIMUM_DISTANCE_METERS = 2.0
    const val BREADCRUMB_MAXIMUM_HORIZONTAL_ACCURACY_METERS = 35f
    const val BREADCRUMB_STALE_SAMPLE_INTERVAL_MILLIS = 60_000L
    const val BREADCRUMB_STALE_SAMPLE_DISTANCE_METERS = 75.0
    const val SEGMENT_BREAK_GAP_MILLIS = 90_000L
    const val MAXIMUM_PLAUSIBLE_SPEED_METERS_PER_SECOND = 5.5
    const val SETTLING_MAXIMUM_PLAUSIBLE_SPEED_METERS_PER_SECOND = 2.5
    const val MINIMUM_JITTER_MULTIPLIER = 1.0f

    fun hasUsableRecordingAccuracy(
        horizontalAccuracyMeters: Float?,
        isFirstPoint: Boolean,
        recordingElapsedMillis: Long? = null,
        provider: String? = null,
    ): Boolean {
        if (provider != null && provider != android.location.LocationManager.GPS_PROVIDER) {
            return false
        }
        val accuracy = horizontalAccuracyMeters ?: return false
        val maximum = when {
            isFirstPoint -> MAXIMUM_START_HORIZONTAL_ACCURACY_METERS
            recordingElapsedMillis != null && recordingElapsedMillis <= START_SETTLING_WINDOW_MILLIS ->
                MAXIMUM_SETTLING_HORIZONTAL_ACCURACY_METERS
            else -> MAXIMUM_HORIZONTAL_ACCURACY_METERS
        }
        return accuracy <= maximum
    }

    fun hasUsableBreadcrumbAccuracy(horizontalAccuracyMeters: Float?): Boolean {
        val accuracy = horizontalAccuracyMeters ?: return false
        return accuracy >= 0f && accuracy <= BREADCRUMB_MAXIMUM_HORIZONTAL_ACCURACY_METERS
    }

    fun isImplausibleJump(
        distanceMeters: Double,
        timeSinceLastPointMillis: Long,
        minimumDistanceMeters: Float,
        maximumPlausibleSpeedMetersPerSecond: Double = MAXIMUM_PLAUSIBLE_SPEED_METERS_PER_SECOND,
    ): Boolean {
        if (timeSinceLastPointMillis <= 0L) return distanceMeters > minimumDistanceMeters
        val speedMetersPerSecond = distanceMeters / (timeSinceLastPointMillis / 1000.0)
        return speedMetersPerSecond > maximumPlausibleSpeedMetersPerSecond
    }

    fun maximumPlausibleSpeedMetersPerSecond(recordingElapsedMillis: Long?): Double =
        if (recordingElapsedMillis != null && recordingElapsedMillis <= START_SETTLING_WINDOW_MILLIS) {
            SETTLING_MAXIMUM_PLAUSIBLE_SPEED_METERS_PER_SECOND
        } else {
            MAXIMUM_PLAUSIBLE_SPEED_METERS_PER_SECOND
        }

    fun isFreshLocation(
        locationTimeMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        maximumAgeMillis: Long = MAXIMUM_START_LOCATION_AGE_MILLIS,
    ): Boolean {
        val ageMillis = (nowMillis - locationTimeMillis).coerceAtLeast(0L)
        return locationTimeMillis > 0L && ageMillis <= maximumAgeMillis
    }

    fun shouldAppendPoint(
        distanceFromLastPointMeters: Float,
        timeSinceLastPointMillis: Long,
        @Suppress("UNUSED_PARAMETER") hasMeaningfulAltitudeChange: Boolean,
        lastHorizontalAccuracyMeters: Float?,
        currentHorizontalAccuracyMeters: Float?,
        minimumDistanceMeters: Float,
        maximumSamplingIntervalMillis: Long,
        minimumTimedSampleDistanceMeters: Float,
    ): Boolean {
        val jitterFloor: Float = listOfNotNull(lastHorizontalAccuracyMeters, currentHorizontalAccuracyMeters)
            .maxOrNull()
            ?.times(MINIMUM_JITTER_MULTIPLIER)
            ?: minimumDistanceMeters
        val effectiveMinimumDistance = maxOf(minimumDistanceMeters, jitterFloor)
        val effectiveTimedDistance = maxOf(minimumTimedSampleDistanceMeters, jitterFloor)
        return distanceFromLastPointMeters >= effectiveMinimumDistance ||
            (
                timeSinceLastPointMillis >= maximumSamplingIntervalMillis &&
                    distanceFromLastPointMeters >= effectiveTimedDistance
                )
    }
}
