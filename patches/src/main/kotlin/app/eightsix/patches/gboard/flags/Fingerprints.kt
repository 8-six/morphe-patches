package app.eightsix.patches.gboard.flags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

private object FlagManagerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("com/google/android/libraries/inputmethod/flag/FlagManager")),
)

/** The parameters are the type, the name, the default value and whether a server may change it. */
internal object CreateFlagFingerprint : Fingerprint(
    classFingerprint = FlagManagerFingerprint,
    parameters = listOf("Ljava/lang/Class;", "Ljava/lang/String;", "Ljava/lang/Object;", "Z"),
)

/** Creates a flag whose default value is in a resource. */
internal object CreateResourceFlagFingerprint : Fingerprint(
    classFingerprint = FlagManagerFingerprint,
    parameters = listOf("Ljava/lang/String;", "Z"),
)

internal object GetFlagFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(string("Invalid flag: ")),
)
