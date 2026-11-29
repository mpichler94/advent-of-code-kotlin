package at.mpichler.aoc.solutions.year2025

import io.github.mpichler94.aoc.Day
import io.github.mpichler94.aoc.PartSolution

open class Part6A : PartSolution() {
    internal lateinit var exercises: List<Exercise>

    override fun parseInput(text: String) {
        val rows = text.trim().lines().map { it.trim() }
        val sheet = rows.map { it.split("\\s+".toRegex()) }
        val exercises = mutableListOf<Exercise>()

        for (i in sheet.first().indices) {
            val exercise = sheet.indices.map { sheet[it][i] }
            val numbers = exercise.dropLast(1).map { it.toLong() }
            val operation = exercise.last().trim().first()
            exercises.add(Exercise(numbers, operation))
        }

        this.exercises = exercises
    }

    override fun getExampleAnswer() = 4277556

    override fun compute(): Long = exercises.sumOf { it.solve() }

    internal data class Exercise(
        val numbers: List<Long>,
        val operation: Char,
    ) {
        fun solve(): Long =
            when (operation) {
                '+' -> numbers.sum()
                '*' -> numbers.reduce { acc, i -> acc * i }
                else -> error("Invalid operation")
            }
    }
}

class Part6B : Part6A() {
    override fun parseInput(text: String) {
        val rows = text.lines()
        var pos = rows.first().length - 1
        val exercises = mutableListOf<Exercise>()

        var op: Char? = null
        val numbers = mutableListOf<Long>()
        while (pos >= 0) {
            val col = rows.dropLast(1).indices.map { rows[it][pos] }
            val str = col.joinToString("").trim()
            val tmpOp = rows.last().getOrNull(pos)
            if (tmpOp != null && tmpOp != ' ') {
                op = tmpOp
            }

            if (str.isBlank()) {
                exercises.add(Exercise(numbers.toList(), op!!))
                numbers.clear()
                op = null
            } else {
                numbers.add(str.toLong())
            }

            pos--
        }

        exercises.add(Exercise(numbers.toList(), op!!))

        this.exercises = exercises
    }

    override fun getExampleAnswer() = 3263827
}

fun main() {
    Day(2025, 6, Part6A(), Part6B())
}
