package ie.baregps.worldwide.data

import java.util.Locale

data class Peak(
    val name: String,
    val mvIndex: String,
    val latitude: Double,
    val longitude: Double,
    val heightM: Double,
    val prominenceM: Double,
    val classification: String,
    val administrativeAreaName: String,
    val rangeName: String,
    val regionalSubdivisionName: String,
    val alternateHillName: String,
    val highpointAreaNames: String,
    val projectedEastingMeters: Double?,
    val projectedNorthingMeters: Double?,
) {
    val searchableText: String = listOf(
        name,
        alternateHillName,
        rangeName,
        administrativeAreaName,
        classification,
        regionalSubdivisionName,
        highpointAreaNames,
        mvIndex,
    ).joinToString(" ").lowercase(Locale.getDefault())
}

data class StartPlace(
    val startNumber: String,
    val nameOnMap: String,
    val longName: String,
    val gridReference: String,
    val latitude: Double,
    val longitude: Double,
    val heightM: Double?,
    val provider: StartPlaceProvider,
    val status: String,
    val parking: String,
    val nearbyHills: String,
) {
    val displayName: String = longName.ifBlank { nameOnMap }
    val searchableText: String = listOf(
        startNumber,
        nameOnMap,
        longName,
        gridReference,
        provider.title,
        status,
        parking,
        nearbyHills,
    ).joinToString(" ").lowercase(Locale.getDefault())
}

enum class StartPlaceProvider(val title: String) {
    MountainViews("MountainViews"),
    SportIreland("Sport Ireland"),
    Coillte("Coillte"),
    Outscape("Outscape NI"),
    Unknown("Unknown");

    companion object {
        fun fromRaw(raw: String): StartPlaceProvider = when (raw) {
            "mountainViews" -> MountainViews
            "sportIreland" -> SportIreland
            "coillte" -> Coillte
            "outscape" -> Outscape
            else -> Unknown
        }
    }
}

data class TrailOverview(
    val id: String,
    val name: String,
    val provider: StartPlaceProvider,
    val lengthMeters: Double?,
    val ascentMeters: Double?,
    val startLatitude: Double?,
    val startLongitude: Double?,
    val finishLatitude: Double?,
    val finishLongitude: Double?,
    val coordinateSegments: List<List<TrailCoordinate>> = emptyList(),
) {
    val searchableText: String = listOf(
        id,
        name,
        provider.title,
        lengthMeters?.toString().orEmpty(),
        ascentMeters?.toString().orEmpty(),
    ).joinToString(" ").lowercase(Locale.getDefault())
}

data class TrailCoordinate(
    val latitude: Double,
    val longitude: Double,
)

data class BareGpsData(
    val peaks: List<Peak>,
    val startPlaces: List<StartPlace>,
    val trails: List<TrailOverview>,
    val sportIrelandTrailIDByStartPlaceID: Map<String, String> = emptyMap(),
)
