package app.photidy.core.localization

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Keeps every translated `strings.xml` aligned with the default English resource set. */
class LocalizationResourcesTest {

    @Test
    fun `all locales define the same string and plural keys`() {
        val resDir = resourcesDir()
        val base = keysOf(File(resDir, "values/strings.xml"))
        assertTrue("Base strings.xml should not be empty", base.isNotEmpty())
        val locales = resDir.listFiles()
            .orEmpty()
            .filter { it.isDirectory && it.name.startsWith("values-") }
        assertTrue("Expected translated locales", locales.isNotEmpty())
        locales.sortedBy { it.name }.forEach { localeDir ->
            val file = File(localeDir, "strings.xml")
            assertTrue("Missing ${file.path}", file.isFile)
            val keys = keysOf(file)
            assertEquals(
                "${localeDir.name} is out of sync: missing=${base - keys}, extra=${keys - base}",
                base,
                keys,
            )
        }
    }

    private fun keysOf(file: File): Set<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val resources = document.documentElement
        val keys = LinkedHashSet<String>()
        val nodes = resources.childNodes
        for (index in 0 until nodes.length) {
            val node = nodes.item(index)
            if (node is Element && (node.tagName == "string" || node.tagName == "plurals")) {
                val name = node.getAttribute("name")
                assertTrue("Duplicate key $name in ${file.name}", keys.add(name))
            }
        }
        return keys
    }

    private fun resourcesDir(): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val direct = File(dir, "src/main/res")
            if (File(direct, "values/strings.xml").isFile) return direct
            val nested = File(dir, "core/localization/src/main/res")
            if (File(nested, "values/strings.xml").isFile) return nested
            dir = dir.parentFile
        }
        error("Unable to locate core/localization resources")
    }
}
