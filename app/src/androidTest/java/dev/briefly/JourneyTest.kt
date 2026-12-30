package dev.briefly

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*

class JourneyTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun bookmarkRoundTrip() {
        val title = "The river ferry returns at dawn"
        fun click(label: String) {
            ui.waitUntil(15000) { ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText(label).performClick()
        }
        click(title)
        click("Save")
        ui.waitUntil(5000) { ui.onAllNodesWithText("Remove").fetchSemanticsNodes().isNotEmpty() }
        click("Back")
        click("Saved")
        click(title)
        click("Remove")
        ui.waitUntil(5000) { ui.onAllNodesWithText("Save").fetchSemanticsNodes().isNotEmpty() }
        click("Back")
        ui.waitUntil(5000) { ui.onAllNodesWithText("Save a story", substring = true).fetchSemanticsNodes().isNotEmpty() }
    }
}
