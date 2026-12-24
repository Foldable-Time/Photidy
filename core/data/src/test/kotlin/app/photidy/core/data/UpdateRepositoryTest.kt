package app.photidy.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateRepositoryTest {

    @Test
    fun `parses version release url and apk asset`() {
        val json = """
            {
              "tag_name": "v1.2.9",
              "html_url": "https://github.com/Foldable-Time/Photidy/releases/tag/v1.2.9",
              "assets": [
                {
                  "name": "Photidy-1.2.9-debug-signed.apk",
                  "browser_download_url": "https://example.com/debug.apk"
                },
                {
                  "name": "Photidy-1.2.9.apk",
                  "browser_download_url": "https://example.com/Photidy-1.2.9.apk"
                }
              ]
            }
        """.trimIndent()

        val release = parseRelease(json)

        assertEquals("1.2.9", release?.versionName)
        assertEquals(
            "https://github.com/Foldable-Time/Photidy/releases/tag/v1.2.9",
            release?.releaseUrl,
        )
        assertEquals("https://example.com/Photidy-1.2.9.apk", release?.downloadUrl)
    }

    @Test
    fun `falls back to release page when no apk asset exists`() {
        val json = """
            {
              "tag_name": "1.3.0",
              "html_url": "https://github.com/Foldable-Time/Photidy/releases/tag/v1.3.0",
              "assets": []
            }
        """.trimIndent()

        val release = parseRelease(json)

        assertEquals("1.3.0", release?.versionName)
        assertNull(release?.downloadUrl)
    }

    @Test
    fun `malformed payloads return null`() {
        assertNull(parseRelease("not json"))
        assertNull(parseRelease("{}"))
        assertNull(parseRelease("""{"tag_name":"1.2.9"}"""))
    }
}
