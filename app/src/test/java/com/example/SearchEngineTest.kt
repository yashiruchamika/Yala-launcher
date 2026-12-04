package com.example

import com.example.data.SearchEngine
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.SearchInstantResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEngineTest {

    @Test
    fun `math parser evaluates complex arithmetic`() {
        val res = SearchEngine.evaluateInstant("(120 + 30) / 3 * 2")
        assertTrue(res is SearchInstantResult.Calculator)
        assertEquals("100", (res as SearchInstantResult.Calculator).result)
    }

    @Test
    fun `unit converter converts temperature and distance`() {
        val temp = SearchEngine.evaluateInstant("100 c to f")
        assertTrue(temp is SearchInstantResult.UnitConversion)
        assertEquals("212 °F", (temp as SearchInstantResult.UnitConversion).converted)

        val hex = SearchEngine.evaluateInstant("255 to hex")
        assertTrue(hex is SearchInstantResult.UnitConversion)
        assertEquals("0xFF", (hex as SearchInstantResult.UnitConversion).converted)
    }

    @Test
    fun `app search ranks prefix and initials matches first`() {
        val apps = listOf(
            AppItem("com.a", "Main", "My Notes", category = AppCategory.PRODUCTIVITY),
            AppItem("com.b", "Main", "YouTube", tags = listOf("video")),
            AppItem("com.c", "Main", "Yacht Tracker")
        )
        val byTag = SearchEngine.filterAndRankApps(apps, "video")
        assertEquals(listOf("com.b"), byTag.map { it.packageName })

        val byInitials = SearchEngine.filterAndRankApps(apps, "mn")
        assertEquals(listOf("com.a"), byInitials.map { it.packageName })
    }
}
