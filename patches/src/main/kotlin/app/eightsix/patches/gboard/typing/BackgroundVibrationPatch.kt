package app.eightsix.patches.gboard.typing

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HAPTICS_CLASS = "$EXTENSION_PACKAGE/typing/Haptics;"
private const val VIBRATOR = "Landroid/os/Vibrator;"
private const val EFFECT = "Landroid/os/VibrationEffect;"
private const val ATTRIBUTES = "Landroid/os/VibrationAttributes;"

@Suppress("unused") // Morphe finds patches by reflection.
val backgroundVibrationPatch = patch(
    name = "Background vibration",
    description = "Vibrates in the background, so that a key does not wait until the vibration starts.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        var redirected = 0
        for (method in PressEffectPlayerFingerprint.classDef.methods) {
            method.instructionsOrNull?.withIndex()?.toList()?.forEach { (index, instruction) ->
                val call = instruction.getReference<MethodReference>() ?: return@forEach
                val replacement = when {
                    call.name == "performHapticFeedback" -> "performHapticFeedback(Landroid/view/View;I)Z"
                    // The app calls these methods through helpers, because older versions of Android do not have them.
                    call.parameterTypes.map { it.toString() } == listOf(VIBRATOR, EFFECT, ATTRIBUTES) ->
                        "vibrate($VIBRATOR$EFFECT$ATTRIBUTES)V"
                    call.parameterTypes.map { it.toString() } == listOf(VIBRATOR, EFFECT) -> "vibrate($VIBRATOR$EFFECT)V"
                    else -> return@forEach
                }
                val registers = (instruction as FiveRegisterInstruction)
                    .run { listOf(registerC, registerD, registerE).take(registerCount) }
                method.replaceInstruction(
                    index,
                    "invoke-static { ${registers.joinToString { "v$it" }} }, $HAPTICS_CLASS->$replacement",
                )
                redirected++
            }
        }
        if (redirected == 0) throw PatchException("No vibration of the keys")
    }
}
