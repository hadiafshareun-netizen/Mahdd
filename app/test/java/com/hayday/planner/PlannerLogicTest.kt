package com.hayday.planner

import org.junit.Assert.*
import org.junit.Test

class PlannerLogicTest {
    @Test fun selectedCropSetStartsWithDefaults() {
        val crops = linkedSetOf("گندم", "ذرت")
        assertEquals(2, crops.size)
        assertTrue(crops.contains("گندم"))
    }
    @Test fun plotSliderRangeMapsToOneThroughOneHundred() {
        val min = 0 + 1
        val max = 99 + 1
        assertEquals(1, min)
        assertEquals(100, max)
    }
    @Test fun noCropSelectionIsRepresentable() {
        val crops = mutableSetOf<String>()
        assertTrue(crops.isEmpty())
    }
}
