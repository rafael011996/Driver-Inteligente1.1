package br.com.nexo.driver.update

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicyTest {
    @Test
    fun `release tag maps to the version code the CI publishes`() {
        assertEquals(107L, UpdatePolicy.versionCodeFromTag("v1.1.7"))
        assertEquals(100L, UpdatePolicy.versionCodeFromTag("v1.1.0"))
        assertEquals(212L, UpdatePolicy.versionCodeFromTag(" v1.1.112 "))
        assertEquals("1.1.7", UpdatePolicy.versionNameFromTag("v1.1.7"))
    }

    @Test
    fun `tags that this app did not publish are ignored`() {
        assertNull(UpdatePolicy.versionCodeFromTag("build-5"))
        assertNull(UpdatePolicy.versionCodeFromTag("v2.0.1"))
        assertNull(UpdatePolicy.versionCodeFromTag("v1.1.x"))
        assertNull(UpdatePolicy.versionCodeFromTag(""))
    }

    @Test
    fun `only a higher version code counts as an update`() {
        assertTrue(UpdatePolicy.isNewer(107L, 105L))
        assertFalse(UpdatePolicy.isNewer(105L, 105L))
        assertFalse(UpdatePolicy.isNewer(104L, 105L))
        assertTrue(UpdatePolicy.isNewer(101L, 2L))
    }

    @Test
    fun `downloads are limited to https GitHub hosts`() {
        assertTrue(UpdatePolicy.isAllowedDownloadUrl("https://github.com/rafael011996/Driver-Inteligente1.1/releases/download/v1.1.7/app.apk"))
        assertTrue(UpdatePolicy.isAllowedDownloadUrl("https://release-assets.githubusercontent.com/github-production-release-asset/1/app.apk"))
        assertTrue(UpdatePolicy.isAllowedDownloadUrl("https://objects.githubusercontent.com/github-production-release-asset-2e65be/1/app.apk"))
        assertFalse(UpdatePolicy.isAllowedDownloadUrl("http://github.com/rafael011996/x/app.apk"))
        assertFalse(UpdatePolicy.isAllowedDownloadUrl("https://evil.example.com/app.apk"))
        assertFalse(UpdatePolicy.isAllowedDownloadUrl("https://github.com.evil.example.com/app.apk"))
        assertFalse(UpdatePolicy.isAllowedDownloadUrl("https://api.github.com/repos/x/y"))
        assertFalse(UpdatePolicy.isAllowedDownloadUrl("not a url"))
        assertFalse(UpdatePolicy.isAllowedDownloadUrl("file:///sdcard/app.apk"))
    }

    @Test
    fun `sha256 digests are normalized and validated`() {
        val hex = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        assertEquals(hex, UpdatePolicy.normalizeSha256("sha256:" + hex.uppercase()))
        assertEquals(hex, UpdatePolicy.normalizeSha256(hex))
        assertNull(UpdatePolicy.normalizeSha256("sha256:abc"))
        assertNull(UpdatePolicy.normalizeSha256("md5:$hex"))
        assertNull(UpdatePolicy.normalizeSha256(null))
    }

    @Test
    fun `sha256 of a file matches the known digest`() {
        val file = File.createTempFile("update", ".bin")
        try {
            file.writeText("abc")
            assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                UpdatePolicy.sha256Hex(file),
            )
        } finally {
            file.delete()
        }
    }
}
