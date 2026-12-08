package com.example

import com.example.model.AutoPowerOnStatus
import com.example.model.ChipsetFamily
import com.example.model.HardwareProbeSnapshot
import com.example.system.AutoPowerController
import com.example.system.HardwareCompatibilityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `detects Samsung Galaxy A03 as Unisoc T606 instead of Exynos`() {
        val a03 = HardwareCompatibilityEngine.detectChipsetFamily(
            model = "SM-A035F",
            device = "a03",
            hardware = "ums9230",
            board = "ums9230_nico",
            platform = "ums9230",
            chipname = "T606"
        )
        assertEquals(ChipsetFamily.UNISOC, a03)

        val a03s = HardwareCompatibilityEngine.detectChipsetFamily(
            model = "SM-A037F",
            device = "a03s",
            hardware = "mt6765",
            board = "a03s",
            platform = "mt6765",
            chipname = ""
        )
        assertEquals(ChipsetFamily.MEDIATEK, a03s)

        val exynos = HardwareCompatibilityEngine.detectChipsetFamily(
            model = "SM-A536B",
            device = "a53x",
            hardware = "s5e8825",
            board = "s5e8825",
            platform = "s5e8825",
            chipname = "Exynos 1280"
        )
        assertEquals(ChipsetFamily.SAMSUNG_EXYNOS, exynos)
    }

    @Test
    fun `controller activates standard OS monitor for non-root APK`() {
        val snapshot = HardwareProbeSnapshot(
            manufacturer = "samsung",
            brand = "samsung",
            model = "SM-A035F",
            device = "a03",
            hardware = "ums9230",
            board = "ums9230_nico",
            bootloader = "A035FXXU2CVL1",
            androidVersion = "13",
            sdkInt = 33,
            isSamsung = true,
            chipsetFamily = ChipsetFamily.UNISOC,
            isSystemApp = false,
            isUpdatedSystemApp = false,
            sourceDir = "/data/app/com.aistudio.poweron.xvnkqr/base.apk",
            processUid = 10123,
            hasRebootPermission = false,
            hasDevicePowerPermission = false,
            bootloaderLockedState = "1",
            verifiedBootState = "green",
            bootModeProp = "normal",
            bootReasonProp = "userrequested",
            isPowerSaveMode = false,
            isInteractive = true,
            batteryLevel = 80,
            batteryVoltageMv = 4150,
            batteryTempC = 30.0f,
            batteryCurrentMa = 450,
            chargerType = "USB",
            isCharging = true,
            rawProps = emptyMap()
        )
        val controller = AutoPowerController()

        val enableResult = controller.setAutoPowerOn(
            enable = true,
            snapshot = snapshot
        )
        assertTrue(enableResult.desiredEnabled)
        assertEquals(AutoPowerOnStatus.ACTIVE_OS_MONITOR, enableResult.newStatus)

        val disableResult = controller.setAutoPowerOn(
            enable = false,
            snapshot = snapshot
        )
        assertFalse(disableResult.desiredEnabled)
        assertEquals(AutoPowerOnStatus.DISABLED, disableResult.newStatus)
    }
}
