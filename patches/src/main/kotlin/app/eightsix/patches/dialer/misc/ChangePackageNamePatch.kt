package app.eightsix.patches.dialer.misc

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.DIALER_PACKAGE_NAME
import app.eightsix.patches.shared.isPackageName
import app.eightsix.patches.shared.renamePackage
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused") // Morphe finds patches by reflection.
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs the patched Phone app next to the original.",
) {
    compatibleWith(COMPATIBILITY_DIALER)

    availability { installer, _ ->
        when (installer) {
            // A mounted app has to keep the package it is mounted over.
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    val packageName by stringOption(
        key = "packageName",
        default = "app.eightsix.dialer",
        title = "Package name",
        description = "The package name of the patched Phone app.",
        required = true,
    ) { it != DIALER_PACKAGE_NAME && isPackageName(it) }

    val appName by stringOption(
        key = "appName",
        default = "Phone (patched)",
        title = "App name",
        description = "The name in the launcher and in the list of phone apps.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            for (provider in manifest.elements("provider")) {
                val authority = provider.attribute("android:authorities")!!
                // Android refuses two apps with the same authority. Some of them do not start with the package.
                val original = if (authority.startsWith(DIALER_PACKAGE_NAME)) authority else "$DIALER_PACKAGE_NAME.$authority"

                provider.setAttribute("android:authorities", original)
                renameAuthority(authority, original.replaceFirst(DIALER_PACKAGE_NAME, packageName!!))
            }
        }
    }

    // Other patches look for the original names in the manifest.
    finalize { renamePackage(DIALER_PACKAGE_NAME, packageName!!, appName!!) }
}

private fun renameAuthority(original: String, renamed: String) {
    for (prefix in listOf("", "content://")) {
        val fingerprint = Fingerprint(filters = listOf(string(prefix + original)))

        // The debug providers have no user in the code.
        fingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$prefix$renamed\"")
        }
    }
}
