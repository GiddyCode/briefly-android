package dev.briefly

import org.junit.Assert.*
import org.junit.Test

class ArtworkTest {
    @Test fun editorialChoiceWinsOverHeadline() {
        assertEquals(R.drawable.press0, artwork(Story(18, "Nature", "Park", "text")))
    }

    @Test fun newHeadlineMatchesWholeWords() {
        assertEquals(R.drawable.press0, artwork(Story(90, "City", "FERRY!", "text")))
        assertNotEquals(R.drawable.press1, artwork(Story(90, "Nature", "Parking", "text")))
    }

    @Test fun fallbackIsStableAndVaried() {
        val story = Story(100, "Transit", "News", "text")
        assertEquals(artwork(story), artwork(story.copy()))
        assertNotEquals(artwork(story), artwork(story.copy(id = 101)))
    }
}
