package app.eightsix.patches.gboard.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"

internal const val EXTENSION_PACKAGE = "Lapp/eightsix/extension/gboard"

internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A73E8,
    targets = listOf(
        // Experimental until the patched app has run on a phone.
        AppTarget(version = "18.8.4.1022711984-release-arm64-v8a", isExperimental = true, minSdk = 28),
    ),
)
