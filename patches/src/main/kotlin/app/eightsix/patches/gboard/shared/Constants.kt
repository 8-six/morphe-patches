package app.eightsix.patches.gboard.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"

internal const val EXTENSION_PACKAGE = "Lapp/eightsix/extension/gboard"

internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE_NAME,
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x1A73E8,
    signatures = setOf(
        // Android 13 and later
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
        // Before Android 13
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
    ),
    targets = listOf(
        // Experimental, because the tests use one phone only.
        AppTarget(
            version = "18.8.4.1022711984-release-arm64-v8a",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 176125094),
            isExperimental = true,
            minSdk = 28,
        ),
    ),
)
