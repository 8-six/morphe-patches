package app.eightsix.patches.gboard.computerkeys

import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AddToolbarButtonFingerprint : Fingerprint(
    definingClass = "$EXTENSION_PACKAGE/computerkeys/ToolbarButton;",
    name = "add",
)

/** Makes the button that opens the settings. Its helper fills a builder with the identifier, the icon and the names. */
internal object SettingsButtonFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(smali = "Landroid/content/Context;->getString(I)Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
        string("not_close_more_access_points", MatchAfterWithin(2)),
        methodCall(returnType = "V", parameters = listOf("Ljava/lang/Runnable;")),
        opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
    ),
)

/** Tells the toolbar that there is a new button. */
internal object NotifyToolbarButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Z", "[I"),
    filters = listOf(string("AddAccessPointNotification.notifyInternal->NotificationCenter.notify")),
)
