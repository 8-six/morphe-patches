package app.eightsix.patches.gboard.dictionaries

import app.eightsix.patches.gboard.privacy.removeNetworkAccessPatch
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.addSettingsPage
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val DOWNLOADS_CLASS = "$EXTENSION_PACKAGE/dictionaries/ImportedDownloads;"
private const val PAGE_CLASS = "$EXTENSION_PACKAGE/dictionaries/DictionariesPage;"

/** The path in the APK, which the extension reads. */
private const val CATALOG_ASSET = "assets/eightsix/dictionaries.json"

@Suppress("unused") // Morphe finds patches by reflection.
val importDictionariesPatch = patch(
    name = "Import dictionaries",
    description = "Lists the dictionaries of Google in the settings of Gboard. The browser downloads them, and " +
        "Gboard imports the files.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    // Gboard would download the dictionaries by itself.
    dependsOn(extensionPatch, removeNetworkAccessPatch)

    execute {
        // Gboard asks for an imported file as for any download, then checks and installs it by itself.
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

        addSettingsPage(
            PAGE_CLASS,
            action = "app.eightsix.DICTIONARIES",
            key = "eightsix_dictionaries",
            title = "Dictionary downloads",
        )

        val catalog = object {}.javaClass.getResourceAsStream("/gboard/dictionaries.json")
            ?: throw PatchException("The patch bundle has no gboard/dictionaries.json")
        catalog.use { input ->
            resourceFile(CATALOG_ASSET).apply { parentFile.mkdirs() }.outputStream().use(input::copyTo)
        }
    }
}
