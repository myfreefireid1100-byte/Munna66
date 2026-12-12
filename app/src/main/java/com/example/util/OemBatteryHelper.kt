package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log

/**
 * Helper for detecting aggressive OEM battery managers (especially Xiaomi / Redmi / POCO
 * running MIUI or HyperOS) and launching their Autostart / Battery Saver configuration screens.
 */
object OemBatteryHelper {

    private const val TAG = "OemBatteryHelper"

    private val XIAOMI_BRANDS = setOf("xiaomi", "redmi", "poco")

    fun isXiaomiDevice(
        manufacturer: String = Build.MANUFACTURER ?: "",
        brand: String = Build.BRAND ?: ""
    ): Boolean {
        val m = manufacturer.trim().lowercase()
        val b = brand.trim().lowercase()
        return XIAOMI_BRANDS.any { m.contains(it) || b.contains(it) }
    }

    fun getDeviceDisplayName(
        manufacturer: String = Build.MANUFACTURER ?: "",
        brand: String = Build.BRAND ?: ""
    ): String {
        val b = brand.trim().lowercase()
        val m = manufacturer.trim().lowercase()
        return when {
            b.contains("redmi") || m.contains("redmi") -> "Redmi (MIUI/HyperOS)"
            b.contains("poco") || m.contains("poco") -> "POCO (MIUI/HyperOS)"
            b.contains("xiaomi") || m.contains("xiaomi") -> "Xiaomi (MIUI/HyperOS)"
            manufacturer.isNotBlank() -> manufacturer.replaceFirstChar { it.uppercase() }
            else -> "Android Device"
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Opens MIUI/HyperOS Autostart manager on Xiaomi/Redmi/POCO devices, or common OEM
     * equivalent screens, falling back cleanly to App Info details.
     */
    fun openAutostartSettings(context: Context): Boolean {
        val candidates = listOf(
            // Xiaomi / Redmi / POCO (MIUI & HyperOS)
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT),
            // Realme / Oppo / ColorOS
            Intent().setComponent(
                ComponentName(
                    "com.coloros.safecenter",
                    "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                )
            ),
            Intent().setComponent(
                ComponentName(
                    "com.oplus.safecenter",
                    "com.oplus.safecenter.permission.startup.StartupAppListActivity"
                )
            ),
            // Vivo / iQOO
            Intent().setComponent(
                ComponentName(
                    "com.iqoo.secure",
                    "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"
                )
            )
        )

        for (intent in candidates) {
            if (tryStartActivity(context, intent)) {
                return true
            }
        }

        return openAppDetails(context)
    }

    /**
     * Opens MIUI/HyperOS per-app Battery Saver ("No restrictions") screen on Redmi/Xiaomi/POCO,
     * falling back to standard Android battery optimization exemption dialog/list and App Info.
     */
    fun openBatterySaverSettings(context: Context): Boolean {
        if (isXiaomiDevice()) {
            val appLabel = try {
                context.applicationInfo.loadLabel(context.packageManager).toString()
            } catch (_: Exception) {
                "SMS Receiver"
            }

            val miuiBatteryIntent = Intent().apply {
                component = ComponentName(
                    "com.miui.powerkeeper",
                    "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"
                )
                putExtra("package_name", context.packageName)
                putExtra("package_label", appLabel)
            }
            if (tryStartActivity(context, miuiBatteryIntent)) {
                return true
            }

            val miuiListIntent = Intent().apply {
                component = ComponentName(
                    "com.miui.powerkeeper",
                    "com.miui.powerkeeper.ui.HiddenAppsContainerManagementActivity"
                )
            }
            if (tryStartActivity(context, miuiListIntent)) {
                return true
            }
        }

        val requestIgnoreIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        if (tryStartActivity(context, requestIgnoreIntent)) {
            return true
        }

        if (tryStartActivity(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))) {
            return true
        }

        return openAppDetails(context)
    }

    /**
     * Opens standard Android App Info page where users can also configure Battery and Permissions.
     */
    fun openAppDetails(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        return tryStartActivity(context, intent)
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean {
        return try {
            val resolved = intent.resolveActivity(context.packageManager) != null
            if (!resolved) return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Unable to launch intent $intent: ${e.message}")
            false
        }
    }
}
