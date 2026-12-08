package dev.whitehornet.autoskip.feature.detection

import dev.whitehornet.autoskip.core.common.AppConfig

/** Filtro de aplicación: solo la app oficial de YouTube es válida. */
object YouTubePackageFilter {
    fun isYouTube(packageName: CharSequence?): Boolean =
        packageName != null && packageName.toString() == AppConfig.YOUTUBE_PACKAGE
}
