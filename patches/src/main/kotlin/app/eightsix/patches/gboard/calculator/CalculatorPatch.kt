package app.eightsix.patches.gboard.calculator

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.FinishInputViewFingerprint
import app.eightsix.patches.gboard.shared.HasCalculatorFingerprint
import app.eightsix.patches.gboard.shared.ShowKeyboardWindowFingerprint
import app.eightsix.patches.gboard.shared.StartInputViewFingerprint
import app.eightsix.patches.gboard.shared.UpdateSelectionFingerprint
import app.eightsix.patches.gboard.shared.callFirst
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val CALCULATOR = "calculator/Calculator"

@Suppress("unused") // Morphe finds patches by reflection.
val calculatorPatch = patch(
    name = "Results of calculations",
    description = "Shows the result above the letters when you write a calculation, such as 12*8. Tap it to write it.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(settingsPagePatch)

    execute {
        ShowKeyboardWindowFingerprint.callFirst(CALCULATOR, "attach")
        StartInputViewFingerprint.callFirst(CALCULATOR, "onStartInputView")
        UpdateSelectionFingerprint.callFirst(CALCULATOR, "onUpdateSelection")
        FinishInputViewFingerprint.callFirst(CALCULATOR, "onFinishInputView")

        HasCalculatorFingerprint.method.returnEarly(true)
    }
}
