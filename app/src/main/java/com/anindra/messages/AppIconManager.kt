package com.anindra.messages

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.anindra.messages.data.AppIconStyle

/**
 * Switches the active launcher icon via <activity-alias> components while keeping
 * MainActivity itself enabled for RoleManager, share sheets, and bubbles.
 */
object AppIconManager {
    fun apply(context: Context, style: AppIconStyle) {
        val pm = context.packageManager
        val pkg = context.packageName
        AppIconStyle.entries.forEach { candidate ->
            val component = ComponentName(pkg, candidate.aliasClass)
            val desired = if (candidate == style) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            val current = runCatching { pm.getComponentEnabledSetting(component) }.getOrNull()
            if (current != desired) {
                runCatching {
                    pm.setComponentEnabledSetting(
                        component,
                        desired,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
        }
    }
}
