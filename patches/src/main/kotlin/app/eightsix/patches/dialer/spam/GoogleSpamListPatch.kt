package app.eightsix.patches.dialer.spam

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.eightsix.patches.shared.addInternetPermission
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused") // Morphe finds patches by reflection.
val googleSpamListPatch = patch(
    name = "Google spam list",
    description = "Adds a setting that downloads the list of spam numbers of Google, and searches it on the phone. " +
        "Google gets the country and the IP address, but not who calls. The setting is off at first.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(spamProtectionPatch)

    execute {
        val key = DownloadSpamListFingerprint.instructionMatches[1].index
        val keyReference = DownloadSpamListFingerprint.method.getInstruction(key).getReference<StringReference>()!!

        IsSpamListAvailableFingerprint.method.returnEarly(true)
        GetApiKeyFingerprint.method.returnEarly(keyReference.string)

        OnStartSpamJobFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_PACKAGE/spam/SpamList;->startJob(Landroid/app/job/JobService;Landroid/app/job/JobParameters;)Z
                move-result v0
                if-eqz v0, :original
                return v0
                :original
                nop
            """,
        )
    }

    // The patch "Remove network access" removes the permission before, and blocks all the other connections of Phone.
    finalize { addInternetPermission() }
}
