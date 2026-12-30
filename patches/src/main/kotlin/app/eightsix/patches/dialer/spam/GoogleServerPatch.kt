package app.eightsix.patches.dialer.spam

import app.eightsix.patches.shared.addInternetPermission
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Lets the extension send requests to the spam server of Google. */
internal val googleServerPatch = patch {
    dependsOn(spamProtectionPatch)

    execute {
        val key = DownloadSpamListFingerprint.instructionMatches[1].index
        val keyReference = DownloadSpamListFingerprint.method.getInstruction(key).getReference<StringReference>()!!

        GetApiKeyFingerprint.method.returnEarly(keyReference.string)
    }

    // The patch "Remove network access" removes the permission before, and blocks all the other connections of Phone.
    finalize { addInternetPermission() }
}
