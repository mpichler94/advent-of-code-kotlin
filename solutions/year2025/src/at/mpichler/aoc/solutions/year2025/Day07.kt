package at.mpichler.aoc.solutions.year2025

import io.github.mpichler94.aoc.Day
import io.github.mpichler94.aoc.PartSolution

open class Part7A : PartSolution() {
    internal lateinit var manifold: MutableList<MutableList<String>>

    override fun parseInput(text: String) {
        manifold = text.trim().lines().map { row -> row.map { it.toString() }.toMutableList() }.toMutableList()
    }

    override fun getExampleAnswer() = 21

    override fun compute(): Long {
        val beams = MutableList(manifold.first().size) { false }
        var splits = 0

        for (row in manifold) {
            for ((i, char) in row.withIndex()) {
                when (char) {
                    "S" -> beams[i] = true

                    "^" ->
                        if (beams[i]) {
                            splits += 1
                            beams[i - 1] = true
                            beams[i + 1] = true
                            beams[i] = false
                        }
                }
            }
        }

        return splits.toLong()
    }
}

class Part7B : Part7A() {
    override fun getExampleAnswer() = 40

    override fun compute(): Long {
        for ((y, row) in manifold.withIndex()) {
            for ((x, char) in row.withIndex()) {
                when (char) {
                    "S" -> {
                        row[x] = "1"
                    }

                    "^" -> {
                        val above = manifold[y - 1][x].toLongOrNull() ?: 0
                        val left = row[x - 1].toLongOrNull() ?: 0
                        val right = row[x + 1].toLongOrNull() ?: 0
                        row[x - 1] = (left + above).toString()
                        row[x + 1] = (right + above).toString()
                    }

                    else -> {
                        if (y > 0) {
                            val above = manifold[y - 1][x].toLongOrNull() ?: 0
                            val num = row[x].toLongOrNull() ?: 0
                            row[x] = (num + above).toString()
                        }
                    }
                }
            }
        }

        return manifold.last().sumOf { if (it == ".") 0 else it.toLong() }
    }
}

fun main() {
    Day(2025, 7, Part7A(), Part7B())
}
