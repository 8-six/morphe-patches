package app.eightsix.patches.office.home

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SHEETS_ACTIVITY = "Lcom/google/android/apps/docs/editors/ritz/RitzActivity;"

@Suppress("unused") // Morphe finds patches by reflection.
val hideOnlineFeaturesPatch = patch(
    name = "Hide online features",
    description = "Hides the functions that need a Google account, and the help. The app saves and copies files only " +
        "to the phone.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)

    execute {
        val isAccountForbidden = IsAccountForbiddenFingerprint.method
        isAccountForbidden.returnEarly(true)

        // Google removes "Save as" in this mode. In Sheets, it can also save a PDF or a CSV file on the phone.
        if (classDefByOrNull(SHEETS_ACTIVITY) != null) {
            addSaveAsFingerprint(isAccountForbidden).run {
                method.replaceInstruction(instructionMatches[1].index, "nop")
            }
            hideConversion()
        }

        hideHelp()
    }
}

private fun hideConversion() {
    ShowCsvWarningFingerprint.run {
        val isOnline = instructionMatches[1]
        val register = isOnline.getInstruction<OneRegisterInstruction>().registerA
        method.replaceInstruction(isOnline.index, "const/4 v$register, 0x0")
    }
}

/** Sets the two values of the menu entry that tell if the entry is enabled and visible. */
private fun hideHelp() {
    val entry = OpenHelpFingerprint.classDef
    val states = generateSequence<ClassDef>(entry) { classDefByOrNull(it.superclass!!) }
        .last { it.superclass == "Ljava/lang/Object;" }
        .fields
        .filter { it.type == "Z" }
    val constructor = entry.methods.single { it.name == "<init>" }

    constructor.addInstructions(
        constructor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
        "const/4 v0, 0x0\n" + states.joinToString("\n") { "iput-boolean v0, p0, $it" },
    )
}
