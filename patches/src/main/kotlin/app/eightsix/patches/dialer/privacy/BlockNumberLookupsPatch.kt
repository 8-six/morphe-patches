package app.eightsix.patches.dialer.privacy

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val blockNumberLookupsPatch = patch(
    name = "Block number lookups",
    description = "Stops Phone from sending the number of each unknown caller to Google. The name of a business that " +
        "is not in the contacts no longer shows.",
) {
    compatibleWith(COMPATIBILITY_DIALER)

    execute {
        // The callers catch every exception of a request, and continue without an answer from Google.
        for (fingerprint in listOf(GetCallInfoFingerprint, GetSpamCallerInfoFingerprint)) {
            fingerprint.method.addInstructions(
                0,
                """
                    new-instance v0, Ljava/lang/IllegalStateException;
                    const-string v1, "Number lookups are blocked"
                    invoke-direct { v0, v1 }, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
                    throw v0
                """,
            )
        }
    }
}
