package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutContentTest {
    @Test
    fun overviewStaysVisibleAsPlainSection() {
        assertEquals("Overview", AboutContent.overview.title)
        assertEquals(4, AboutContent.overview.paragraphs.size)
    }

    @Test
    fun postMenuSectionsKeepExpectedOrder() {
        assertEquals(
            listOf(
                "Files",
                "Coordinates",
                "Location Permissions and Data",
                "Android Setup",
                "OpenBareMap",
                "Safety",
                "Private Land",
                "Credits",
            ),
            AboutContent.postMenuSections.map { it.title },
        )
    }

    @Test
    fun recordingContentKeepsExpectedTitleAndParagraphs() {
        assertEquals("GPS Recording", AboutContent.recording.title)
        assertEquals(6, AboutContent.recording.paragraphs.size)
        assertEquals("Metrics Grid", AboutContent.recording.paragraphs.first())
    }

    @Test
    fun androidSetupHasWarningAndSetupGuideLink() {
        val androidSetup = AboutContent.postMenuSections.single { it.title == "Android Setup" }

        assertTrue(androidSetup.warningText.orEmpty().startsWith("Android gps can be tricky"))
        assertEquals("Fuller instructions are at ", androidSetup.bottomLink?.prefix)
        assertEquals("BareGPS Worldwide Android Setup Guide", androidSetup.bottomLink?.label)
        assertEquals("https://baregps.com/apps/worldwide/setup/#android", androidSetup.bottomLink?.url)
    }

    @Test
    fun menuItemsKeepRailOrder() {
        assertEquals(
            listOf(
                RailIcon.Search,
                RailIcon.Pin,
                RailIcon.Question,
                RailIcon.Gear,
                RailIcon.Folder,
                RailIcon.Drive,
                RailIcon.Play,
                RailIcon.Layers,
                RailIcon.North,
                RailIcon.Scope,
            ),
            AboutContent.menuItems.map { it.icon },
        )
    }

    @Test
    fun searchMenuExplainsWorldwidePlaceSearch() {
        val search = AboutContent.menuItems.single { it.icon == RailIcon.Search }

        assertTrue(search.detail.contains("worldwide places"))
        assertTrue(search.detail.contains("three characters"))
        assertTrue(search.detail.contains("network connection"))
    }

    @Test
    fun creditsIncludeMapAndDataAttributions() {
        val credits = AboutContent.postMenuSections.single { it.title == "Credits" }.paragraphs.joinToString("\n")

        assertTrue(credits.contains("OpenStreetMap contributors"))
        assertTrue(credits.contains("MapLibre"))
        assertTrue(credits.contains("Geoapify"))
    }
}
