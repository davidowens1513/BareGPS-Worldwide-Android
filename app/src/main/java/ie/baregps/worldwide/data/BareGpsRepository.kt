package ie.baregps.worldwide.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStreamReader

object BareGpsRepository {
    fun load(context: Context): BareGpsData {
        val peaks = loadPeaks(context)
        val startPlaces = listOf(
            "MountainViewsStartPoints.json",
            "SportIrelandStartPoints.json",
            "CoillteStartPoints.json",
            "OutscapeTrailStartPoints.json",
        ).flatMap { loadStartPlaces(context, it) }
            .sortedWith(compareBy<StartPlace> { it.provider.ordinal }.thenBy { it.displayName })

        return BareGpsData(
            peaks = peaks,
            startPlaces = startPlaces,
            trails = loadTrailOverviewsLite(context),
            sportIrelandTrailIDByStartPlaceID = loadStringMap(context, "SportIrelandTrailIDByStartPlaceID.json"),
        )
    }

    private fun loadPeaks(context: Context): List<Peak> {
        val array = JSONArray(context.readAsset("RegionPeakDataset.json"))
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    Peak(
                        name = item.getString("name"),
                        mvIndex = item.optString("mvIndex"),
                        latitude = item.getDouble("latitude"),
                        longitude = item.getDouble("longitude"),
                        heightM = item.getDouble("heightM"),
                        prominenceM = item.getDouble("prominenceM"),
                        classification = item.optString("classification"),
                        administrativeAreaName = item.optString("administrativeAreaName"),
                        rangeName = item.optString("rangeName"),
                        regionalSubdivisionName = item.optString("regionalSubdivisionName"),
                        alternateHillName = item.optString("alternateHillName"),
                        highpointAreaNames = item.optString("highpointAreaNames"),
                        projectedEastingMeters = item.optNullableDouble("projectedEastingMeters"),
                        projectedNorthingMeters = item.optNullableDouble("projectedNorthingMeters"),
                    )
                )
            }
        }.sortedByDescending { it.heightM }
    }

    private fun loadStartPlaces(context: Context, assetName: String): List<StartPlace> {
        val array = JSONArray(context.readAsset(assetName))
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    StartPlace(
                        startNumber = item.optString("startNumber"),
                        nameOnMap = item.optString("nameOnMap"),
                        longName = item.optString("longName"),
                        gridReference = item.optString("gridReference"),
                        latitude = item.getDouble("latitude"),
                        longitude = item.getDouble("longitude"),
                        heightM = item.optNullableDouble("heightM"),
                        provider = StartPlaceProvider.fromRaw(item.optString("provider")),
                        status = item.optString("status"),
                        parking = item.optString("parking"),
                        nearbyHills = item.optString("nearbyHills"),
                    )
                )
            }
        }
    }

    private fun loadTrailOverviews(context: Context): List<TrailOverview> {
        return (
            loadCoillteTrailOverviews(context) +
                loadMappedTrailOverviews(context, "SportIrelandTrailSummaries.json", StartPlaceProvider.SportIreland) +
                loadMappedTrailOverviews(context, "OutscapeTrailSummaries.json", StartPlaceProvider.Outscape)
            ).sortedWith(
            compareByDescending<TrailOverview> { it.lengthMeters ?: 0.0 }
                .thenBy { it.provider.ordinal }
                .thenBy { it.name }
        )
    }

    private fun loadTrailOverviewsLite(context: Context): List<TrailOverview> {
        val array = JSONArray(context.readAsset("TrailSummariesLite.json"))
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    TrailOverview(
                        id = item.getString("id"),
                        name = item.optString("name"),
                        provider = StartPlaceProvider.fromRaw(item.optString("provider")),
                        lengthMeters = item.optNullableDouble("lengthMeters"),
                        ascentMeters = item.optNullableDouble("ascentMeters"),
                        startLatitude = item.optNullableDouble("startLatitude"),
                        startLongitude = item.optNullableDouble("startLongitude"),
                        finishLatitude = item.optNullableDouble("finishLatitude"),
                        finishLongitude = item.optNullableDouble("finishLongitude"),
                    )
                )
            }
        }.sortedWith(
            compareByDescending<TrailOverview> { it.lengthMeters ?: 0.0 }
                .thenBy { it.provider.ordinal }
                .thenBy { it.name }
        )
    }

    fun loadTrailDetail(context: Context, overview: TrailOverview): TrailOverview {
        if (overview.coordinateSegments.isNotEmpty()) return overview
        return when (overview.provider) {
            StartPlaceProvider.Coillte -> loadCoillteTrailDetail(context, overview) ?: overview
            StartPlaceProvider.SportIreland -> loadMappedTrailDetail(context, "SportIrelandTrailSummaries.json", overview) ?: overview
            StartPlaceProvider.Outscape -> loadMappedTrailDetail(context, "OutscapeTrailSummaries.json", overview) ?: overview
            else -> overview
        }
    }

    private fun loadMappedTrailDetail(context: Context, assetName: String, overview: TrailOverview): TrailOverview? {
        val candidateIDs = mappedTrailDetailIDCandidates(overview)
        context.assets.open(assetName).use { input ->
            JsonReader(InputStreamReader(input)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    val id = reader.nextName()
                    if (id in candidateIDs) {
                        val parsed = readTrailObject(reader, overview.id, overview.provider)
                        reader.skipRemainingObjectEntries()
                        return parsed
                    } else {
                        reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }
        return null
    }

    private fun mappedTrailDetailIDCandidates(overview: TrailOverview): Set<String> {
        val id = overview.id.trim()
        val bare = when (overview.provider) {
            StartPlaceProvider.SportIreland -> id.removePrefix("sportireland-")
            StartPlaceProvider.Outscape -> id.removePrefix("outscape-")
            else -> id
        }
        return setOf(id, bare)
    }

    private fun loadCoillteTrailDetail(context: Context, overview: TrailOverview): TrailOverview? {
        val targetIndex = overview.id.removePrefix("coillte-").toIntOrNull()?.minus(1) ?: return null
        context.assets.open("CoillteTrailSummaries.json").use { input ->
            JsonReader(InputStreamReader(input)).use { reader ->
                reader.beginArray()
                var index = 0
                while (reader.hasNext()) {
                    if (index == targetIndex) {
                        val parsed = readTrailObject(reader, overview.id, StartPlaceProvider.Coillte)
                        reader.skipRemainingArrayEntries()
                        return parsed
                    } else {
                        reader.skipValue()
                    }
                    index += 1
                }
                reader.endArray()
            }
        }
        return null
    }

    private fun readTrailObject(reader: JsonReader, id: String, provider: StartPlaceProvider): TrailOverview {
        var name = ""
        var lengthMeters: Double? = null
        var ascentMeters: Double? = null
        var start: TrailCoordinate? = null
        var finish: TrailCoordinate? = null
        var coordinateSegments: List<List<TrailCoordinate>> = emptyList()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "name" -> name = reader.nextString()
                "lengthMeters" -> lengthMeters = reader.nextNullableDouble()
                "ascentMeters" -> ascentMeters = reader.nextNullableDouble()
                "startCoordinate" -> start = reader.nextCoordinateObject()
                "finishCoordinate" -> finish = reader.nextCoordinateObject()
                "coordinateSegments" -> coordinateSegments = reader.nextCoordinateSegments()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        val resolvedStart = start ?: coordinateSegments.firstOrNull()?.firstOrNull()
        val resolvedFinish = finish ?: coordinateSegments.lastOrNull()?.lastOrNull()
        return TrailOverview(
            id = id,
            name = name,
            provider = provider,
            lengthMeters = lengthMeters,
            ascentMeters = ascentMeters,
            startLatitude = resolvedStart?.latitude,
            startLongitude = resolvedStart?.longitude,
            finishLatitude = resolvedFinish?.latitude,
            finishLongitude = resolvedFinish?.longitude,
            coordinateSegments = coordinateSegments,
        )
    }

    private fun loadCoillteTrailOverviews(context: Context): List<TrailOverview> {
        val array = JSONArray(context.readAsset("CoillteTrailSummaries.json"))
        return buildList {
            for (index in 0 until array.length()) {
                add(parseTrailOverview("coillte-${index + 1}", StartPlaceProvider.Coillte, array.getJSONObject(index)))
            }
        }
    }

    private fun loadMappedTrailOverviews(context: Context, assetName: String, provider: StartPlaceProvider): List<TrailOverview> {
        val objectRoot = JSONObject(context.readAsset(assetName))
        return buildList {
            val keys = objectRoot.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                add(parseTrailOverview(id, provider, objectRoot.getJSONObject(id)))
            }
        }
    }

    private fun parseTrailOverview(id: String, provider: StartPlaceProvider, item: JSONObject): TrailOverview {
        val coordinateSegments = parseCoordinateSegments(item.optJSONArray("coordinateSegments"))
        val start = item.optJSONObject("startCoordinate")?.toTrailCoordinate() ?: coordinateSegments.firstOrNull()?.firstOrNull()
        val finish = item.optJSONObject("finishCoordinate")?.toTrailCoordinate() ?: coordinateSegments.lastOrNull()?.lastOrNull()
        return TrailOverview(
            id = id,
            name = item.optString("name"),
            provider = provider,
            lengthMeters = item.optNullableDouble("lengthMeters"),
            ascentMeters = item.optNullableDouble("ascentMeters"),
            startLatitude = start?.latitude,
            startLongitude = start?.longitude,
            finishLatitude = finish?.latitude,
            finishLongitude = finish?.longitude,
            coordinateSegments = coordinateSegments,
        )
    }

    private fun parseCoordinateSegments(array: JSONArray?): List<List<TrailCoordinate>> {
        if (array == null) return emptyList()
        return buildList {
            for (segmentIndex in 0 until array.length()) {
                val segment = array.optJSONArray(segmentIndex) ?: continue
                val coordinates = buildList {
                    for (coordinateIndex in 0 until segment.length()) {
                        segment.optJSONObject(coordinateIndex)?.toTrailCoordinate()?.let(::add)
                    }
                }
                if (coordinates.size > 1) add(coordinates)
            }
        }
    }

    private fun loadStringMap(context: Context, assetName: String): Map<String, String> {
        val objectRoot = JSONObject(context.readAsset(assetName))
        return buildMap {
            val keys = objectRoot.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                put(key, objectRoot.optString(key))
            }
        }
    }
}

