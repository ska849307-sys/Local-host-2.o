package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.localcast.ui.tv.TvSeekManager
import com.example.localcast.viewmodel.LocalCastViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LocalCast", appName)
    }

    @Test
    fun `test skip tap updates position by ten seconds`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = LocalCastViewModel(app)
        val initialPos = viewModel.currentPositionMs.value
        viewModel.onSkipTap(1)
        assertEquals(initialPos + 10_000L, viewModel.currentPositionMs.value)
        assertEquals(10, viewModel.skipTapSeconds.value)
        assertEquals(1, viewModel.skipTapEventId.value)
    }

    @Test
    fun `test consecutive skip taps accumulate 10s 20s 30s for YouTube effect`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = LocalCastViewModel(app)
        val initialPos = viewModel.currentPositionMs.value

        viewModel.onSkipTap(1)
        assertEquals(10, viewModel.skipTapSeconds.value)
        assertEquals("+10s", viewModel.skipHoldState.value.currentRateLabel)

        viewModel.onSkipTap(1)
        assertEquals(20, viewModel.skipTapSeconds.value)
        assertEquals("+20s", viewModel.skipHoldState.value.currentRateLabel)
        assertEquals(initialPos + 20_000L, viewModel.currentPositionMs.value)

        // Switching direction resets streak to 10s
        viewModel.onSkipTap(-1)
        assertEquals(10, viewModel.skipTapSeconds.value)
        assertEquals("-10s", viewModel.skipHoldState.value.currentRateLabel)
    }

    @Test
    fun `test TvSeekManager accumulates forward and resets on direction change`() {
        TvSeekManager.reset()
        val first = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 60_000L, duration = 600_000L)
        assertEquals(10, first.accumulatedSeconds)
        assertEquals(70_000L, first.targetPositionMs)

        val second = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 70_000L, duration = 600_000L)
        assertEquals(20, second.accumulatedSeconds)
        assertEquals(80_000L, second.targetPositionMs)

        val rewind = TvSeekManager.calculateSeek(forward = false, isUiVisible = false, currentPos = 80_000L, duration = 600_000L)
        assertEquals(10, rewind.accumulatedSeconds)
        assertEquals(70_000L, rewind.targetPositionMs)
        TvSeekManager.reset()
    }

    @Test
    fun `test gamepad customization save and restore`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = LocalCastViewModel(app)
        viewModel.updateGamepadOverallScale(1.25f)
        viewModel.updateGamepadVerticalOffset(25f)
        viewModel.saveGamepadCustomization()

        assertEquals(1.25f, viewModel.gamepadCustomization.value.overallScale, 0.01f)
        assertEquals(25f, viewModel.gamepadCustomization.value.verticalOffset, 0.01f)
    }

    @Test
    fun `test debounce drops rapid duplicate clicks`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = LocalCastViewModel(app)

        val firstClick = viewModel.sendRemoteCommand("LEFT")
        assertTrue("First click must be accepted", firstClick)

        // Rapid duplicate click within 50ms must be dropped to prevent double navigation
        val duplicateClick = viewModel.sendRemoteCommand("LEFT")
        assertFalse("Rapid duplicate click must be rejected by debounce", duplicateClick)
    }

    @Test
    fun `test analog stick deadzone prevents packet flooding`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = LocalCastViewModel(app)

        // Micro-movements within deadzone (< 0.40f) should not trigger any command
        viewModel.onAnalogStickMove(0.15f, 0.10f)
        assertEquals(null, viewModel.lastRemoteCommand.value)

        // Significant movement past deadzone (> 0.40f) triggers clean single command
        viewModel.onAnalogStickMove(-0.80f, 0.05f)
        assertEquals("Stick: LEFT", viewModel.lastRemoteCommand.value)
    }
}
