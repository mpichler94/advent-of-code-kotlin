package io.github.mpichler94.aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.io.TempDir

class FileAccessTest {
    @TempDir lateinit var tempDir: Path

    @Test
    fun readsTokenAndKeepsPuzzleDataScopedToThatToken() {
        Files.writeString(tempDir.resolve("token"), "first-session")
        val fileAccess = FileAccess(tempDir.toFile())

        assertEquals("first-session", fileAccess.getToken())
        fileAccess.saveExampleInput(2023, 7, "example")
        fileAccess.saveInput(2023, 7, "input")
        fileAccess.saveAnswer(2023, 7, Part.A, "42")
        fileAccess.saveBadAnswer(2023, 7, Part.A, "wrong")
        fileAccess.saveBadAnswer(2023, 7, Part.A, "also wrong")

        assertEquals("example", fileAccess.getExampleInput(2023, 7))
        assertEquals("input", fileAccess.getInput(2023, 7))
        assertEquals("42", fileAccess.getAnswer(2023, 7, Part.A))
        assertEquals(listOf("wrong", "also wrong"), fileAccess.getBadAnswers(2023, 7, Part.A))
        assertNull(FileAccess(tempDir.toFile(), "second-session").getInput(2023, 7))
    }
}
