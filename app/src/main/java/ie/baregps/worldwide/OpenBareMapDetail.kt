package ie.baregps.worldwide

enum class OpenBareMapDetail(
    val rawValue: String,
    val title: String,
    val layerIds: Set<String>,
    val layerPrefixes: Set<String> = emptySet(),
) {
    Hillshade("hillshade", "Hillshade", setOf("terrain-hillshade")),
    LandCover(
        "landCover", "Land Cover",
        setOf("landcover", "bog-texture", "bare-rock", "scree-and-shingle", "bare-rock-stipple", "scree-stipple"),
    ),
    Boundaries("boundaries", "Boundaries", setOf("administrative-boundaries", "county-boundaries", "local-boundaries")),
    MinorRoads("minorRoads", "Minor Roads", setOf("roads-casing-minor", "roads-minor"), setOf("roads-casing-minor", "roads-minor")),
    RoadNames("roadNames", "Road Names", setOf("road-labels")),
    RailwaysAndStations("railwaysAndStations", "Railways and Stations", setOf("railways", "station-labels"), setOf("railways")),
    FerryRoutes("ferryRoutes", "Ferry Routes", setOf("ferry-routes")),
    CyclingRoutes("cyclingRoutes", "Cycling Routes", setOf("cycling-routes")),
    HikingRoutes("hikingRoutes", "Hiking Routes", setOf("hiking-routes")),
    IslandNames("islandNames", "Island Names", setOf("island-labels")),
    WaterFeatureNames("waterFeatureNames", "Water-Feature Names", setOf("water-labels")),
    ;

    companion object {
        val defaultVisible: Set<OpenBareMapDetail> = setOf(
            Hillshade, LandCover, Boundaries, MinorRoads, RailwaysAndStations, HikingRoutes,
        )

        fun fromRaw(rawValue: String): OpenBareMapDetail? = entries.firstOrNull { it.rawValue == rawValue }
    }
}
