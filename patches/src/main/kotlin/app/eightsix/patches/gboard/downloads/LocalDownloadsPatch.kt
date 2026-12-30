package app.eightsix.patches.gboard.downloads

import app.eightsix.patches.gboard.privacy.removeNetworkAccessPatch
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.eightsix.patches.shared.addInternetPermission
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/downloads/LocalDownloads;"

/** Gboard asks for a file on the phone as for any download, then checks and installs it by itself. */
internal val localDownloadsPatch = patch {
    // Gboard would download the files by itself.
    dependsOn(extensionPatch, removeNetworkAccessPatch)

    execute {
        OpenDownloadConnectionFingerprint.let { fingerprint ->
            fingerprint.method.apply {
                val open = fingerprint.instructionMatches[2].index
                val url = getInstruction<FiveRegisterInstruction>(open).registerD
                replaceInstruction(
                    open,
                    "invoke-static { v$url }, $EXTENSION_CLASS->open(Ljava/lang/String;)Ljava/net/HttpURLConnection;",
                )

                val check = fingerprint.instructionMatches[1].index
                val context = getInstruction<FiveRegisterInstruction>(check).registerC
                replaceInstruction(
                    check,
                    "invoke-static { v$context, v$url }, " +
                        "$EXTENSION_CLASS->checkPermission(Landroid/content/Context;Ljava/lang/String;)I",
                )
            }
        }
    }

    // The patch "Remove network access" removes the permission before, and blocks all the other connections of Gboard.
    finalize { addInternetPermission() }
}
