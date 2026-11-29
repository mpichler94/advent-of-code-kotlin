package at.mpichler.aoc.solutions.year2025

import io.github.mpichler94.aoc.Day
import io.github.mpichler94.aoc.PartSolution
import io.github.mpichler94.aoc.Vector3i
import io.github.mpichler94.aoc.combinations

open class Part8A : PartSolution() {
    internal lateinit var boxes: List<Vector3i>
    internal lateinit var pairs: List<Pair<Vector3i, Vector3i>>

    override fun parseInput(text: String) {
        boxes =
            text.trim().lines().map {
                val parts = it.split(",")
                Vector3i(parts[0].trim().toInt(), parts[1].trim().toInt(), parts[2].trim().toInt())
            }
    }

    override fun config() {
        pairs = boxes.combinations().sortedBy { (a, b) -> a.euclideanDistanceTo(b) }
    }

    override fun getExampleAnswer() = 40

    override fun compute(): Long {
        val isExample = boxes.size == 20
        val connections = if (isExample) 10 else 1000
        val circuits = connect(connections)

        return circuits
            .asSequence()
            .map { it.boxes.size.toLong() }
            .sortedByDescending { it }
            .take(3)
            .reduce { acc, circuit -> acc * circuit }
    }

    private fun connect(connections: Int): Set<Circuit> {
        val circuits = mutableSetOf<Circuit>()
        var count = 0

        for ((a, b) in pairs) {
            count++
            if (count > connections) break
            val circuitA = circuits.firstOrNull { a in it.boxes }
            val circuitB = circuits.firstOrNull { b in it.boxes }
            if (circuitA != null) {
                if (circuitA == circuitB) continue
                if (circuitB != null) {
                    circuits.remove(circuitB)
                    circuitA.add(circuitB)
                } else {
                    circuitA.add(b)
                }
            } else if (circuitB != null) {
                circuitB.add(a)
            } else {
                circuits.add(Circuit(a, b))
            }
        }

        return circuits
    }

    internal class Circuit {
        private val boxes_ = mutableSetOf<Vector3i>()
        val boxes: List<Vector3i>
            get() = boxes_.toList()

        constructor(vararg box: Vector3i) {
            boxes_.addAll(box)
        }

        fun add(box: Vector3i) {
            boxes_.add(box)
        }

        fun add(other: Circuit) {
            boxes_.addAll(other.boxes)
        }

        override fun toString(): String = boxes.joinToString("; ", "[", "]") { "${it.x},${it.y},${it.z}" }
    }
}

class Part8B : Part8A() {
    override fun getExampleAnswer() = 25272

    override fun compute(): Long {
        val (box1, box2) = connect()

        return box1.x.toLong() * box2.x.toLong()
    }

    private fun connect(): Pair<Vector3i, Vector3i> {
        val circuits = boxes.map { Circuit(it) }.toMutableSet()

        for ((a, b) in pairs) {
            if (circuits.size == 1) break
            val circuitA = circuits.firstOrNull { a in it.boxes }
            val circuitB = circuits.firstOrNull { b in it.boxes }
            if (circuitA != null) {
                if (circuitA == circuitB) continue
                if (circuitB != null) {
                    circuits.remove(circuitB)
                    if (circuits.size == 1) {
                        return a to b
                    }
                    circuitA.add(circuitB)
                } else {
                    circuitA.add(b)
                }
            } else {
                circuitB?.add(a)
            }
        }

        error("Could not connect all boxes")
    }
}

fun main() {
    Day(2025, 8, Part8A(), Part8B())
}
