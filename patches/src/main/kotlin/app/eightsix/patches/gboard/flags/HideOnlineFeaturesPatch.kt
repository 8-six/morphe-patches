package app.eightsix.patches.gboard.flags

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/flags/OnlineFeatures;"
private const val FILTER_METHOD = "filter(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;"

@Suppress("unused") // Morphe finds patches by reflection.
val hideOnlineFeaturesPatch = patch(
    name = "Hide online features",
    description = "Hides features that need the servers of Google: GIFs, stickers, translation and Emoji Kitchen.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        GetFlagFingerprint.classDef.let { flag ->
            val name = flag.fields.single { it.type == "Ljava/lang/String;" }

            GetFlagFingerprint.method.apply {
                val returnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
                val value = getInstruction<OneRegisterInstruction>(returnIndex).registerA
                val flagName = findFreeRegister(returnIndex - 1, value)

                // The value takes the register of the flag, so the name is read before the value.
                addInstructions(
                    returnIndex - 1,
                    "iget-object v$flagName, p0, ${flag.type}->${name.name}:Ljava/lang/String;",
                )
                addInstructions(
                    returnIndex + 1,
                    """
                        invoke-static { v$flagName, v$value }, $EXTENSION_CLASS->$FILTER_METHOD
                        move-result-object v$value
                    """,
                )
            }
        }

        ShouldShowEmojiKitchenFingerprint.method.returnEarly(false)
        disableGifsAndStickers()
    }
}

/** Emojis need the same flag as GIFs and stickers, so only the modules of these two get a flag that is always off. */
private fun disableGifsAndStickers() {
    val (expressionFlag, emojiKitchenFlag) = ExpressionFlagsFingerprint.let { fingerprint ->
        fingerprint.instructionMatches
            .filter { it.instruction.opcode == Opcode.SPUT_OBJECT }
            .map { fingerprint.method.getInstruction<ReferenceInstruction>(it.index).reference as FieldReference }
    }

    GetExpressionModuleFingerprint.method.apply {
        fun indicesOf(opcode: Opcode, reference: Any? = null) = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == opcode &&
                (reference == null || (instruction as ReferenceInstruction).reference.toString() == "$reference")
        }.map { it.index }

        val flagIndices = indicesOf(Opcode.SGET_OBJECT, expressionFlag)

        for (extension in listOf(GIF_EXTENSION, STICKER_EXTENSION)) {
            val extensionFlagIndex = flagIndices.last { it < indicesOf(Opcode.CONST_CLASS, extension).first() }
            // The extension needs the module of its button in the toolbar, which has a definition of its own.
            val buttonIndex = indicesOf(Opcode.CONST_CLASS).last { it < extensionFlagIndex }
            val button = getInstruction<ReferenceInstruction>(buttonIndex).reference
            val buttonDefinitionIndex = indicesOf(Opcode.CONST_CLASS, button).single { it != buttonIndex }
            val buttonFlagIndex = flagIndices.last { it < buttonDefinitionIndex }

            for (index in listOf(extensionFlagIndex, buttonFlagIndex)) {
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "sget-object v$register, $emojiKitchenFlag")
            }
        }
    }
}
