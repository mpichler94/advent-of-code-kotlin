package io.github.mpichler94.aoc

import kotlin.test.Test
import kotlin.test.assertEquals

class TraversalTest {
    @Test
    fun breadthFirstSearchFindsMinimumEdgePathAndIteratesInBreadthOrder() {
        val edges = mapOf("a" to listOf("b", "c"), "b" to listOf("d"), "c" to listOf("d"), "d" to listOf("e"))
        val traversal = BreadthFirst<String> { node, _ -> edges[node].orEmpty() }

        traversal.startFrom("a").goTo("d")

        assertEquals(2, traversal.depth)
        assertEquals(setOf("a", "b", "c", "d"), traversal.visited)

        val iteratorTraversal = BreadthFirst<String> { node, _ -> edges[node].orEmpty() }
        assertEquals(listOf("a", "b", "c", "d", "e"), iteratorTraversal.startFrom("a").toList())
    }

    @Test
    fun shortestPathsUsesLowestTotalWeight() {
        val edges =
            mapOf(
                "a" to sequenceOf("b" to 10, "c" to 1),
                "b" to sequenceOf("d" to 1),
                "c" to sequenceOf("b" to 1, "d" to 20),
            )
        val traversal = ShortestPaths<String> { node, _ -> edges[node].orEmpty() }

        traversal.startFrom("a").goTo("d")

        assertEquals(3, traversal.distance)
        assertEquals(3, traversal.depth)
    }

    @Test
    fun aStarUsesHeuristicWhilePreservingShortestPathCost() {
        val edges =
            mapOf(
                "a" to sequenceOf("b" to 10, "c" to 1),
                "b" to sequenceOf("d" to 1),
                "c" to sequenceOf("b" to 1, "d" to 20),
            )
        val traversal = AStar<String>({ node, _ -> edges[node].orEmpty() }, { node -> if (node == "c") 10 else 0 })

        traversal.startFrom("a").goTo("d")

        assertEquals(3, traversal.distance)
        assertEquals(3, traversal.depth)
    }
}
