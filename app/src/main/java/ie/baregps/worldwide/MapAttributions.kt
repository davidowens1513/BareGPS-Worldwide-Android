package ie.baregps.worldwide

object MapAttributions {
    fun dialogParagraphs(layerName: String): List<String> = when (layerName) {
        "OpenBareMap" -> listOf(
            "Map rendering: MapLibre.",
            "Map data: © OpenStreetMap contributors. OpenStreetMap data is available under the Open Database Licence.",
            "Terrain Tiles / Mapzen composite elevation: Copernicus EU-DEM, USGS and NOAA.",
            "OpenBareMap 2.0: offline all-Ireland map, 20 m contours, Open Sans glyphs and bundled cartography. Source and font notices are included with the map resources.",
        )
        "OpenTopo" -> listOf(
            "Map rendering: MapLibre.",
            "Map data: © OpenStreetMap contributors, SRTM.",
            "Map style: © OpenTopoMap (CC-BY-SA).",
        )
        "OpenStreetMap" -> listOf(
            "Map rendering: MapLibre.",
            "Map data and standard map tiles: © OpenStreetMap contributors.",
        )
        "Satellite" -> listOf(
            "Map rendering: MapLibre.",
            "Satellite imagery sources: Esri, Maxar, Earthstar Geographics, USDA, USGS.",
        )
        else -> listOf(
            "Map rendering: MapLibre.",
            layerText(layerName),
        )
    }

    fun layerText(layerName: String): String = when (layerName) {
        "OpenBareMap" -> "© OpenStreetMap contributors | Terrain Tiles / Mapzen, Copernicus EU-DEM, USGS, NOAA | OpenBareMap 2.0"
        "OpenStreetMap" -> "© OpenStreetMap contributors"
        "Satellite" -> "Sources: Esri, Maxar, Earthstar Geographics, USDA, USGS"
        else -> "Map data: © OpenStreetMap contributors, SRTM | Map style: ©\nOpenTopoMap (CC-BY-SA)"
    }
}
