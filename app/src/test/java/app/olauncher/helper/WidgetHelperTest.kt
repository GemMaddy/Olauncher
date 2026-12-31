package app.olauncher.helper

import app.olauncher.data.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetHelperTest {

    @Test
    fun clampWidgetHeightDp_clampsToBounds() {
        assertEquals(Constants.WIDGET_MIN_HEIGHT_DP, clampWidgetHeightDp(20))
        assertEquals(Constants.WIDGET_MAX_HEIGHT_DP, clampWidgetHeightDp(999))
        assertEquals(200, clampWidgetHeightDp(200))
    }

    @Test
    fun stepWidgetHeightDp_adjustsAndClampsByStep() {
        assertEquals(200, stepWidgetHeightDp(180, Constants.WIDGET_HEIGHT_STEP_DP))
        assertEquals(160, stepWidgetHeightDp(180, -Constants.WIDGET_HEIGHT_STEP_DP))
        assertEquals(Constants.WIDGET_MIN_HEIGHT_DP, stepWidgetHeightDp(Constants.WIDGET_MIN_HEIGHT_DP, -Constants.WIDGET_HEIGHT_STEP_DP))
        assertEquals(Constants.WIDGET_MAX_HEIGHT_DP, stepWidgetHeightDp(Constants.WIDGET_MAX_HEIGHT_DP, Constants.WIDGET_HEIGHT_STEP_DP))
    }

    @Test
    fun hasValidWidgetId_checksInvalidSentinel() {
        assertFalse(hasValidWidgetId(-1))
        assertFalse(hasValidWidgetId(0))
        assertTrue(hasValidWidgetId(42))
    }

    @Test
    fun formatWidgetDimensionsDp_formatsWidthByHeight() {
        assertEquals("250 × 110 dp", formatWidgetDimensionsDp(250, 110))
        assertEquals("40 × 40 dp", formatWidgetDimensionsDp(40, 40))
    }

    @Test
    fun sortWidgetOptions_sortsByAppNameThenWidgetLabelCaseInsensitive() {
        val sorted = sortWidgetLabels(
            listOf(
                "Weather" to "Hourly",
                "calendar" to "Agenda",
                "Weather" to "Daily",
                "Clock" to "Analog"
            )
        )
        assertEquals(
            listOf(
                "calendar" to "Agenda",
                "Clock" to "Analog",
                "Weather" to "Daily",
                "Weather" to "Hourly"
            ),
            sorted
        )
    }

    @Test
    fun appendWidgetLogLine_keepsLatestMaxLines() {
        var log = ""
        for (i in 1..55) {
            log = appendWidgetLogLine(log, "line $i", maxLines = 50)
        }
        val lines = log.lines()
        assertEquals(50, lines.size)
        assertEquals("line 6", lines.first())
        assertEquals("line 55", lines.last())
    }
}
