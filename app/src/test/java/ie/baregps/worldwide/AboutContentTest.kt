package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutContentTest {
    @Test
    fun overviewStaysVisibleAsPlainSection() {
        assertEquals("Overview", AboutContent.overview.title)
        assertEquals(3, AboutContent.overview.paragraphs.size)
    }

    @Test
    fun postMenuSectionsKeepExpectedOrder() {
        assertEquals(
            listOf(
                "Android Setup",
                "Location Permissions and Data",
                "MountainViews.ie",
                "Additional Providers",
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
        assertEquals("Recording a GPX", AboutContent.recording.title)
        assertEquals(2, AboutContent.recording.paragraphs.size)
    }

    @Test
    fun menuItemsKeepRailOrder() {
        assertEquals(
            listOf(
                RailIcon.Search,
                RailIcon.Question,
                RailIcon.Gear,
                RailIcon.Filter,
                RailIcon.Records,
                RailIcon.Drive,
                RailIcon.Play,
                RailIcon.Weather,
                RailIcon.Layers,
                RailIcon.North,
                RailIcon.Scope,
            ),
            AboutContent.menuItems.map { it.icon },
        )
    }

    @Test
    fun searchMenuExplainsFilteredHillSearch() {
        val search = AboutContent.menuItems.single { it.icon == RailIcon.Search }

        assertTrue(search.detail.contains("currently filtered hills"))
        assertTrue(search.detail.contains("full hill database"))
    }

    @Test
    fun creditsIncludeMapAndDataAttributions() {
        val credits = AboutContent.postMenuSections.single { it.title == "Credits" }.paragraphs.joinToString("\n")

        assertTrue(credits.contains("MountainViews.ie"))
        assertTrue(credits.contains("OpenStreetMap contributors"))
        assertTrue(credits.contains("MapLibre"))
    }
}
