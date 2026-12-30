package app.eightsix.patches.gboard.dictionaries

import app.eightsix.patches.gboard.downloads.localDownloadsPatch
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.HasDictionariesFingerprint
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly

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
    dependsOn(settingsPagePatch, localDownloadsPatch)

    execute {
        addPage(PAGE_CLASS)
        HasDictionariesFingerprint.method.returnEarly(true)

        val catalog = object {}.javaClass.getResourceAsStream("/gboard/dictionaries.json")
            ?: throw PatchException("The patch bundle has no gboard/dictionaries.json")
        catalog.use { input ->
            resourceFile(CATALOG_ASSET).apply { parentFile.mkdirs() }.outputStream().use(input::copyTo)
        }
    }
}
