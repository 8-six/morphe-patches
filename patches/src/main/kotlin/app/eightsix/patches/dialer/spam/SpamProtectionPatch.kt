package app.eightsix.patches.dialer.spam

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.eightsix.patches.dialer.shared.extensionPatch
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PAGE_CLASS = "$EXTENSION_PACKAGE/spam/SpamPage;"
private const val PREFERENCE = "Landroidx/preference/Preference;"

@Suppress("unused") // Morphe finds patches by reflection.
val spamProtectionPatch = patch(
    name = "Spam protection",
    description = "Stops spam calls with rules that you select on a page in the settings of Phone. The phone does not " +
        "ring, and shows a silent notification. The rules do not use the network.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(extensionPatch)

    execute {
        OnScreenCallFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_PACKAGE/spam/CallScreener;->screen(Landroid/telecom/CallScreeningService;Landroid/telecom/Call${'$'}Details;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """,
        )

        addPage(PAGE_CLASS)
        addSettingsEntry()
    }
}

/** The app builds its settings in code, so there is no resource to change. */
private fun addSettingsEntry() {
    val (_, notifyCall, _, addCall) = ShowSettingsFingerprint.instructionMatches.map { it.index }
    val fields = classDefBy(PREFERENCE).fields.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) }
    val context = fields.single { it.type == "Landroid/content/Context;" }
    val title = fields.single { it.type == "Ljava/lang/CharSequence;" }
    val intent = fields.single { it.type == "Landroid/content/Intent;" }

    ShowSettingsFingerprint.method.apply {
        val screen = getInstruction<FiveRegisterInstruction>(notifyCall).registerC
        val addPreference = getInstruction(addCall).getReference<MethodReference>()

        addInstructions(
            notifyCall + 1,
            """
                iget-object t0, v$screen, $context
                new-instance t1, $PREFERENCE
                invoke-direct { t1, t0 }, $PREFERENCE-><init>(Landroid/content/Context;)V
                invoke-static { t0 }, $PAGE_CLASS->intent(Landroid/content/Context;)Landroid/content/Intent;
                move-result-object t0
                iput-object t0, t1, $intent
                const-string t0, "Spam protection"
                iput-object t0, t1, $title
                invoke-virtual { v$screen, t1 }, $addPreference
            """,
        )
    }
}
