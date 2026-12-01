package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak

class NearestHundredState {
    private val mutableLocalPeakIds = mutableSetOf<String>()

    var configuration: NearestHundredConfiguration? = null
        private set

    val localPeakIds: Set<String>
        get() = mutableLocalPeakIds

    val isConfigured: Boolean
        get() = configuration != null

    fun load(preferences: AppPreferences, peaks: List<Peak>) {
        configuration = preferences.loadNearestHundredConfiguration()
        refreshLocalPeakIds(peaks)
    }

    fun setReference(
        latitude: Double,
        longitude: Double,
        gridReference: String,
        sourceTitle: String,
        peaks: List<Peak>,
        preferences: AppPreferences,
    ) {
        setReference(NearestHundredConfiguration(latitude, longitude, gridReference, sourceTitle), peaks)
        preferences.saveNearestHundredConfiguration(configuration)
    }

    fun setReference(configuration: NearestHundredConfiguration, peaks: List<Peak>) {
        this.configuration = configuration
        refreshLocalPeakIds(peaks)
    }

    fun clear(preferences: AppPreferences) {
        configuration = null
        mutableLocalPeakIds.clear()
        preferences.saveNearestHundredConfiguration(null)
    }

    fun statusText(): String =
        NearestHundredDisplay.statusText(configuration)

    private fun refreshLocalPeakIds(peaks: List<Peak>) {
        mutableLocalPeakIds.clear()
        val current = configuration ?: return
        mutableLocalPeakIds += HillSelectionSets.nearestHundredIds(
            peaks = peaks,
            latitude = current.latitude,
            longitude = current.longitude,
        )
    }
}
