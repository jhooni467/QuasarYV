package com.quasaryv.app

import com.quasaryv.app.core.SHORT_MAX_MS
import com.quasaryv.app.core.defaultTitleFor
import com.quasaryv.app.core.formatDuration
import com.quasaryv.app.core.isShortDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilTest {

    @Test
    fun shortsAreAtMostSixtySeconds() {
        assertTrue(isShortDuration(1))
        assertTrue(isShortDuration(SHORT_MAX_MS))
        assertFalse(isShortDuration(SHORT_MAX_MS + 1))
        assertFalse(isShortDuration(0))
    }

    @Test
    fun durationIsFormattedWithAndWithoutHours() {
        assertEquals("0:05", formatDuration(5_000))
        assertEquals("1:23", formatDuration(83_000))
        assertEquals("1:02:03", formatDuration(3_723_000))
    }

    @Test
    fun defaultTitleDropsExtensionAndUnderscores() {
        assertEquals("mi viaje a Roma", defaultTitleFor("mi_viaje_a_Roma.mp4"))
        assertEquals("clip", defaultTitleFor("clip"))
    }
}
