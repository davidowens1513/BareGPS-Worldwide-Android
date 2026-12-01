package ie.baregps.worldwide

object MapLayerDisplay {
    val choices: List<String> = listOf("OpenTopo", "OpenBareMap", "OpenStreetMap", "Satellite")

    fun title(layerName: String, openBareMapTitle: String = "OpenBareMap"): String = when (layerName) {
        "OpenTopo" -> "OpenTopoMap"
        "OpenBareMap" -> openBareMapTitle
        else -> layerName
    }

    fun currentDescription(selectedLayerName: String, coveringRegionTitle: String?): String = when {
        selectedLayerName != "OpenBareMap" -> "Current: ${title(selectedLayerName)}"
        coveringRegionTitle != null -> "Showing: OpenBareMap — $coveringRegionTitle\nDownloaded regions switch automatically as you pan."
        else -> "Showing: OpenTopoMap (fallback)\nNo downloaded OpenBareMap covers this area. OpenTopoMap availability varies by area and zoom."
    }

    fun openBareMapTitle(hasInstalledRegions: Boolean, selectedLayerName: String, coveringRegionTitle: String?): String = when {
        !hasInstalledRegions -> "OpenBareMap — Choose Download"
        selectedLayerName == "OpenBareMap" && coveringRegionTitle == null -> "OpenBareMap — using OpenTopoMap fallback"
        coveringRegionTitle != null -> "OpenBareMap — $coveringRegionTitle"
        else -> "OpenBareMap — Auto-select downloaded regions"
    }
}
