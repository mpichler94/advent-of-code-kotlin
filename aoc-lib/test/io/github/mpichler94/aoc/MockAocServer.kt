package io.github.mpichler94.aoc

import java.net.URI
import java.util.concurrent.TimeUnit
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest

internal class MockAocServer : AutoCloseable {
    private val server = MockWebServer()

    val baseUrl: URI
        get() = server.url("/").toUri()

    val requestCount: Int
        get() = server.requestCount

    fun enqueue(response: MockResponse) {
        server.enqueue(response)
    }

    fun takeRequest(): RecordedRequest =
        server.takeRequest(1, TimeUnit.SECONDS) ?: error("No request recorded within one second")

    fun takeRequests(expectedCount: Int): List<RecordedRequest> {
        val requests = List(expectedCount) { takeRequest() }
        check(requestCount == expectedCount) {
            "Expected $expectedCount requests but MockWebServer recorded $requestCount"
        }
        return requests
    }

    override fun close() {
        server.shutdown()
    }
}
