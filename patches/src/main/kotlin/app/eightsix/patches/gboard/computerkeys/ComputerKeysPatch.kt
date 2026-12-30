package app.eightsix.patches.gboard.computerkeys

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.INPUT_METHOD_SERVICE
import app.eightsix.patches.gboard.shared.ShowKeyboardWindowFingerprint
import app.eightsix.patches.gboard.shared.StartInputViewFingerprint
import app.eightsix.patches.gboard.shared.UpdateSelectionFingerprint
import app.eightsix.patches.gboard.shared.callFirst
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val COMPUTER_KEYS = "computerkeys/ComputerKeys"
private const val INPUT_CONNECTION = "Landroid/view/inputmethod/InputConnection;"

/** The extension uses the same name. */
private const val TOOLBAR_BUTTON = "eightsix_computer_keys"

/** A command line, from Material Symbols. */
private const val ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#ff000000"
        android:pathData="M20,4H4C2.89,4 2,4.9 2,6v12c0,1.1 0.89,2 2,2h16c1.1,0 2,-0.9 2,-2V6C22,4.9 21.11,4 20,4zM20,18H4V8h16V18zM18,17h-6v-2h6V17zM7.5,17l-1.41,-1.41L8.67,13l-2.59,-2.59L7.5,9l4,4L7.5,17z" />
</vector>
"""

@Suppress("unused") // Morphe finds patches by reflection.
val computerKeysPatch = patch(
    name = "Computer keys",
    description = "Adds a button to the menu of the keyboard that shows Esc, Tab, Ctrl, Alt, the arrows, F1 to F12 " +
        "and other keys. Ctrl and Alt also apply to the letters.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        resourceFile("res/drawable/eightsix_computer_keys.xml").writeText(ICON)
        val themeButton = resourceXml("res/values/strings.xml").use { strings ->
            strings.root.appendChild("string") {
                setAttribute("name", "eightsix_computer_keys")
                text = "Computer keys"
            }
            strings.root.appendChild("string") {
                setAttribute("name", "eightsix_computer_keys_id")
                text = TOOLBAR_BUTTON
            }
            strings.elements("string").single { it.text == "theme_setting" }.attribute("name")!!
        }
        // Gboard ignores a button that is not in the list of all buttons.
        resourceXml("res/values/arrays.xml").use { arrays ->
            val item = arrays.elements("item").single { it.text == "@string/$themeButton" }
            item.parent!!.appendChild("item") { text = "@string/eightsix_computer_keys_id" }
        }

        val settingsButton = SettingsButtonFingerprint.method
        fun methodAt(match: Int) =
            settingsButton.getInstruction<ReferenceInstruction>(
                SettingsButtonFingerprint.instructionMatches[match].index,
            ).reference as MethodReference
        val helper = methodAt(2)
        // The builder gets the identifier, the icon, the label and the description.
        val (new, setId, setIcon, setLabel, setDescription) = SettingsButtonFingerprint.classDef.methods
            .single { it.name == helper.name && it.parameterTypes == helper.parameterTypes }
            .instructions
            .filterIsInstance<ReferenceInstruction>()
            .map { it.reference }
        val setAction = methodAt(4)
        val build = methodAt(5)
        AddToolbarButtonFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $new
                move-result-object v0
                invoke-virtual { v0, p1 }, $setId
                invoke-virtual { v0, p2 }, $setIcon
                invoke-virtual { v0, p3 }, $setLabel
                invoke-virtual { v0, p3 }, $setDescription
                invoke-virtual { v0, p4 }, $setAction
                invoke-virtual { v0 }, $build
                move-result-object v0
                const/4 p1, 0x0
                filled-new-array { p1 }, [I
                move-result-object p2
                invoke-static { v0, p1, p2 }, ${NotifyToolbarButtonFingerprint.method}
                return-void
            """,
        )

        ShowKeyboardWindowFingerprint.callFirst(COMPUTER_KEYS, "attach")
        StartInputViewFingerprint.callFirst(COMPUTER_KEYS, "onStartInputView")
        UpdateSelectionFingerprint.callFirst(COMPUTER_KEYS, "onUpdateSelection")

        val service = ShowKeyboardWindowFingerprint.classDef
        val getConnection = ImmutableMethod(
            service.type,
            "getCurrentInputConnection",
            listOf(),
            INPUT_CONNECTION,
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        getConnection.addInstructions(
            0,
            """
                invoke-super { p0 }, $INPUT_METHOD_SERVICE->getCurrentInputConnection()$INPUT_CONNECTION
                move-result-object v0
                invoke-static { v0 }, $EXTENSION_PACKAGE/$COMPUTER_KEYS;->wrap($INPUT_CONNECTION)$INPUT_CONNECTION
                move-result-object v0
                return-object v0
            """,
        )
        service.methods.add(getConnection)
    }
}
