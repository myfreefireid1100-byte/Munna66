package com.example

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.service.ServiceController
import com.example.util.OemBatteryHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OemWatchdogTest {

    @Test
    fun `xiaomi redmi poco devices are detected accurately`() {
        assertTrue(OemBatteryHelper.isXiaomiDevice(manufacturer = "Xiaomi", brand = "Redmi"))
        assertTrue(OemBatteryHelper.isXiaomiDevice(manufacturer = "Xiaomi", brand = "xiaomi"))
        assertTrue(OemBatteryHelper.isXiaomiDevice(manufacturer = "Xiaomi", brand = "POCO"))
        assertTrue(OemBatteryHelper.isXiaomiDevice(manufacturer = "Redmi", brand = "Redmi Note 13"))
        assertFalse(OemBatteryHelper.isXiaomiDevice(manufacturer = "Google", brand = "Pixel"))
        assertFalse(OemBatteryHelper.isXiaomiDevice(manufacturer = "samsung", brand = "samsung"))
    }

    @Test
    fun `device display name formats redmi xiaomi poco cleanly`() {
        assertEquals("Redmi (MIUI/HyperOS)", OemBatteryHelper.getDeviceDisplayName("Xiaomi", "Redmi"))
        assertEquals("POCO (MIUI/HyperOS)", OemBatteryHelper.getDeviceDisplayName("Xiaomi", "POCO"))
        assertEquals("Xiaomi (MIUI/HyperOS)", OemBatteryHelper.getDeviceDisplayName("Xiaomi", "Xiaomi"))
        assertEquals("Samsung", OemBatteryHelper.getDeviceDisplayName("samsung", "samsung"))
    }

    @Test
    fun `watchdog alarm schedules and cancels cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)

        ServiceController.scheduleWatchdog(context, delayMillis = 60_000L)
        assertTrue(shadowAlarmManager.scheduledAlarms.isNotEmpty())

        ServiceController.cancelWatchdog(context)
        assertTrue(shadowAlarmManager.scheduledAlarms.isEmpty())
    }

    @Test
    fun `stop sets intentional stop flag and start clears it`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ServiceController.start(context)
        assertFalse(ServiceController.isIntentionalStop)

        ServiceController.stop(context)
        assertTrue(ServiceController.isIntentionalStop)
    }
}
