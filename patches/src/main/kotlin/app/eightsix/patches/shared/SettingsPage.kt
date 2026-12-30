package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

// An activity of the original manifest, because a mounted app cannot add one. Only Play services open it.
internal const val PAGE_ACTIVITY = "com.google.android.gms.common.api.GoogleApiActivity"

private const val SETTINGS_PAGE = "Lapp/eightsix/extension/shared/SettingsPage;"

private object PageActivityOnCreateFingerprint : Fingerprint(
    definingClass = "L${PAGE_ACTIVITY.replace('.', '/')};",
    name = "onCreate",
    filters = listOf(methodCall(definingClass = "Landroid/app/Activity;", name = "onCreate")),
)

/**
 * Lets the page of [extensionClass] open in [PAGE_ACTIVITY]. Its method `show` takes the activity, and returns false if
 * the intent is not for the page.
 */
internal fun addPage(extensionClass: String) {
    PageActivityOnCreateFingerprint.method.run {
        val onCreate = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        addInstructions(
            onCreate + 1,
            """
                invoke-static { p0 }, $extensionClass->show(Landroid/app/Activity;)Z
                move-result t0
                if-eqz t0, :original
                return-void
                :original
                nop
            """,
        )
        // After a rotation, onCreate makes the page again. The first page adds the call for all pages.
        if (onCreate == 0) addInstruction(0, "invoke-static { p0 }, $SETTINGS_PAGE->setTheme(Landroid/app/Activity;)V")
    }
}
