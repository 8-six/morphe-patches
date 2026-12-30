package app.eightsix.patches.dialer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val DIALER_PACKAGE_NAME = "com.google.android.dialer"

internal val COMPATIBILITY_DIALER = Compatibility(
    name = "Phone by Google",
    packageName = DIALER_PACKAGE_NAME,
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x1A73E8,
    signatures = setOf(
        "e2d049f3a01192f620b1240615fa8c13badc553c22bc6fddfca45c84d8fc545d",
    ),
    targets = listOf(
        // Experimental, because the tests use one phone only.
        // Without a version code, because the download page of the manager then becomes a web search.
        AppTarget(version = "250.0.1037633866-downloadable", isExperimental = true, minSdk = 30),
    ),
)
