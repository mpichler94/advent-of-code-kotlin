package io.github.mpichler94.aoc

import java.net.URI

/**
 * A container to describe where the data for a puzzle is fetched from.
 *
 * The default values are fine for normal usage. Custom values are used to provide mock data for testing purposes.
 */
internal data class PuzzleDependencies(
    val fileAccess: FileAccess = FileAccess(),
    val apiBaseUrl: URI = URI.create("https://adventofcode.com"),
)

/** Handles the execution of the [PartSolution]s for a single puzzle-day. */
internal class Puzzle(
    private val year: Int,
    private val day: Int,
    private val autoSubmit: Boolean,
    dependencies: PuzzleDependencies = PuzzleDependencies(),
) {
    companion object {
        private const val GREEN = "${27.toChar()}[32m"
        private const val RED = "${27.toChar()}[31m"
        private const val YELLOW = "${27.toChar()}[33m"
        private const val BLUE = "${27.toChar()}[34m"
        private const val DEFAULT = "${27.toChar()}[00m"
    }

    private val fileAccess = dependencies.fileAccess
    private val apiClient = ApiClient(fileAccess.getToken(), year, day, dependencies.apiBaseUrl, fileAccess)

    /**
     * Submit the given answer for the specified part to the Advent of Code server. If the answer has already been
     * submitted, and is locally cached it will not be submitted again.
     *
     * The user has to confirm the submission via console input if `autoSubmit` is not enabled. The result of the
     * submission is printed to the console.
     *
     * @param part the part of the puzzle to submit the answer for
     * @param answer the answer to submit. It is not processed in any way before submission.
     */
    internal fun submit(part: Part, answer: String) {
        val submit: Boolean =
            if (!autoSubmit) {
                println("Submit answer $BLUE'$answer'$DEFAULT? [y,n]")
                val input = readln()
                input == "y"
            } else {
                true
            }
        if (!submit) {
            println("Did not submit answer")
            return
        }

        var savedAnswer = fileAccess.getAnswer(year, day, part)
        if (savedAnswer == null) {
            apiClient.updateAnswers()
            savedAnswer = fileAccess.getAnswer(year, day, part)
        }

        val badAnswers = fileAccess.getBadAnswers(year, day, part)
        if (badAnswers.contains(answer)) {
            println(" $RED Fail $DEFAULT Value is incorrect and already submitted: $BLUE'$answer'$DEFAULT")
        } else if (savedAnswer == null) {
            val result = apiClient.submit(answer, part)
            if (result == ApiClient.Result.OK) {
                fileAccess.saveAnswer(year, day, part, answer)
            } else if (result == ApiClient.Result.INCORRECT) {
                fileAccess.saveBadAnswer(year, day, part, answer)
            } else if (result == ApiClient.Result.ALREADY_ANSWERED) {
                println(" Answer submitted. $YELLOW No saved answer. $YELLOW")
                return
            }
            println(" $GREEN OK $DEFAULT Answer submitted")
        } else if (fileAccess.getAnswer(year, day, part) == answer) {
            println(" $GREEN OK $DEFAULT Already answered, values match. $BLUE'$answer'$DEFAULT")
        } else {
            println(
                " $RED Fail $DEFAULT Value differs from submitted answer. Now: $BLUE'$answer'$DEFAULT Submitted: '$savedAnswer'",
            )
        }
    }

    /**
     * Get the example input for the puzzle.
     *
     * First we try the local cache to avoid unnecessary requests to the AoC website. Then we try to parse the example
     * input from the AoC website. If the input cannot be parsed, an empty string is returned.
     *
     * @return the example input for the puzzle
     */
    internal fun getExampleInput(): String {
        var exampleInput = fileAccess.getExampleInput(year, day)
        if (exampleInput == null) {
            exampleInput = apiClient.getExample()
            fileAccess.saveExampleInput(year, day, exampleInput)
        }
        return exampleInput
    }

    /**
     * Get the input for the puzzle.
     *
     * First we try the local cache to avoid unnecessary requests to the AoC website. Then we try to parse the input
     * from the AoC website. If the input cannot be parsed, an empty string is returned.
     *
     * @return the input for the puzzle
     */
    internal fun getInput(): String {
        var input = fileAccess.getInput(year, day)
        if (input == null) {
            input = apiClient.getInput()
            fileAccess.saveInput(year, day, input)
        }
        return input
    }
}
