package app.eightsix.patches.dialer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val DIALER_PACKAGE_NAME = "com.google.android.dialer"

internal val COMPATIBILITY_DIALER = Compatibility(
    name = "Phone by Google",
    packageName = DIALER_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A73E8,
    targets = listOf(
        // Experimental, because the tests use one phone only.
        AppTarget(version = "250.0.1037633866-downloadable", isExperimental = true, minSdk = 30),
    ),
)
