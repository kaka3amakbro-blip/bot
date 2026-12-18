package com.kaka3amakbro.noor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaCalculatorTest {
    @Test fun qiblaAtKaabaIsNorth() {
        assertEquals(0.0, qiblaBearing(21.4225, 39.8262), 0.01)
    }

    @Test fun bearingIsNormalized() {
        val bearing = qiblaBearing(33.3152, 44.3661)
        assertTrue(bearing >= 0.0 && bearing < 360.0)
    }
}
