package app.eightsix.patches.dialer.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val CONTEXT = "Landroid/content/Context;"

/** The categories in the settings, in the order of the app. */
internal enum class SettingsCategory { CALL_ASSIST, GENERAL }

/** Puts the entries into categories, and then adds the categories to the screen. */
private object ShowSettingsFingerprint : Fingerprint(
    filters = listOf(
        string("com/android/dialer/multibindingsettings/impl/DialerSettingsFragmentPeer\$1"),
        string("has banner data"),
        methodCall(name = "size", definingClass = "Ljava/util/List;"),
        opcode(Opcode.MOVE_OBJECT),
        fieldAccess(type = CONTEXT),
        methodCall(definingClass = PREFERENCE, parameters = listOf("Landroid/graphics/drawable/Drawable;")),
        methodCall(parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "V"),
        methodCall(name = "values", parameters = listOf()),
        opcode(Opcode.MOVE_RESULT_OBJECT),
    ),
)

/**
 * Adds an entry that opens the page of [pageClass], which has the static methods `intent` and `icon`. The app builds its
 * settings in code, so there is no resource to change.
 */
internal fun addSettingsEntry(pageClass: String, category: SettingsCategory, title: String) {
    val matches = ShowSettingsFingerprint.instructionMatches.drop(3).map { it.index }
    val (moveSettings, contextField, setIconCall, putCall, _) = matches
    val moveCategories = matches.last()
    val fields = classDefBy(PREFERENCE).fields.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) }
    val titleField = fields.single { it.type == "Ljava/lang/CharSequence;" }
    val intentField = fields.single { it.type == "Landroid/content/Intent;" }

    ShowSettingsFingerprint.method.apply {
        val settings = getInstruction<TwoRegisterInstruction>(moveSettings).registerB
        val context = getInstruction(contextField).getReference<FieldReference>()!!
        val setIcon = getInstruction(setIconCall).getReference<MethodReference>()
        val put = getInstruction(putCall).getReference<MethodReference>()
        val entries = getInstruction<FiveRegisterInstruction>(putCall).registerC
        val categories = getInstruction<OneRegisterInstruction>(moveCategories).registerA

        addInstructions(
            moveCategories + 1,
            """
                move-object t0, v$settings
                check-cast t0, ${context.definingClass}
                iget-object t0, t0, $context
                new-instance t1, $PREFERENCE
                invoke-direct { t1, t0 }, $PREFERENCE-><init>($CONTEXT)V
                invoke-static { t0 }, $pageClass->intent($CONTEXT)Landroid/content/Intent;
                move-result-object t2
                iput-object t2, t1, $intentField
                invoke-static { t0 }, $pageClass->icon($CONTEXT)Landroid/graphics/drawable/Drawable;
                move-result-object t2
                invoke-virtual { t1, t2 }, $setIcon
                const-string t2, "$title"
                iput-object t2, t1, $titleField
                const/4 t2, ${category.ordinal}
                aget-object t2, v$categories, t2
                invoke-interface { v$entries, t2, t1 }, $put
            """,
        )
    }
}
