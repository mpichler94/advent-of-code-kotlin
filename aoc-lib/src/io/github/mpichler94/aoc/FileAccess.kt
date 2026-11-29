package io.github.mpichler94.aoc

import java.io.File
import java.util.*

/** Handles access to the cached files and session token. */
@Suppress("TooManyFunctions")
internal class FileAccess(
    private val configDir: File = File(System.getProperty("user.home", ""), ".config/adventofcode"),
    private val session: String? = null,
) {
    private val tokenPath = File(configDir, "token")

    /** Get the session token stored in the file "~/.config/adventofcode/token". */
    fun getToken(): String {
        return session ?: tokenPath.readText()
    }

    private fun getFilePrefix(year: Int, day: Int): String {
        @Suppress("MagicNumber")
        return "${getToken().takeLast(10)}/${year}_${"%02d".format(Locale.ENGLISH, day)}"
    }

    private fun getStringFromFile(fileName: String): String? {
        val inputFile = File(configDir, fileName)
        if (!inputFile.exists()) {
            return null
        }

        return inputFile.readText()
    }

    private fun saveStringToFile(fileName: String, text: String) {
        val file = File(configDir, fileName)
        file.parentFile.mkdirs()
        file.writeText(text)
    }

    fun getExampleInput(year: Int, day: Int): String? {
        return getStringFromFile("${getFilePrefix(year, day)}_example_input.txt")
    }

    fun saveExampleInput(year: Int, day: Int, example: String) {
        saveStringToFile("${getFilePrefix(year, day)}_example_input.txt", example)
    }

    fun getInput(year: Int, day: Int): String? {
        return getStringFromFile("${getFilePrefix(year, day)}_input.txt")
    }

    fun saveInput(year: Int, day: Int, input: String) {
        saveStringToFile("${getFilePrefix(year, day)}_input.txt", input)
    }

    fun getAnswer(year: Int, day: Int, part: Part): String? {
        val partName = if (part == Part.A) "a" else "b"
        return getStringFromFile("${getFilePrefix(year, day)}${partName}_answer.txt")
    }

    fun saveAnswer(year: Int, day: Int, part: Part, answer: String) {
        val partName = if (part == Part.A) "a" else "b"
        saveStringToFile("${getFilePrefix(year, day)}${partName}_answer.txt", answer)
    }

    fun getBadAnswers(year: Int, day: Int, part: Part): List<String> {
        val partName = if (part == Part.A) "a" else "b"
        val inputFile = File(configDir, "${getFilePrefix(year, day)}${partName}_bad_answers.txt")
        if (!inputFile.exists()) {
            return listOf()
        }

        return inputFile.readLines()
    }

    fun saveBadAnswer(year: Int, day: Int, part: Part, answer: String) {
        val partName = if (part == Part.A) "a" else "b"
        val file = File(configDir, "${getFilePrefix(year, day)}${partName}_bad_answers.txt")
        file.parentFile.mkdirs()
        file.appendText(answer + "\n")
    }
}
