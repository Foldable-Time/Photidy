package app.photidy.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {

    @Test
    fun `newer patch minor and major versions are detected`() {
        assertTrue(AppVersions.isNewer("1.2.9", "1.2.8"))
        assertTrue(AppVersions.isNewer("1.3.0", "1.2.9"))
        assertTrue(AppVersions.isNewer("2.0.0", "1.9.9"))
        assertTrue(AppVersions.isNewer("1.10.0", "1.9.0"))
    }

    @Test
    fun `same or older versions are not newer`() {
        assertFalse(AppVersions.isNewer("1.2.8", "1.2.8"))
        assertFalse(AppVersions.isNewer("1.2.7", "1.2.8"))
        assertFalse(AppVersions.isNewer("1.2", "1.2.0"))
        assertFalse(AppVersions.isNewer("0.9.9", "1.0.0"))
    }

    @Test
    fun `v prefix and release suffixes are tolerated`() {
        assertTrue(AppVersions.isNewer("v1.2.9", "1.2.8"))
        assertTrue(AppVersions.isNewer("1.2.9-rc1", "1.2.8"))
        assertFalse(AppVersions.isNewer("1.2.8-beta1", "1.2.8"))
    }

    @Test
    fun `invalid versions never trigger an update`() {
        assertFalse(AppVersions.isNewer("", "1.2.8"))
        assertFalse(AppVersions.isNewer("nightly", "1.2.8"))
        assertFalse(AppVersions.isNewer("1.2.9", "unknown"))
    }
}
