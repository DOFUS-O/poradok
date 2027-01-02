package ru.poryadok.app.coil

import org.junit.Assert.assertEquals
import org.junit.Test

/** Формат бейджа длительности видео в сетке (ТЗ п.7.2). */
class DurationBadgeTest {

    @Test
    fun `zero and negative render as zero seconds`() {
        assertEquals("0:00", formatDuration(0L))
        assertEquals("0:00", formatDuration(-5L))
    }

    @Test
    fun `under a minute uses m ss`() {
        assertEquals("0:05", formatDuration(5_000L))
        assertEquals("1:30", formatDuration(90_000L))
        assertEquals("59:59", formatDuration((59 * 60 + 59) * 1_000L))
    }

    @Test
    fun `rounding to nearest second`() {
        // 1490 мс -> 1 с; 1500 мс -> 2 с (roundToInt half-up)
        assertEquals("0:01", formatDuration(1_490L))
        assertEquals("0:02", formatDuration(1_500L))
    }

    @Test
    fun `an hour and more uses h mm ss`() {
        assertEquals("1:00:00", formatDuration(3_600_000L))
        assertEquals("1:01:02", formatDuration(((60 + 1) * 60 + 2) * 1_000L))
        assertEquals("10:20:30", formatDuration(((10 * 60 + 20) * 60 + 30) * 1_000L))
    }
}
