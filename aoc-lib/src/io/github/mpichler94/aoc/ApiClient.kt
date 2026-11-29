package io.github.mpichler94.aoc

import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpRequest.BodyPublishers
import java.net.http.HttpResponse.BodyHandlers
import java.nio.charset.StandardCharsets
import java.time.Duration
import org.jsoup.Jsoup
import org.jsoup.nodes.Document

/**
 * Handles access to the Advent of Code Website and REST API. The client provides convenience functions to get the
 * puzzle input and submit solutions.
 *
 * @param session The session token of the user
 * @param year The year for the puzzle
 * @param day The day for the puzzle
 * @param baseUrl The base URL of the Advent of Code website
 * @param fileAccess The file access object for the persistence services
 */
internal class ApiClient(
    private val session: String,
    private val year: Int,
    private val day: Int,
    private val baseUrl: URI = URI.create("https://adventofcode.com"),
    private val fileAccess: FileAccess = FileAccess(),
) {
    companion object {
        private const val RED = "${27.toChar()}[31m"
        private const val BLUE = "${27.toChar()}[34m"
        private const val DEFAULT = "${27.toChar()}[00m"
        private const val BG_GREEN = "${27.toChar()}[42m"
    }

    private val client: HttpClient =
        HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(30))
            .build()

    private fun puzzleUri(path: String = ""): URI = URI.create("${baseUrl.toString().trimEnd('/')}/$year/day/$day$path")

    init {
        println("Initialize API client for $year day $day with token $session")
    }

    private fun getPuzzlePage(): Document {
        println("Getting puzzle page for $year day $day")

        val request =
            HttpRequest.newBuilder()
                .uri(puzzleUri())
                .timeout(Duration.ofMinutes(1))
                .header("Cookie", "session=$session")
                .header("User-Agent", "https://github.com/mpichler94/advent-of-code-kotlin by kingkriptor01@gmail.com")
                .build()

        val data = client.send(request, BodyHandlers.ofString())
        @Suppress("MagicNumber")
        if (data.statusCode() < 200 || data.statusCode() >= 300) {
            println("ERROR: Request for input failed with code ${data.statusCode()}: ${data.headers()}")
            throw IOException("Cannot get puzzle page")
        }

        val document = Jsoup.parse(data.body())
        val answers = document.select("p:contains(Your puzzle answer was)").toList()
        if (answers.isNotEmpty()) {
            val answer = answers[0].selectFirst("code")?.text()
            if (answer != null) {
                fileAccess.saveAnswer(year, day, Part.A, answer)
            }
        }
        if (answers.size > 1) {
            val answer = answers[1].selectFirst("code")?.text()
            if (answer != null) {
                fileAccess.saveAnswer(year, day, Part.B, answer)
            }
        }

        return document
    }

    /**
     * Try to parse the example input from the Advent of Code puzzle page.
     *
     * We search for the first `<pre>` element on the page and return its text content.
     *
     * @return The example input or an empty string if no example input was found.
     */
    fun getExample(): String {
        val document = getPuzzlePage()

        return document.selectFirst("pre")?.wholeText().orEmpty()
    }

    /**
     * Get the puzzle input from the Advent of Code page. There is a dedicated page for the input, so we don't need to
     * parse anything.
     *
     * @return The puzzle input or an empty string if no puzzle input was found.
     */
    fun getInput(): String {
        println("Getting input for $year day $day")

        val request =
            HttpRequest.newBuilder()
                .uri(puzzleUri("/input"))
                .timeout(Duration.ofMinutes(1))
                .header("Cookie", "session=$session")
                .header("User-Agent", "https://github.com/mpichler94/advent-of-code-kotlin by kingkriptor01@gmail.com")
                .build()

        val data = client.send(request, BodyHandlers.ofString())
        @Suppress("MagicNumber")
        if (data.statusCode() < 200 || data.statusCode() >= 300) {
            println("ERROR: Request for input failed with code ${data.statusCode()}: ${data.headers()}")
            return ""
        }

        return data.body() ?: ""
    }

    /** Update the already submitted answers in the local cache. */
    fun updateAnswers() {
        getPuzzlePage()
    }

    /**
     * Submit a puzzle answer for the given part.
     *
     * @param answer The answer to submit.
     * @param part The part of the puzzle to submit the answer for.
     * @return The result of the submission.
     */
    @Suppress("ReturnCount")
    fun submit(answer: String, part: Part): Result {
        println("Submitting answer $BLUE'$answer'$DEFAULT for $year day $day")

        val partNum = if (part == Part.A) 1 else 2
        val body = "answer=" + URLEncoder.encode(answer, StandardCharsets.UTF_8) + "&level=$partNum"

        val request =
            HttpRequest.newBuilder()
                .uri(puzzleUri("/answer"))
                .timeout(Duration.ofMinutes(1))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Cookie", "session=$session")
                .header("User-Agent", "https://github.com/mpichler94/advent-of-code-kotlin by kingkriptor01@gmail.com")
                .POST(BodyPublishers.ofString(body))
                .build()

        val data = client.send(request, BodyHandlers.ofString())
        @Suppress("MagicNumber")
        if (data.statusCode() < 200 || data.statusCode() >= 300) {
            println("${RED}RROR$DEFAULT: Request for answer failed with code ${data.statusCode()}: ${data.headers()}")
            return Result.IO_ERROR
        }

        val document = Jsoup.parse(data.body())
        val article = document.selectFirst("article") ?: return Result.IO_ERROR

        if (article.text().contains("That's the right answer")) {
            println("${BG_GREEN}Answer is correct$DEFAULT")
            return Result.OK
        } else if (
            article.text().contains("Did you already complete it") || article.text().contains("finished every puzzle")
        ) {
            println("${RED}ERROR$DEFAULT: Already answered")
            return Result.ALREADY_ANSWERED
        } else if (article.text().contains("That's not the right answer")) {
            println("${RED}ERROR$DEFAULT: Answer is incorrect:")
            println("    ${article.text()}")
            return Result.INCORRECT
        } else if (article.text().contains("You gave an answer too recently")) {
            val waitTime = Regex("You have (?:(\\d+)m )?(\\d+)s left to wait").find(article.text())
            if (waitTime != null && waitTime.groups.isNotEmpty()) {
                println("${RED}ERROR$DEFAULT: You gave an answer too recently. $waitTime")
                return Result.WAIT
            }
        }

        return Result.IO_ERROR
    }

    internal enum class Result {
        OK,
        ALREADY_ANSWERED,
        INCORRECT,
        WAIT,
        IO_ERROR,
    }
}
