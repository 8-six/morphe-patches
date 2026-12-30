package app.eightsix.patches.gboard.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction

internal const val INPUT_METHOD_SERVICE = "Landroid/inputmethodservice/InputMethodService;"

internal object ShowKeyboardWindowFingerprint : Fingerprint(
    name = "onWindowShown",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == INPUT_METHOD_SERVICE },
)

internal object UpdateSelectionFingerprint : Fingerprint(
    name = "onUpdateSelection",
    returnType = "V",
    parameters = listOf("I", "I", "I", "I", "I", "I"),
    custom = { _, classDef -> classDef.superclass == INPUT_METHOD_SERVICE },
)

internal object StartInputViewFingerprint : Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
    custom = { _, classDef -> classDef.superclass == INPUT_METHOD_SERVICE },
)

internal object FinishInputViewFingerprint : Fingerprint(
    name = "onFinishInputView",
    returnType = "V",
    parameters = listOf("Z"),
    custom = { _, classDef -> classDef.superclass == INPUT_METHOD_SERVICE },
)

/** Calls a static method of the extension first, with the service and the parameters of the method. */
internal fun Fingerprint.callFirst(extensionClass: String, extensionMethod: String) {
    val parameters = method.parameterTypes.joinToString("")
    // All of the parameters have one register.
    method.addInstruction(
        0,
        "invoke-static/range { p0 .. p${method.parameterTypes.size} }, " +
            "$EXTENSION_PACKAGE/$extensionClass;->$extensionMethod($INPUT_METHOD_SERVICE$parameters)V",
    )
}
