package app.eightsix.patches.gboard.dictionaries

import app.eightsix.patches.gboard.privacy.removeNetworkAccessPatch
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.HasDictionariesFingerprint
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.eightsix.patches.shared.addInternetPermission
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val DOWNLOADS_CLASS = "$EXTENSION_PACKAGE/dictionaries/ImportedDownloads;"
private const val PAGE_CLASS = "$EXTENSION_PACKAGE/dictionaries/DictionariesPage;"

/** The path in the APK, which the extension reads. */
private const val CATALOG_ASSET = "assets/eightsix/dictionaries.json"

@Suppress("unused") // Morphe finds patches by reflection.
val downloadDictionariesPatch = patch(
    name = "Download dictionaries",
    description = "Lists the dictionaries of Google on the page \"Patch settings\". Gboard downloads only the one that " +
        "you select. Google gets the IP address and the language.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    // Gboard would download the dictionaries by itself.
    dependsOn(settingsPagePatch, removeNetworkAccessPatch)

    execute {
        // Gboard asks for a file on the phone as for any download, then checks and installs it by itself.
        OpenDownloadConnectionFingerprint.let { fingerprint ->
            fingerprint.method.apply {
                val open = fingerprint.instructionMatches[2].index
                val url = getInstruction<FiveRegisterInstruction>(open).registerD
                replaceInstruction(
                    open,
                    "invoke-static { v$url }, $DOWNLOADS_CLASS->open(Ljava/lang/String;)Ljava/net/HttpURLConnection;",
                )

                val check = fingerprint.instructionMatches[1].index
                val context = getInstruction<FiveRegisterInstruction>(check).registerC
                replaceInstruction(
                    check,
                    "invoke-static { v$context, v$url }, " +
                        "$DOWNLOADS_CLASS->checkPermission(Landroid/content/Context;Ljava/lang/String;)I",
                )
            }
        }

        addPage(PAGE_CLASS)
        HasDictionariesFingerprint.method.returnEarly(true)

        val catalog = object {}.javaClass.getResourceAsStream("/gboard/dictionaries.json")
            ?: throw PatchException("The patch bundle has no gboard/dictionaries.json")
        catalog.use { input ->
            resourceFile(CATALOG_ASSET).apply { parentFile.mkdirs() }.outputStream().use(input::copyTo)
        }
    }

    // The patch "Remove network access" removes the permission before, and blocks all the other connections of Gboard.
    finalize { addInternetPermission() }
}
