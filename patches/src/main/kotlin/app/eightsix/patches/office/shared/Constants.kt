package app.eightsix.patches.office.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val DOCS_PACKAGE_NAME = "com.google.android.apps.docs.editors.docs"
internal const val SHEETS_PACKAGE_NAME = "com.google.android.apps.docs.editors.sheets"

internal val COMPATIBILITY_DOCS = Compatibility(
    name = "Google Docs",
    packageName = DOCS_PACKAGE_NAME,
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x4285F4,
    signatures = setOf(
        // Android 13 and later
        "cf5d00f9795691e6df5706482ce0bba327f959183baf3e83edb8195067b71f68",
        // Before Android 13
        "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a",
    ),
    targets = listOf(
        // Experimental, because the tests use one phone only.
        AppTarget(version = "1.26.511.00.90", versionCode = 220720497, isExperimental = true, minSdk = 29),
    ),
)

internal val COMPATIBILITY_SHEETS = Compatibility(
    name = "Google Sheets",
    packageName = SHEETS_PACKAGE_NAME,
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x34A853,
    signatures = setOf(
        // Android 13 and later
        "3d3d818f1dc2fe3bc30778d1a3be8b1966f4d2b5a55f5b1770a051ce53c7e7f9",
        // Before Android 13
        "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a",
    ),
    targets = listOf(
        // Experimental, because the tests use one phone only.
        AppTarget(version = "1.26.511.00.90", versionCode = 220720924, isExperimental = true, minSdk = 29),
    ),
)
