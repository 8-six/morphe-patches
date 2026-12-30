package app.eightsix.patches.office.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val DOCS_PACKAGE_NAME = "com.google.android.apps.docs.editors.docs"
internal const val SHEETS_PACKAGE_NAME = "com.google.android.apps.docs.editors.sheets"

internal val COMPATIBILITY_DOCS = Compatibility(
    name = "Google Docs",
    packageName = DOCS_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(
        // Experimental, because the tests use one phone only.
        AppTarget(version = "1.26.511.00.90", isExperimental = true, minSdk = 29),
    ),
)

internal val COMPATIBILITY_SHEETS = Compatibility(
    name = "Google Sheets",
    packageName = SHEETS_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    appIconColor = 0x34A853,
    targets = listOf(
        // Experimental, because the tests use one phone only.
        AppTarget(version = "1.26.511.00.90", isExperimental = true, minSdk = 29),
    ),
)
