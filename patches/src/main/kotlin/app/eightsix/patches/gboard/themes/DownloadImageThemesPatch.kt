package app.eightsix.patches.gboard.themes

import app.eightsix.patches.gboard.downloads.localDownloadsPatch
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.HasImageThemesFingerprint
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused") // Morphe finds patches by reflection.
val downloadImageThemesPatch = patch(
    name = "Download image themes",
    description = "Adds a button to the page \"Patch settings\" that downloads the landscapes and gradients of the " +
        "theme page one time. Google gets the IP address and the language.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(settingsPagePatch, localDownloadsPatch)

    execute {
        ShowThemeImageFingerprint.let { fingerprint ->
            fingerprint.method.apply {
                val index = fingerprint.instructionMatches[0].index
                val url = getInstruction<TwoRegisterInstruction>(index).registerA
                addInstructions(
                    index + 1,
                    """
                        invoke-static { p1, v$url }, $EXTENSION_PACKAGE/themes/ImageThemes;->image(Landroid/view/View;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$url
                    """,
                )
            }
        }

        HasImageThemesFingerprint.method.returnEarly(true)
    }
}
