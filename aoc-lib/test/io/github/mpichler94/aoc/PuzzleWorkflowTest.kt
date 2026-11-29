package io.github.mpichler94.aoc

import java.net.URI
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import okhttp3.mockwebserver.MockResponse
import org.junit.jupiter.api.io.TempDir

class PuzzleWorkflowTest {
    @TempDir lateinit var tempDir: Path

    @Test
    fun puzzleDownloadsAndCachesExampleAndInput() {
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody("<pre>example input</pre>"))
            server.enqueue(MockResponse().setBody("puzzle input\n"))
            val fileAccess = FileAccess(tempDir.toFile(), "test-session")
            val puzzle = puzzle(fileAccess, server.baseUrl)

            assertEquals("example input", puzzle.getExampleInput())
            assertEquals("example input", puzzle.getExampleInput())
            assertEquals("puzzle input\n", puzzle.getInput())
            assertEquals("puzzle input\n", puzzle.getInput())
            assertEquals(
                listOf("/2023/day/7", "/2023/day/7/input"),
                server.takeRequests(2).map { it.path },
            )
        }
    }

    @Test
    fun puzzleSavesSuccessfulAnswersAndSuppressesDuplicateSubmissions() {
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody("<article>Keep going.</article>"))
            server.enqueue(MockResponse().setBody("<article>That's the right answer!</article>"))
            val fileAccess = FileAccess(tempDir.toFile(), "test-session")
            val puzzle = puzzle(fileAccess, server.baseUrl)

            puzzle.submit(Part.A, "42")
            puzzle.submit(Part.A, "42")

            assertEquals("42", fileAccess.getAnswer(2023, 7, Part.A))
            assertEquals(
                listOf("/2023/day/7", "/2023/day/7/answer"),
                server.takeRequests(2).map { it.path },
            )
        }
    }

    @Test
    fun puzzleRemembersIncorrectAnswersAndDoesNotResubmitThem() {
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody("<article>Keep going.</article>"))
            server.enqueue(MockResponse().setBody("<article>That's not the right answer.</article>"))
            server.enqueue(MockResponse().setBody("<article>Keep going.</article>"))
            val fileAccess = FileAccess(tempDir.toFile(), "test-session")
            val puzzle = puzzle(fileAccess, server.baseUrl)

            puzzle.submit(Part.B, "wrong")
            puzzle.submit(Part.B, "wrong")

            assertEquals(listOf("wrong"), fileAccess.getBadAnswers(2023, 7, Part.B))
            assertEquals(
                listOf("/2023/day/7", "/2023/day/7/answer", "/2023/day/7"),
                server.takeRequests(3).map { it.path },
            )
        }
    }

    @Test
    fun dayRunsSolutionAgainstExampleAndInputUsingIsolatedDependencies() {
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody("4\n5\n"))
            server.enqueue(MockResponse().setBody("<article>Keep going.</article>"))
            server.enqueue(MockResponse().setBody("<article>That's the right answer!</article>"))
            val fileAccess = FileAccess(tempDir.toFile(), "test-session")
            val solution = SumSolution()

            Day(2023, 7, solution, null, true, fileAccess, server.baseUrl)

            assertEquals(listOf("1\n2", "4\n5"), solution.parsedInputs)
            assertEquals("9", fileAccess.getAnswer(2023, 7, Part.A))
            val requests = server.takeRequests(3)
            assertEquals(
                listOf("/2023/day/7/input", "/2023/day/7", "/2023/day/7/answer"),
                requests.map { it.path },
            )
            assertTrue(requests.all { it.getHeader("Cookie") == "session=test-session" })
        }
    }

    private fun puzzle(fileAccess: FileAccess, baseUrl: URI) =
        Puzzle(2023, 7, true, PuzzleDependencies(fileAccess, baseUrl))

    private class SumSolution : PartSolution() {
        val parsedInputs = mutableListOf<String>()
        private var values = emptyList<Int>()

        override fun parseInput(text: String) {
            parsedInputs.add(text)
            values = text.lines().map(String::toInt)
        }

        override fun getExampleInput(): String = "1\n2"

        override fun getExampleAnswer(): Any = 3

        override fun compute(): Any = values.sum()
    }
}
