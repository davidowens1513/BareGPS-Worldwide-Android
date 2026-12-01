package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineRegion
import java.util.Locale

data class GoToTarget(
    val title: String,
    val subtitle: String,
    val coordinate: LatLng,
    val showsMapMarker: Boolean = false,
)

data class BreadcrumbPoint(val coordinate: LatLng, val timestampMillis: Long)

data class RecordingSummary(
    val distanceMeters: Double,
    val ascentMeters: Double,
    val descentMeters: Double,
    val currentElevationMeters: Double?,
)

data class RecordingAction(val title: String, val enabled: Boolean, val color: Int, val onClick: () -> Unit)

data class ClassificationSection(val title: String, val options: List<FilterOption>)

data class MarkerColorOption(val id: String, val title: String)

data class NearestHundredConfiguration(
    val latitude: Double,
    val longitude: Double,
    val gridReference: String,
    val sourceTitle: String,
)

data class OpenBareMapSourceMetadata(
    val sourceName: String,
    val minZoom: Int,
    val maxZoom: Int,
    val bounds: String,
    val extension: String,
)

enum class RailIcon {
    Search,
    Pin,
    Question,
    Gear,
    Folder,
    Filter,
    Records,
    Drive,
    Play,
    Weather,
    Layers,
    Scope,
    North,
}

enum class MapOrientationMode(val raw: String, val title: String, val description: String) {
    NorthUp("northUp", "North Up", "Map stays north-up. Your position marker shows direction."),
    HeadsUp("headsUp", "Heads Up", "Map rotates toward your heading while follow mode is active.");

    companion object {
        fun fromRaw(raw: String?): MapOrientationMode =
            entries.firstOrNull { it.raw == raw } ?: NorthUp
    }
}

enum class StartPlaceRouteLengthFilter(val raw: String, val title: String, val minimumLengthMeters: Double?) {
    Off("off", "Off", null),
    Minimum1000("minimum1000", "1 km", 1_000.0),
    Minimum2000("minimum2000", "2 km", 2_000.0),
    Minimum3000("minimum3000", "3 km", 3_000.0),
    Minimum5000("minimum5000", "5 km", 5_000.0);

    companion object {
        fun fromRaw(raw: String?): StartPlaceRouteLengthFilter =
            entries.firstOrNull { it.raw == raw } ?: Off
    }
}

enum class CacheDetailLevel(val raw: String, val title: String, val minZoom: Double, val maxZoom: Double) {
    Light("light", "Light", 8.0, 12.0),
    Standard("standard", "Standard", 8.0, 14.0),
    Deep("deep", "Deep", 8.0, 16.0);

    companion object {
        fun fromRaw(raw: String?): CacheDetailLevel =
            entries.firstOrNull { it.raw == raw } ?: Standard
    }
}

enum class TrackRecordingQuality(
    val raw: String,
    val title: String,
    val description: String,
    val minimumDistanceMeters: Float,
    val maximumSamplingIntervalMillis: Long,
    val minimumTimedSampleDistanceMeters: Float,
) {
    Saver("saver", "Saver", "Fewer track points. Best for longer battery life.", 12f, 10_000L, 5f),
    Standard("standard", "Standard", "Balanced detail for normal walking.", 7f, 6_000L, 3f),
    Detail("detail", "Detail", "Most track detail. Best for steeper or more complex ground.", 5f, 4_000L, 2f);

    companion object {
        fun fromRaw(raw: String?): TrackRecordingQuality =
            entries.firstOrNull { it.raw == raw } ?: Standard

        fun fromPolicy(
            minimumDistanceMeters: Float,
            maximumSamplingIntervalMillis: Long,
            minimumTimedSampleDistanceMeters: Float,
        ): TrackRecordingQuality =
            entries.firstOrNull { quality ->
                quality.minimumDistanceMeters == minimumDistanceMeters &&
                    quality.maximumSamplingIntervalMillis == maximumSamplingIntervalMillis &&
                    quality.minimumTimedSampleDistanceMeters == minimumTimedSampleDistanceMeters
            } ?: Standard
    }
}

enum class FilterSchema(val raw: String, val title: String) {
    Classification("classification", "Classification"),
    Height("height", "Height");

    companion object {
        fun fromRaw(raw: String?): FilterSchema =
            entries.firstOrNull { it.raw == raw } ?: Classification
    }
}

enum class CachedAreaStatus(val raw: String, val title: String) {
    Ready("ready", "Ready"),
    Downloading("downloading", "Downloading"),
    Partial("partial", "Partial"),
    Failed("failed", "Failed"),
}

data class OfflinePackContext(val id: String, val name: String, val detailLevel: CacheDetailLevel)

data class CachedOfflineArea(
    val id: String,
    val name: String,
    val detailLevel: CacheDetailLevel,
    val bounds: LatLngBounds,
    val status: CachedAreaStatus,
    val byteCount: Long,
    val statusMessage: String?,
    val region: OfflineRegion?,
)

data class RasterTileCoordinate(val zoom: Int, val column: Int, val row: Int)

data class GpxWaypoint(val name: String, val coordinate: LatLng)

data class GpxImport(
    val waypoints: List<GpxWaypoint>,
    val trackSegments: List<List<LatLng>>,
    val encounteredContent: Boolean,
)

data class SavedGpxSummary(val distanceMeters: Double, val durationMillis: Long, val ascentMeters: Double)

data class SavedWaypoint(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long,
) {
    val coordinate: LatLng get() = LatLng(latitude, longitude)
}

data class WaypointCollection(
    val id: String,
    val name: String,
    val waypoints: List<SavedWaypoint>,
)

enum class SearchKind { Hill, Start, Place }

data class IrelandPlace(
    val name: String,
    val irishName: String,
    val county: String,
    val latitude: Double,
    val longitude: Double,
) {
    val coordinate: LatLng get() = LatLng(latitude, longitude)
    val subtitle: String get() = listOf("Place", county).filter { it.isNotBlank() }.joinToString(" • ")
    val searchableText: String get() = listOf(name, irishName, county).joinToString(" ").lowercase(Locale.getDefault())
}

data class SearchSuggestion(
    val title: String,
    val subtitle: String,
    val kind: SearchKind,
    val coordinate: LatLng,
    val peak: Peak? = null,
    val start: StartPlace? = null,
    val place: IrelandPlace? = null,
)

data class FilterOption(val code: String, val title: String, val count: Int)

data class HeightBandOption(val id: String, val title: String, val includes: (Peak) -> Boolean) {
    var count: Int = 0
}
