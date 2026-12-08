package dev.whitehornet.autoskip.feature.service

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityManager
import dev.whitehornet.autoskip.core.common.AppConfig
import dev.whitehornet.autoskip.core.data.SystemStatusProvider

/** Lee del sistema el estado REAL del servicio de accesibilidad y de YouTube. */
class AndroidSystemStatusProvider(context: Context) : SystemStatusProvider {

    private val appContext = context.applicationContext

    override fun isServiceEnabled(): Boolean {
        val manager = appContext.getSystemService(AccessibilityManager::class.java) ?: return false
        val serviceName = AutoSkipAccessibilityService::class.java.name
        return manager
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { info ->
                val service = info.resolveInfo.serviceInfo
                service.packageName == appContext.packageName && service.name == serviceName
            }
    }

    override fun isYouTubeInstalled(): Boolean = try {
        @Suppress("DEPRECATION")
        appContext.packageManager.getPackageInfo(AppConfig.YOUTUBE_PACKAGE, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}
