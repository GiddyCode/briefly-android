package dev.briefly

import org.junit.Assert.assertThrows
import org.junit.Test

class CursorTest {
    private fun rows(vararg ids: Long) = ids.map { Story(it, "News", "Title", "Body") }

    @Test fun acceptsBothDirectionsAndEnd() {
        validate(rows(9, 7), 10, null)
        validate(rows(11, 14), null, 10)
        validate(emptyList(), 1, null)
    }

    @Test fun rejectsOverlapWrongOrderAndOversizedPages() {
        for (page in listOf(rows(10), rows(8, 8), rows(5, 9), rows(9, 8, 7, 6, 5, 4, 3))) {
            assertThrows(IllegalArgumentException::class.java) { validate(page, 10, null) }
        }
        assertThrows(IllegalArgumentException::class.java) { validate(rows(8), null, 9) }
    }

    @Test fun rejectsMissingBody() {
        assertThrows(IllegalArgumentException::class.java) {
            validate(listOf(rows(1).single().copy(body = "")), null, null)
        }
    }
}
