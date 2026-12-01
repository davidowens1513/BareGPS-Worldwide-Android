package ie.baregps.worldwide

class MarkerColorState(
    private val defaultColor: (String) -> Int,
    private val paletteProvider: () -> List<Int> = AppPalette::markerColorPalette,
) {
    private val colorsByOptionId = mutableMapOf<String, Int>()

    fun load(preferences: AppPreferences, options: List<MarkerColorOption>) {
        colorsByOptionId.clear()
        options.forEach { option ->
            colorsByOptionId[option.id] = preferences.loadMarkerColor(option.id, defaultColor(option.id))
        }
    }

    fun color(optionId: String): Int =
        colorsByOptionId[optionId] ?: defaultColor(optionId)

    fun select(optionId: String, color: Int, preferences: AppPreferences) {
        colorsByOptionId[optionId] = color
        preferences.saveMarkerColor(optionId, color)
    }

    fun palette(): List<Int> =
        paletteProvider()
}
