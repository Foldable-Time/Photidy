package app.photidy.core.model

/** Latest GitHub release information used by the in-app update check. */
data class AppRelease(
    val versionName: String,
    val releaseUrl: String,
    val downloadUrl: String? = null,
)

object AppVersions {

    /** True only when [candidate] is a strictly newer dotted numeric version than [current]. */
    fun isNewer(candidate: String, current: String): Boolean {
        val next = parse(candidate) ?: return false
        val now = parse(current) ?: return false
        val size = maxOf(next.size, now.size)
        for (index in 0 until size) {
            val nextPart = next.getOrElse(index) { 0 }
            val nowPart = now.getOrElse(index) { 0 }
            if (nextPart != nowPart) return nextPart > nowPart
        }
        return false
    }

    private fun parse(version: String): List<Int>? {
        val trimmed = version.trim().removePrefix("v").removePrefix("V")
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split('.')
        val numbers = ArrayList<Int>(parts.size)
        for (part in parts) {
            val digits = part.takeWhile { it.isDigit() }
            if (digits.isEmpty()) return null
            numbers += digits.toIntOrNull() ?: return null
        }
        return numbers
    }
}
