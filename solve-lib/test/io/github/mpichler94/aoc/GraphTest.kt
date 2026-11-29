package io.github.mpichler94.aoc

import kotlin.test.Test
import kotlin.test.assertEquals

class GraphTest {
    @Test
    fun edgesAreBidirectionalAndUnknownVerticesHaveNoNeighbors() {
        val graph = Graph()
        graph.addVertex("isolated")
        graph.addEdges(listOf("a" to "b", "a" to "c"))

        assertEquals(setOf("b", "c"), graph.neighbors("a").toSet())
        assertEquals(listOf("a"), graph.neighbors("b"))
        assertEquals(listOf("a"), graph.neighbors("c"))
        assertEquals(emptyList(), graph.neighbors("isolated"))
        assertEquals(emptyList(), graph.neighbors("missing"))
    }
}
