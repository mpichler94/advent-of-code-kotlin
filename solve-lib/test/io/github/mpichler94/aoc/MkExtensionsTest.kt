package io.github.mpichler94.aoc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.jetbrains.kotlinx.multik.api.d2arrayIndices
import org.jetbrains.kotlinx.multik.api.mk

class MkExtensionsTest {
    @Test
    fun matrixSupportsVectorIndexingAndCardinalNeighbors() {
        val matrix = mk.d2arrayIndices(3, 3) { x, y -> x * 3 + y }

        assertEquals(4, matrix[Vector2i(1, 1)])
        matrix[Vector2i(1, 1)] = 9
        assertEquals(9, matrix[Vector2i(1, 1)])
        assertEquals(
            listOf(Vector2i(1, 0), Vector2i(2, 1), Vector2i(1, 2), Vector2i(0, 1)),
            matrix.neighborPositions(Vector2i(1, 1)).toList(),
        )
        assertEquals(listOf(1, 5, 7, 3), matrix.neighbors(Vector2i(1, 1)).toList())
    }

    @Test
    fun matrixNeighborsRespectBoundsDistanceAndDiagonalOptions() {
        val matrix = mk.d2arrayIndices(5, 5) { x, y -> x * 5 + y }

        assertEquals(
            listOf(Vector2i(1, 0), Vector2i(0, 1)),
            matrix.neighborPositions(Vector2i(0, 0)).toList(),
        )
        assertEquals(8, matrix.neighborPositions(Vector2i(1, 1), diagonals = true).count())
        assertEquals(Vector2i(1, 1), matrix.neighborPositions(Vector2i(1, 1), zeroMove = true).first())
        assertEquals(8, matrix.neighborPositions(Vector2i(2, 2), distance = 2).count())
        assertFailsWith<IllegalArgumentException> { matrix.neighborPositions(Vector2i(1, 1), distance = 0).toList() }
    }
}
