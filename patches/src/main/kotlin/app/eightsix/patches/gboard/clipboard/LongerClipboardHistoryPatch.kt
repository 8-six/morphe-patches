package app.eightsix.patches.gboard.clipboard

import app.eightsix.patches.gboard.flags.forceFlags
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CLIPBOARD_SETTINGS = "res/xml/setting_clipboard.xml"

/** Three days, one week and thirty days. */
private val ADDITIONAL_HOURS = listOf(72, 168, 720)

@Suppress("unused") // Morphe finds patches by reflection.
val longerClipboardHistoryPatch = patch(
    name = "Longer clipboard history",
    description = "Shows up to $ALL_ITEMS items in the clipboard, and adds a setting that keeps them for up to 30 days.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        forceFlags("enable_extended_clipboard_history" to true)

        val hoursArray = resourceXml(CLIPBOARD_SETTINGS).use { settings ->
            settings.elements("com.google.android.libraries.inputmethod.preferencewidgets.LabelSummarySliderPreference")
                .single()
                .attribute("android:entryValues")!!
                .removePrefix("@array/")
        }

        resourceXml("res/values/strings.xml").use { strings ->
            for (hours in ADDITIONAL_HOURS) {
                strings.root.appendChild("string") {
                    setAttribute("name", "eightsix_hours_$hours")
                    text = "$hours"
                }
            }
        }
        resourceXml("res/values/arrays.xml").use { arrays ->
            val array = arrays.elementByAttribute("name", hoursArray)
            // A number would become an integer, but Gboard reads text.
            for (hours in ADDITIONAL_HOURS) array.appendChild("item") { text = "@string/eightsix_hours_$hours" }
        }

        LoadItemsFingerprint.let { fingerprint ->
            val limit = fingerprint.instructionMatches.first().index
            val register = fingerprint.method.getInstruction<OneRegisterInstruction>(limit).registerA

            fingerprint.method.addInstruction(limit + 2, "const/16 v$register, $ALL_ITEMS")
        }
        for (fingerprint in listOf(ReloadItemsFingerprint, TrimItemsFingerprint)) {
            val limit = fingerprint.instructionMatches.last().index
            val register = fingerprint.method.getInstruction<OneRegisterInstruction>(limit).registerA

            fingerprint.method.replaceInstruction(limit, "const/16 v$register, $ALL_ITEMS")
        }
    }
}
