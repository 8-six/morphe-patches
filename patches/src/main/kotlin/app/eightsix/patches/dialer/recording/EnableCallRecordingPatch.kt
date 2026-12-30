package app.eightsix.patches.dialer.recording

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused") // Morphe finds patches by reflection.
val enableCallRecordingPatch = patch(
    name = "Enable call recording",
    description = "Shows the button that records a call in every country and on every phone. The other person still " +
        "hears the message about the recording. Check the law where you live before you use it.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(extensionPatch)

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.ENABLED
            // Android lets only an app of the system hear a call.
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.UNAVAILABLE
        }
    }

    execute {
        CanRecordCallFingerprint.method.returnEarly(true)
        IsInCallRecordingAreaFingerprint.method.returnEarly(true)

        // In a country that is not in the list of Google, the voice would read the message in English.
        GetVoiceLocaleFingerprint.matchAllMethodIndicesForEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            removeInstruction(index)
            addInstructions(
                index,
                """
                    invoke-static { }, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
                    move-result-object v$register
                """,
            )
        }

        saveRecordings()
    }
}
