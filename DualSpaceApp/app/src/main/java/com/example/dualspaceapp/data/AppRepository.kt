package com.example.dualspaceapp.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Build
import android.content.Intent

/**
 * Represents one of the two "spaces" (profiles) in the app.
 */
data class Space(
    val id: Int,
    val name: String,
    val accentColorRes: Int
) {
    companion object {
        const val SPACE_MAIN = 0
        const val SPACE_SECONDARY = 1

        fun of(id: Int): Space = when (id) {
            SPACE_MAIN -> Space(
                id = SPACE_MAIN,
                name = "Main Space",
                accentColorRes = com.example.dualspaceapp.R.color.space_main
            )
            else -> Space(
                id = SPACE_SECONDARY,
                name = "Private Space",
                accentColorRes = com.example.dualspaceapp.R.color.space_secondary
            )
        }
    }
}

/**
 * An installed application as shown inside a space's launcher grid.
 */
data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val isSystem: Boolean
)

/**
 * Loads launchable applications using PackageManager.
 * On Android 15+ (API 35), Private Spaces are an OS feature; this helper
 * enumerates apps visible to the current profile/user context.
 */
object AppRepository {

    fun loadLaunchableApps(context: Context): List<AppItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolved: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        return resolved
            .mapNotNull { ri ->
                val activity = ri.activityInfo ?: return@mapNotNull null
                val pkg = activity.packageName ?: return@mapNotNull null
                val ai: ApplicationInfo = ri.applicationInfo ?: activity.applicationInfo
                    ?: return@mapNotNull null
                val label = ri.loadLabel(pm)?.toString() ?: pkg
                val icon = try { ri.loadIcon(pm) } catch (e: Exception) { null }
                AppItem(
                    label = label,
                    packageName = pkg,
                    icon = icon,
                    isSystem = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    /**
     * Returns true if the device/ROM supports Android's built-in Private Space
     * (Android 15+, API level 35).
     */
    fun supportsOsPrivateSpace(): Boolean = Build.VERSION.SDK_INT >= 35
}
