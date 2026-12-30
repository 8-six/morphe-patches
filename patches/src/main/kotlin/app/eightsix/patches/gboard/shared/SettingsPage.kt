package app.eightsix.patches.gboard.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.resourceXml

private object GoogleApiActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/api/GoogleApiActivity;",
    name = "onCreate",
    filters = listOf(methodCall(definingClass = "Landroid/app/Activity;", name = "onCreate")),
)

/** Gboard picks one of the two by a flag. */
private val SETTINGS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

/**
 * Adds an entry to the settings that opens the page of [extensionClass]. Its method `show` takes the activity, and
 * returns false if the action of the intent is not [action].
 */
internal fun addSettingsPage(extensionClass: String, action: String, key: String, title: String) {
    // An activity of the original manifest, because a mounted app cannot add one. Only Play services open it.
    GoogleApiActivityOnCreateFingerprint.let { fingerprint ->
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

    for (path in SETTINGS) {
        resourceXml(path).use { settings ->
            val personalDictionary = settings.elementByAttribute(
                "android:fragment",
                "com.google.android.apps.inputmethod.latin.preference.dictionary.LatinDictionarySettingsFragment",
            )

            personalDictionary.parent!!.insertChild(personalDictionary.index + 1, personalDictionary.tag) {
                setAttribute("android:icon", personalDictionary.attribute("android:icon")!!)
                setAttribute("android:key", key)
                setAttribute("android:title", title)
                setAttribute("android:persistent", "false")
                appendChild("intent") {
                    setAttribute("android:action", action)
                    setAttribute("android:targetPackage", GBOARD_PACKAGE_NAME)
                    setAttribute("android:targetClass", "com.google.android.gms.common.api.GoogleApiActivity")
                }
            }
        }
    }
}
