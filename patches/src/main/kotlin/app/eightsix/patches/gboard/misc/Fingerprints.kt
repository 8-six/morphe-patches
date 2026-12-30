package app.eightsix.patches.gboard.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private object SignatureUtilsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("com/google/android/libraries/inputmethod/utils/SignatureUtils")),
)

/** Whether a package is signed with one of the keys of Google. */
internal object IsSignedByGoogleFingerprint : Fingerprint(
    classFingerprint = SignatureUtilsFingerprint,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    filters = listOf(methodCall(definingClass = "Ljava/util/Arrays;", name = "equals")),
)
