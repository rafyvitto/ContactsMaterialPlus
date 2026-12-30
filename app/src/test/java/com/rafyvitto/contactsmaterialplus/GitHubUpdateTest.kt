package com.rafyvitto.contactsmaterialplus

import com.rafyvitto.contactsmaterialplus.update.GitHubRelease
import com.rafyvitto.contactsmaterialplus.update.GitHubUpdateMath
import com.rafyvitto.contactsmaterialplus.update.ReleaseAsset
import com.rafyvitto.contactsmaterialplus.update.UpdateStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateTest {

    private fun release(tag: String, draft: Boolean = false) = GitHubRelease(
        tagName = tag, name = tag, body = "", htmlUrl = "https://github.com/x/y/releases/tag/$tag",
        publishedAt = "2026-12-22T21:20:00Z", isPrerelease = tag.contains('-'), isDraft = draft,
        apkUrl = null, apkSize = null,
    )

    @Test
    fun sameVersionIsUpToDate() {
        assertFalse(GitHubUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.0-alpha"))
        assertEquals(0, GitHubUpdateMath.compareVersions("1.7", "v1.7.0"))
    }

    @Test
    fun newerVersionsAreDetected() {
        assertTrue(GitHubUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.2.0-alpha"))
        assertTrue(GitHubUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.0")) // stable beats pre-release
        assertTrue(GitHubUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.0-beta"))
        assertTrue(GitHubUpdateMath.isUpdateAvailable("0.1.0-alpha.2", "v0.1.0-alpha.10")) // numeric, not text
        assertTrue(GitHubUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.0-alpha.1"))
        assertFalse(GitHubUpdateMath.isUpdateAvailable("0.2.0", "v0.1.9"))
        assertFalse(GitHubUpdateMath.isUpdateAvailable("0.1.0", ""))
    }

    @Test
    fun newestSkipsDraftsAndComparesByVersion() {
        val releases = listOf(release("v0.1.0-alpha"), release("v0.3.0-alpha", draft = true), release("v0.2.0-alpha"))
        assertEquals("v0.2.0-alpha", GitHubUpdateMath.newest(releases)?.tagName)
        val status = GitHubUpdateMath.statusFor("0.1.0-alpha", releases)
        assertTrue(status is UpdateStatus.UpdateAvailable)
        assertTrue(GitHubUpdateMath.statusFor("0.1.0-alpha", emptyList()) is UpdateStatus.Error)
    }

    @Test
    fun picksTheAppApk() {
        val assets = listOf(
            ReleaseAsset("notes.txt", "https://x/notes.txt", 10),
            ReleaseAsset("other.apk", "https://x/other.apk", 10),
            ReleaseAsset("ContactsMaterialPlus-0.2.0-alpha.apk", "https://x/pm.apk", 10),
        )
        assertEquals("https://x/pm.apk", GitHubUpdateMath.pickApk(assets)?.downloadUrl)
        assertEquals("https://x/other.apk", GitHubUpdateMath.pickApk(assets.take(2))?.downloadUrl)
        assertNull(GitHubUpdateMath.pickApk(listOf(ReleaseAsset("app.apk", "http://insecure/app.apk", 1))))
    }

    @Test
    fun releaseNotesBecomePlainText() {
        val md = "> [!WARNING]\n> **Early alpha.**\n\n### Highlights\n- Item `one`\n- See the [README](https://x)"
        assertEquals("Early alpha.\n\nHighlights\n• Item one\n• See the README", GitHubUpdateMath.plainNotes(md))
    }

    @Test
    fun formatsSizeAndDate() {
        assertEquals("5.3 MB", GitHubUpdateMath.formatSize(5_276_441))
        assertEquals("2026-12-22", GitHubUpdateMath.formatDate("2026-12-22T21:20:00Z"))
        assertNull(GitHubUpdateMath.formatSize(0))
    }

    @Test
    fun autoCheckThrottle_respectsIntervalAndClockSkew() {
        val interval = GitHubUpdateMath.AUTO_CHECK_INTERVAL_MS
        assertTrue(GitHubUpdateMath.shouldAutoCheck(lastCheckedAtMs = 0L, nowMs = 1_000L))
        assertFalse(GitHubUpdateMath.shouldAutoCheck(lastCheckedAtMs = 10_000L, nowMs = 10_000L + interval - 1L))
        assertTrue(GitHubUpdateMath.shouldAutoCheck(lastCheckedAtMs = 10_000L, nowMs = 10_000L + interval))
        assertTrue(GitHubUpdateMath.shouldAutoCheck(lastCheckedAtMs = 50_000L, nowMs = 10_000L))
    }

    @Test
    fun updateDialogVisibility_respectsSkippedAndSessionDismissedVersions() {
        assertTrue(
            GitHubUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.5-alpha",
                skippedTag = null,
                sessionDismissedTag = null,
            ),
        )
        assertFalse(
            GitHubUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.5-alpha",
                skippedTag = "0.1.5-alpha",
                sessionDismissedTag = null,
            ),
        )
        assertFalse(
            GitHubUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.5-alpha",
                skippedTag = null,
                sessionDismissedTag = "V0.1.5-alpha",
            ),
        )
        // A newer release overrides a previously skipped older tag
        assertTrue(
            GitHubUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.6-alpha",
                skippedTag = "v0.1.5-alpha",
                sessionDismissedTag = "v0.1.5-alpha",
            ),
        )
        assertFalse(
            GitHubUpdateMath.shouldShowUpdateDialog(
                availableTag = "   ",
                skippedTag = null,
                sessionDismissedTag = null,
            ),
        )
    }

    @Test
    fun sanitizeApkFileName_andDownloadFraction_handleEdgeCases() {
        assertEquals(
            "ContactsMaterialPlus-0.1.5-alpha.apk",
            GitHubUpdateMath.sanitizeApkFileName("ContactsMaterialPlus-0.1.5-alpha.apk", "v0.1.5-alpha"),
        )
        assertEquals(
            "evil.apk",
            GitHubUpdateMath.sanitizeApkFileName("../../etc/evil.apk", "v0.1.5-alpha"),
        )
        assertEquals(
            "ContactsMaterialPlus-v0.1.5-alpha.apk",
            GitHubUpdateMath.sanitizeApkFileName(null, "v0.1.5-alpha"),
        )
        assertEquals(
            "custom_build.apk",
            GitHubUpdateMath.sanitizeApkFileName("custom build", "v0.1.5-alpha"),
        )

        assertNull(GitHubUpdateMath.downloadFraction(downloadedBytes = 1024L, totalBytes = -1L))
        assertNull(GitHubUpdateMath.downloadFraction(downloadedBytes = 1024L, totalBytes = 0L))
        assertEquals(0.5f, GitHubUpdateMath.downloadFraction(500L, 1000L)!!, 0.001f)
        assertEquals(1.0f, GitHubUpdateMath.downloadFraction(2000L, 1000L)!!, 0.001f)
    }
}
