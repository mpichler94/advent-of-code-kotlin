package io.github.mpichler94.aoc

import java.net.URI

/**
 * Implements the main entry point for the solution of a Day. The provided solution(s) will be executed directly when
 * the [Day] is created.
 *
 * Example use case:
 * ```
 * fun main() {
 *     Day(2018, 12, PartA(), PartB)
 * ```
 *
 * Where `PartA` and `PartB` are the implementations of [PartSolution] that solve the puzzle parts.
 *
 * @param year Year that is solved, should be `>= 2015`
 * @param day Day that is solved, should be `1 <= day <= 25`
 * @param partA Implementation of the solution for the first part of the puzzle
 * @param partB Optional implementation of the solution for the second part of the puzzle
 * @param autoSubmit Whether the solution should be submitted without confirmation
 * @param dependencies The services used to access the AoC Website and persistence
 */
class Day
private constructor(
    private val year: Int,
    private val day: Int,
    private val partA: PartSolution,
    private val partB: PartSolution?,
    private val autoSubmit: Boolean,
    private val dependencies: PuzzleDependencies,
) {
    constructor(
        year: Int,
        day: Int,
        partA: PartSolution,
        partB: PartSolution? = null,
        autoSubmit: Boolean = true,
    ) : this(year, day, partA, partB, autoSubmit, PuzzleDependencies())

    @Suppress("LongParameterList")
    internal constructor(
        year: Int,
        day: Int,
        partA: PartSolution,
        partB: PartSolution?,
        autoSubmit: Boolean,
        fileAccess: FileAccess,
        apiBaseUrl: URI,
    ) : this(year, day, partA, partB, autoSubmit, PuzzleDependencies(fileAccess, apiBaseUrl))

    init {
        run()
    }

    private fun run() {
        val puzzle = Puzzle(year, day, autoSubmit, dependencies)

        println("")
        println("================== Part A ==================")
        partA.run(puzzle, Part.A)

        if (partB == null) {
            return
        }

        println("")
        println("================== Part B ==================")
        partB.run(puzzle, Part.B)
    }
}
