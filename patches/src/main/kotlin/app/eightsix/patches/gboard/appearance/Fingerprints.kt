package app.eightsix.patches.gboard.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private object LastButtonControllerFingerprint : Fingerprint(
    filters = listOf(
        string("com/google/android/libraries/inputmethod/accesspoint/impl/PowerKeyAccessPointHolderController"),
    ),
)

/** The parameter is the button. The field tells if the user moves the buttons. */
internal object UpdateLastButtonFingerprint : Fingerprint(
    classFingerprint = LastButtonControllerFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        methodCall(name = "findViewById"),
        fieldAccess(type = "Z"),
        methodCall(name = "setVisibility"),
    ),
)
