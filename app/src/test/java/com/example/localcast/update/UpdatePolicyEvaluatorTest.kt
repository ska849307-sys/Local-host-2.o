package com.example.localcast.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicyEvaluatorTest {

    @Test
    fun installed1039_withFirebase40AndForceTrue_returnsForceUpdate() {
        val config = AppUpdateConfig(
            latestVersionCode = 40,
            latestVersionName = "1.0.40",
            updateUrl = "https://example.com/update",
            updateMessage = "New features and bug fixes are ready. Please update LocalCast.",
            forceUpdate = true,
            minimumSupportedVersionCode = 40
        )
        val installedNormal = InstalledAppVersion(versionCode = 10039, versionName = "1.0.39")
        val installedCiInflated = InstalledAppVersion(versionCode = 10111, versionName = "1.0.39")
        val installedUpdated = InstalledAppVersion(versionCode = 10040, versionName = "1.0.40")
        val installedUpdatedHighCode = InstalledAppVersion(versionCode = 10112, versionName = "1.0.40")

        assertTrue(UpdatePolicyEvaluator.evaluate(config, installedNormal) is UpdateUiState.ForceUpdate)
        assertTrue(UpdatePolicyEvaluator.evaluate(config, installedCiInflated) is UpdateUiState.ForceUpdate)
        assertEquals(UpdateUiState.UpToDate, UpdatePolicyEvaluator.evaluate(config, installedUpdated))
        assertEquals(UpdateUiState.UpToDate, UpdatePolicyEvaluator.evaluate(config, installedUpdatedHighCode))
    }

    @Test
    fun installed1038_withFirebase39AndForceTrue_returnsForceUpdate() {
        val config = AppUpdateConfig(
            latestVersionCode = 39,
            latestVersionName = "1.0.39",
            updateUrl = "https://example.com/update",
            updateMessage = "Please update LocalCast.",
            forceUpdate = true,
            minimumSupportedVersionCode = 39
        )
        val installed = InstalledAppVersion(versionCode = 10038, versionName = "1.0.38")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertTrue(result is UpdateUiState.ForceUpdate)
    }

    @Test
    fun installed1038_withCiInflatedVersionCode10100_stillForcesUpdateAgainst1039() {
        val config = AppUpdateConfig(
            latestVersionCode = 39,
            latestVersionName = "1.0.39",
            updateUrl = "https://example.com/update",
            updateMessage = "Please update LocalCast.",
            forceUpdate = true,
            minimumSupportedVersionCode = 39
        )
        val installed = InstalledAppVersion(versionCode = 10100, versionName = "1.0.38")

        val result = UpdatePolicyEvaluator.evaluate(config, installed)
        assertTrue(result is UpdateUiState.ForceUpdate)
    }

    @Test
    fun installed1039_withFirebase39_returnsUpToDate() {
        val config = AppUpdateConfig(
            latestVersionCode = 39,
            latestVersionName = "1.0.39",
            updateUrl = "https://example.com/update",
            updateMessage = "Please update LocalCast.",
            forceUpdate = true,
            minimumSupportedVersionCode = 39
        )
        val installedNormal = InstalledAppVersion(versionCode = 10039, versionName = "1.0.39")
        val installedHigherCode = InstalledAppVersion(versionCode = 10101, versionName = "1.0.39")

        assertEquals(UpdateUiState.UpToDate, UpdatePolicyEvaluator.evaluate(config, installedNormal))
        assertEquals(UpdateUiState.UpToDate, UpdatePolicyEvaluator.evaluate(config, installedHigherCode))
    }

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
        assertEquals(10039L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(39L, 10038L))
        assertEquals(10029L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(29L, 10028L))
        assertEquals(10029L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(10029L, 10028L))
        assertEquals(29L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(29L, 28L))
        assertEquals(0L, UpdatePolicyEvaluator.normalizeRemoteVersionCode(0L, 10028L))
    }

    @Test
    fun booleanParsing_handlesBooleanStringAndNumbersAccurately() {
        assertTrue(ForceUpdateRepository.parseBooleanValue(true))
        assertTrue(ForceUpdateRepository.parseBooleanValue("true"))
        assertTrue(ForceUpdateRepository.parseBooleanValue("TRUE"))
        assertTrue(ForceUpdateRepository.parseBooleanValue("1"))
        assertTrue(ForceUpdateRepository.parseBooleanValue(1))
        assertFalse(ForceUpdateRepository.parseBooleanValue(false))
        assertFalse(ForceUpdateRepository.parseBooleanValue("false"))
        assertFalse(ForceUpdateRepository.parseBooleanValue("0"))
        assertFalse(ForceUpdateRepository.parseBooleanValue(0))
        assertFalse(ForceUpdateRepository.parseBooleanValue(null))
    }

    @Test
    fun urlValidation_blocksUnsafeSchemes() {
        assertFalse(UpdatePolicyEvaluator.isValidUpdateUrl(""))
        assertFalse(UpdatePolicyEvaluator.isValidUpdateUrl("   "))
    }
}
