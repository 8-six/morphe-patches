package app.eightsix.patches.gboard.flags

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/flags/OnlineFeatures;"
private const val FILTER_METHOD = "filter(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;"

@Suppress("unused") // Morphe finds patches by reflection.
val hideOnlineFeaturesPatch = patch(
    name = "Hide online features",
    description = "Hides suggestions and buttons that need the servers of Google, such as trending GIFs and Emoji " +
        "Kitchen.",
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
    }
}
