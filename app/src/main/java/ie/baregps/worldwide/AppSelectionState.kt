package ie.baregps.worldwide

class AppSelectionState {
    var cacheDetailLevel: CacheDetailLevel = CacheDetailLevel.Standard
        private set

    var trackRecordingQuality: TrackRecordingQuality = TrackRecordingQuality.Standard
        private set

    var summarySchema: FilterSchema = FilterSchema.Classification
        private set

    fun load(preferences: AppPreferences) {
        cacheDetailLevel = preferences.loadSelectedCacheDetailLevel()
        trackRecordingQuality = preferences.loadSelectedTrackRecordingQuality()
        summarySchema = preferences.loadSelectedSummarySchema()
    }

    fun selectCacheDetailLevel(level: CacheDetailLevel, preferences: AppPreferences) {
        cacheDetailLevel = level
        preferences.saveSelectedCacheDetailLevel(level)
    }

    fun selectTrackRecordingQuality(quality: TrackRecordingQuality, preferences: AppPreferences) {
        trackRecordingQuality = quality
        preferences.saveSelectedTrackRecordingQuality(quality)
    }

    fun selectSummarySchema(schema: FilterSchema, preferences: AppPreferences) {
        summarySchema = schema
        preferences.saveSelectedSummarySchema(schema)
    }
}
