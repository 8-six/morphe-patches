package app.eightsix.patches.gboard.misc

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val bypassSignatureCheckPatch = patch(
    name = "Bypass signature check",
    description = "Lets Gboard start when it is not signed by Google.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    availability { installer, _ ->
        when (installer) {
            // Android still reports the signature of the app that is mounted over.
            InstallerType.MOUNT -> PatchAvailability.ENABLED
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    execute {
        // Gboard asks the same about other apps before it trusts them, so only its own package passes.
        IsSignedByGoogleFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
                move-result-object t0
                invoke-virtual { t0, p1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :other_package
                return t0
                :other_package
                nop
            """,
        )
    }
}