private fun Context.readAsset(name: String): String =
    assets.open(name).bufferedReader().use { it.readText() }

private fun org.json.JSONObject.optNullableDouble(name: String): Double? =
    if (isNull(name) || !has(name)) null else optDouble(name)

private fun org.json.JSONObject.toTrailCoordinate(): TrailCoordinate =
    TrailCoordinate(
        latitude = getDouble("latitude"),
        longitude = getDouble("longitude"),
    )

private fun JsonReader.nextNullableDouble(): Double? =
    if (peek() == JsonToken.NULL) {
        nextNull()
        null
    } else {
        nextDouble()
    }

private fun JsonReader.nextCoordinateObject(): TrailCoordinate? {
    if (peek() == JsonToken.NULL) {
        nextNull()
        return null
    }
    var latitude: Double? = null
    var longitude: Double? = null
    beginObject()
    while (hasNext()) {
        when (nextName()) {
            "latitude" -> latitude = nextNullableDouble()
            "longitude" -> longitude = nextNullableDouble()
            else -> skipValue()
        }
    }
    endObject()
    return if (latitude != null && longitude != null) TrailCoordinate(latitude, longitude) else null
}

private fun JsonReader.nextCoordinateSegments(): List<List<TrailCoordinate>> {
    if (peek() == JsonToken.NULL) {
        nextNull()
        return emptyList()
    }
    return buildList {
        beginArray()
        while (hasNext()) {
            val segment = buildList {
                beginArray()
                while (hasNext()) {
                    nextCoordinateObject()?.let(::add)
                }
                endArray()
            }
            if (segment.size > 1) add(segment)
        }
        endArray()
    }
}

private fun JsonReader.skipRemainingObjectEntries() {
    while (hasNext()) {
        nextName()
        skipValue()
    }
    endObject()
}

private fun JsonReader.skipRemainingArrayEntries() {
    while (hasNext()) skipValue()
    endArray()
}
