package at.mpichler.aoc.lib

import at.mpichler.aoc.solutions.year2021.Part1A
import at.mpichler.aoc.solutions.year2021.Part1B
import kotlin.test.Test
import kotlin.test.assertEquals

class PuzzleTest {
    @Test
    fun testPartAWithExampleInput() {
        val solution = Part1A()
        solution.parseInput(exampleInput)
        assertEquals(7, solution.compute())
    }

    @Test
    fun testPartBWithExampleInput() {
        val solution = Part1B()
        solution.parseInput(exampleInput)
        solution.config()
        assertEquals(5, solution.compute())
    }

    private companion object {
        val exampleInput =
            """
            199
            200
            208
            210
            200
            207
            240
            269
            260
            263
            """
                .trimIndent()
    }
}
