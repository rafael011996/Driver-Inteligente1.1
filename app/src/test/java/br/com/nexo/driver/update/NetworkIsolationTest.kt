package br.com.nexo.driver.update

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The app declares INTERNET only so it can check GitHub Releases. This guardrail keeps every
 * network class inside the `update` package, so offer, OCR, location and profile code can never
 * open a connection by accident.
 */
class NetworkIsolationTest {
    private val forbidden = listOf(
        "java.net.",
        "javax.net.",
        "HttpURLConnection",
        "URLConnection",
        "okhttp",
        "android.net.http",
        "WebView",
    )

    @Test
    fun `only the update package may use network classes`() {
        val root = listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory }
        val offenders = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { "/update/" !in it.invariantSeparatorsPath }
            .flatMap { file ->
                val text = file.readText()
                forbidden.filter { it in text }.map { "${file.name} usa $it" }
            }
            .toList()

        assertEquals(emptyList<String>(), offenders)
    }
}
