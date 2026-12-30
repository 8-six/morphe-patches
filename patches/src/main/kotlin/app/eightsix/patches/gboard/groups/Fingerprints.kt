package app.eightsix.patches.gboard.groups

import app.morphe.patcher.Fingerprint

internal object ShowKeyboardWindowFingerprint : Fingerprint(
    name = "onWindowShown",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == "Landroid/inputmethodservice/InputMethodService;" },
)
