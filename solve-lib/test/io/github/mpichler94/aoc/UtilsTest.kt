package io.github.mpichler94.aoc

import kotlin.test.Test
import kotlin.test.assertEquals

class UtilsTest {
    @Test
    fun productsPreserveInputOrderAndIncludeEveryPair() {
        assertEquals(listOf(1 to 1, 1 to 2, 2 to 1, 2 to 2), product(listOf(1, 2)).toList())
        assertEquals(listOf(1 to "a", 1 to "b", 2 to "a", 2 to "b"), product(listOf(1, 2), listOf("a", "b")).toList())
    }

    @Test
    fun combinationsReturnPairsOfDistinctPositions() {
        assertEquals(listOf("a" to "b", "a" to "a", "b" to "a"), listOf("a", "b", "a").combinations())
        assertEquals(emptyList(), emptyList<Int>().combinations())
    }
}
