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
        assertEquals(2, AboutContent.recording.paragraphs.size)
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
        assertTrue(search.detail.contains("internet connection"))
    }

    @Test
    fun creditsIncludeMapAndDataAttributions() {
        val credits = AboutContent.postMenuSections.single { it.title == "Credits" }.paragraphs.joinToString("\n")

        assertTrue(credits.contains("OpenStreetMap contributors"))
        assertTrue(credits.contains("MapLibre"))
    }
}
