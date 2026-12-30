package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** `ConnectionResult.SERVICE_MISSING` */
private const val SERVICE_MISSING = 1

@Suppress("unused") // Morphe finds patches by reflection.
val disablePlayServicesPatch = patch(
    name = "Disable Play services",
    description = "Makes Gboard behave as if Google Play services were not installed.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        GetPlayServicesStatusFingerprint.method.returnEarly(SERVICE_MISSING)
        CanUsePlayServicesFingerprint.method.returnEarly(false)
        // It asks to install Play services.
        ShowPlayServicesNotificationFingerprint.method.returnEarly()

        // A mounted Gboard finds the flags that a server sent to the original one, which nothing updates anymore.
        OpenStoredFlagsFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.first().index
            val register = fingerprint.method.getInstruction<OneRegisterInstruction>(index).registerA

            fingerprint.method.replaceInstruction(index, "const-string v$register, \"eightsix_flag_value\"")
        }

        // The icon of Gboard waits for a dynamic link from Play services before it opens anything.
        LauncherOnResumeFingerprint.let { fingerprint ->
            val open = LauncherContinueFingerprint.method

            fingerprint.method.addInstructions(
                fingerprint.instructionMatches.single().index + 1,
                """
                    const/4 t0, 0x0
                    invoke-virtual { p0, t0 }, ${open.definingClass}->${open.name}(Z)V
                    return-void
                """,
            )
        }
    }
}
