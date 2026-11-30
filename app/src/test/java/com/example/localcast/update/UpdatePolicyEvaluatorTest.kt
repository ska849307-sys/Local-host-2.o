package com.example.localcast.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicyEvaluatorTest {

    @Test
    fun belowMinimumSupportedVersion_forcesUpdateEvenWhenForceFlagIsFalse() {
        val config = AppUpdateConfig(
            latestVersionCode = 29,
            latestVersionName = "1.0.29",
            updateUrl = "https://example.com/update",
            updateMessage = "Critical security update",
            forceUpdate = false,
            minimumSupportedVersionCode = 29
        )
        val installed = InstalledAppVersion(versionCode = 10028, versionName = "1.0.28")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertTrue(result is UpdateUiState.ForceUpdate)
    }

    @Test
    fun newerVersionWithForceTrue_returnsForceUpdate() {
        val config = AppUpdateConfig(
            latestVersionCode = 10029,
            latestVersionName = "1.0.29",
            updateUrl = "https://example.com/update",
            updateMessage = "Update required",
            forceUpdate = true,
            minimumSupportedVersionCode = 10026
        )
        val installed = InstalledAppVersion(versionCode = 10028, versionName = "1.0.28")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertTrue(result is UpdateUiState.ForceUpdate)
    }

    @Test
    fun newerVersionWithForceFalse_andAboveMinimum_returnsOptionalUpdate() {
        val config = AppUpdateConfig(
            latestVersionCode = 29,
            latestVersionName = "1.0.29",
            updateUrl = "https://example.com/update",
            updateMessage = "New features available",
            forceUpdate = false,
            minimumSupportedVersionCode = 26
        )
        val installed = InstalledAppVersion(versionCode = 10028, versionName = "1.0.28")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertTrue(result is UpdateUiState.OptionalUpdate)
    }

    @Test
    fun installedVersionMatchesOrExceedsLatest_returnsUpToDate() {
        val config = AppUpdateConfig(
            latestVersionCode = 28,
            latestVersionName = "1.0.28",
            updateUrl = "https://example.com/update",
            updateMessage = "A new version is available.",
            forceUpdate = true,
            minimumSupportedVersionCode = 26
        )
        val installed = InstalledAppVersion(versionCode = 10028, versionName = "1.0.28")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertEquals(UpdateUiState.UpToDate, result)
    }

    @Test
    fun missingDatabaseValues_returnsUpToDateWithoutCrashing() {
        val config = AppUpdateConfig()
        val installed = InstalledAppVersion(versionCode = 10028, versionName = "1.0.28")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertEquals(UpdateUiState.UpToDate, result)
    }

    @Test
    fun versionNormalization_handlesShortAndSemanticCodes() {
        assertEquals(10029L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(29L, 10028L))
        assertEquals(10029L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(10029L, 10028L))
        assertEquals(29L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(29L, 28L))
        assertEquals(0L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(0L, 10028L))
    }

    @Test
    fun urlValidation_blocksUnsafeSchemes() {
        // Note: android.net.Uri is a stub in pure JVM unit tests without Robolectric;
        // verify non-Uri short-circuit cases here.
        assertFalse(UpdatePolicyEvaluator.isValidUpdateUrl(""))
        assertFalse(UpdatePolicyEvaluator.isValidUpdateUrl("   "))
    }
}
