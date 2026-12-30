package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall

// An activity of the original manifest, because a mounted app cannot add one. Only Play services open it.
internal const val PAGE_ACTIVITY = "com.google.android.gms.common.api.GoogleApiActivity"

private object PageActivityOnCreateFingerprint : Fingerprint(
    definingClass = "L${PAGE_ACTIVITY.replace('.', '/')};",
    name = "onCreate",
    filters = listOf(methodCall(definingClass = "Landroid/app/Activity;", name = "onCreate")),
)

/**
 * Lets the page of [extensionClass] open in [PAGE_ACTIVITY]. Its method `show` takes the activity, and returns false if
 * the intent is not for the page.
 */
internal fun addPage(extensionClass: String) {
    PageActivityOnCreateFingerprint.let { fingerprint ->
        fingerprint.method.addInstructions(
            fingerprint.instructionMatches.single().index + 1,
            """
                invoke-static { p0 }, $extensionClass->show(Landroid/app/Activity;)Z
                move-result t0
                if-eqz t0, :original
                return-void
                :original
                nop
            """,
        )
    }
}
