package io.github.mpichler94.aoc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class VectorTest {
    @Test
    fun vector2SupportsArithmeticNormsAndBoundedNeighbors() {
        val vector = Vector2i(3, -4)

        assertEquals(Vector2i(5, -2), vector + Vector2i(2, 2))
        assertEquals(Vector2i(2, -5), vector - 1)
        assertEquals(Vector2i(6, -8), vector * 2)
        assertEquals(Vector2i(1, -1), vector.sign())
        assertEquals(Vector2i(9, -4), vector.withX(9))
        assertEquals(7, vector.norm(Order.L1))
        assertEquals(5, vector.norm(Order.L2))
        assertEquals(4, vector.norm(Order.Linf))
        assertEquals(5.0, vector.dnorm(Order.L2))
        assertEquals(7, vector.distanceTo(Vector2i(0, 0)))
        assertEquals(5.0, vector.euclideanDistanceTo(Vector2i(0, 0)))
        assertEquals(
            listOf(Vector2i(1, 0), Vector2i(0, 1)),
            Vector2i(0, 0).neighbors(moves(), Vector2i(0, 0) to Vector2i(1, 1)).toList(),
        )
        assertEquals(Vector2i(2, -4), min(vector, Vector2i(2, 0)))
        assertEquals(Vector2i(3, 0), max(vector, Vector2i(2, 0)))
    }

    @Test
    fun vector3SupportsArithmeticAndDistance() {
        val vector = Vector3i(2, -3, 6)

        assertEquals(Vector3i(3, -2, 7), vector + 1)
        assertEquals(Vector3i(1, -4, 5), vector - 1)
        assertEquals(Vector3i(1, -3, 4), min(vector, Vector3i(1, 0, 4)))
        assertEquals(Vector3i(2, 0, 6), max(vector, Vector3i(1, 0, 4)))
        assertEquals(11, vector.norm(Order.L1))
        assertEquals(11, vector.distanceTo(Vector3i(0, 0, 0)))
        assertEquals(kotlin.math.sqrt(49.0), vector.euclideanDistanceTo(Vector3i(0, 0, 0)))
    }

    @Test
    fun movesIncludesOptionalDiagonalsAndRejectsNonPositiveDistance() {
        assertEquals(4, moves().size)
        assertEquals(9, moves(diagonals = true, zeroMove = true).size)
        assertEquals(Vector2i(0, 0), moves(zeroMove = true).first())
        assertFailsWith<IllegalArgumentException> { moves(0) }
    }
}
