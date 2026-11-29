package io.github.mpichler94.aoc

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import okhttp3.mockwebserver.MockResponse
import org.junit.jupiter.api.io.TempDir

class ApiClientTest {
    @TempDir lateinit var tempDir: Path

    @Test
    fun getInputUsesPuzzleInputEndpointAndSessionCookie() {
        val input = "line one\nline two\n"
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody(input))
            val client = apiClient(server)

            assertEquals(input, client.getInput())
            val request = server.takeRequests(1).single()
            assertEquals("GET", request.method)
            assertEquals("/2023/day/7/input", request.path)
            assertEquals("session=test-session", request.getHeader("Cookie"))
        }
    }

    @Test
    fun getExampleExtractsExampleAndPersistsBothSavedAnswers() {
        val fileAccess = FileAccess(tempDir.toFile(), "test-session")
        val page =
            """
            <article><p>For example, if you have 1.</p><pre>alpha
            beta</pre><p>Your puzzle answer was <code>123</code>.</p>
            <p>Your puzzle answer was <code>456</code>.</p></article>
            """
                .trimIndent()
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody(page))
            val client = apiClient(server, fileAccess)

            assertEquals("alpha\nbeta", client.getExample())
            assertEquals("123", fileAccess.getAnswer(2023, 7, Part.A))
            assertEquals("456", fileAccess.getAnswer(2023, 7, Part.B))
            assertEquals("/2023/day/7", server.takeRequests(1).single().path)
        }
    }

    @Test
    fun submitEncodesAnswerAndReturnsCorrectAnswerResult() {
        MockAocServer().use { server ->
            server.enqueue(MockResponse().setBody("<article>That's the right answer!</article>"))
            val client = apiClient(server)

            assertEquals(ApiClient.Result.OK, client.submit("two words & more", Part.B))
            val request = server.takeRequests(1).single()
            assertEquals("POST", request.method)
            assertEquals("/2023/day/7/answer", request.path)
            assertEquals("answer=two+words+%26+more&level=2", request.body.readUtf8())
            assertEquals("session=test-session", request.getHeader("Cookie"))
        }
    }

    @Test
    fun submitClassifiesIncorrectAlreadyAnsweredAndWaitResponses() {
        val responses =
            listOf(
                "That's not the right answer",
                "Did you already complete it?",
                "You have already finished every puzzle",
                "You gave an answer too recently. You have 1m 5s left to wait.",
                "No matching result",
            )
        MockAocServer().use { server ->
            responses.forEach { response ->
                server.enqueue(MockResponse().setBody("<article>$response</article>"))
            }
            val client = apiClient(server)

            assertEquals(ApiClient.Result.INCORRECT, client.submit("wrong", Part.A))
            assertEquals(ApiClient.Result.ALREADY_ANSWERED, client.submit("done", Part.A))
            assertEquals(ApiClient.Result.ALREADY_ANSWERED, client.submit("finished", Part.A))
            assertEquals(ApiClient.Result.WAIT, client.submit("later", Part.A))
            assertEquals(ApiClient.Result.IO_ERROR, client.submit("unknown", Part.A))
            val requests = server.takeRequests(responses.size)
            assertEquals("answer=wrong&level=1", requests.first().body.readUtf8())
            assertEquals(5, requests.count { it.method == "POST" })
        }
    }

    @Test
    fun unsuccessfulResponsesAreHandledByEachApiOperation() {
        MockAocServer().use { server ->
            repeat(3) { server.enqueue(MockResponse().setResponseCode(503).setBody("unavailable")) }
            val client = apiClient(server)

            assertEquals("", client.getInput())
            assertEquals(ApiClient.Result.IO_ERROR, client.submit("answer", Part.A))
            assertFailsWith<java.io.IOException> { client.getExample() }
            assertEquals(
                listOf("/2023/day/7/input", "/2023/day/7/answer", "/2023/day/7"),
                server.takeRequests(3).map { it.path },
            )
        }
    }

    private fun apiClient(server: MockAocServer, fileAccess: FileAccess = FileAccess(tempDir.toFile())): ApiClient =
        ApiClient("test-session", 2023, 7, server.baseUrl, fileAccess)
}
