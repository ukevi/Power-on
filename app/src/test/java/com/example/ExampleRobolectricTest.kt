package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.AutoPowerOnStatus
import com.example.model.CheckStatus
import com.example.model.ChipsetFamily
import com.example.model.OemBootProfile
import com.example.system.AutoPowerController
import com.example.system.HardwareCompatibilityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Power On", appName)
    }

    @Test
    fun `compatibility scan evaluates all four required checks for Galaxy A03`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = HardwareCompatibilityEngine(context)
        val snapshot = engine.collectSnapshot().copy(
            manufacturer = "samsung",
            brand = "samsung",
            model = "SM-A035F",
            device = "a03",
            hardware = "ums9230",
            isSamsung = true,
            chipsetFamily = ChipsetFamily.UNISOC
        )
        val report = engine.evaluateCompatibility(snapshot, OemBootProfile.AUTO_DETECT)

        assertEquals(4, report.items.size)
        val ids = report.items.map { it.id }
        assertTrue(ids.contains("boot_on_charger"))
        assertTrue(ids.contains("firmware_mod"))
        assertTrue(ids.contains("system_signature"))
        assertTrue(ids.contains("bootloader_mod"))
        assertTrue(report.overallSummaryEn.contains("Unisoc"))
        assertEquals(CheckStatus.HARDWARE_LIMITED, report.items.first { it.id == "firmware_mod" }.status)
    }

    @Test
    fun `controller activates OS monitor for standard APK`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = HardwareCompatibilityEngine(context)
        val snapshot = engine.collectSnapshot().copy(
            isSystemApp = false,
            processUid = 10123,
            hasRebootPermission = false,
            chipsetFamily = ChipsetFamily.UNISOC
        )
        val controller = AutoPowerController()

        val enableResult = controller.setAutoPowerOn(enable = true, snapshot = snapshot)
        assertTrue(enableResult.desiredEnabled)
        assertEquals(AutoPowerOnStatus.ACTIVE_OS_MONITOR, enableResult.newStatus)

        val disableResult = controller.setAutoPowerOn(enable = false, snapshot = snapshot)
        assertFalse(disableResult.desiredEnabled)
        assertEquals(AutoPowerOnStatus.DISABLED, disableResult.newStatus)
    }
}
