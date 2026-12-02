package ie.baregps.worldwide.maps

import org.junit.Assert.assertEquals
import org.junit.Test

class WorldwideMapDownloadsPresentationTest {
    private val region = WorldwideMapRegion(
        id = "azores",
        title = "Azores",
        version = "2.1",
        url = "https://downloads.appsbyonzy.dev/OpenBareMap/android/Azores-Android-Bundle.zip",
        sha256 = "a".repeat(64),
        bytes = 77_464_608L,
        bounds = listOf(-26.0, 36.0, -24.0, 39.0),
        coveragePolygons = null,
        group = WorldwideMapGroup("atlantic", "Atlantic Islands", 1),
    )

    @Test
    fun availableMapShowsSizeAndVersion() {
        assertEquals(
            "74 MB · v2.1",
            WorldwideMapDownloadsPresentation.details(
                region = region,
                installed = false,
                update = false,
                installedVersion = null,
                transfer = WorldwideMapTransferState.Idle,
                formatSize = { "74 MB" },
            ),
        )
    }

    @Test
    fun updateMatchesIosTwoLinePresentation() {
        assertEquals(
            "Downloaded · v2.0\nUpdate available · 74 MB · v2.1",
            WorldwideMapDownloadsPresentation.details(
                region = region,
                installed = false,
                update = true,
                installedVersion = "2.0",
                transfer = WorldwideMapTransferState.Idle,
                formatSize = { "74 MB" },
            ),
        )
    }

    @Test
    fun activeDownloadShowsProgressInsteadOfVersionDetails() {
        assertEquals(
            "Downloading · 42%",
            WorldwideMapDownloadsPresentation.details(
                region = region,
                installed = false,
                update = false,
                installedVersion = null,
                transfer = WorldwideMapTransferState.Downloading(region.id, 0.429, "Downloading"),
                formatSize = { "74 MB" },
            ),
        )
    }
}
