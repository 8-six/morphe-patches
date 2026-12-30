package app.eightsix.patches.office.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method

/** Tells if the administrator of the phone does not permit Google accounts. */
internal object IsAccountForbiddenFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("enableAccountLessMode")),
)

/** Adds "Save as" to the menu if accounts are permitted. The entry also gets this value, to hide the Google formats. */
internal fun addSaveAsFingerprint(isAccountForbidden: Method) = Fingerprint(
    filters = isAccountForbidden.let {
        listOf(
            methodCall(definingClass = it.definingClass, name = it.name),
            opcode(Opcode.IF_NEZ, location = MatchAfterWithin(1)),
            opcode(Opcode.NEW_INSTANCE, location = MatchAfterWithin(2)),
            methodCall(definingClass = it.definingClass, name = it.name, location = MatchAfterWithin(2)),
        )
    },
)

/** Opens "Help and feedback" from the menu. */
internal object OpenHelpFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(smali = "Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;"),
        methodCall(
            parameters = listOf(
                "Landroid/app/Activity;", "L", "Ljava/lang/String;", "Landroid/net/Uri;", "Ljava/util/Map;",
            ),
        ),
    ),
)

/** Tells that a CSV file does not keep the format. If the phone is online, it can convert the file to a Google Sheet. */
internal object ShowCsvWarningFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        opcode(Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterWithin(1)),
        opcode(Opcode.IF_EQZ, location = MatchAfterWithin(1)),
        resourceLiteral(ResourceType.STRING, "ocm_sheets_convert", location = MatchAfterWithin(5)),
        methodCall(name = "setCanceledOnTouchOutside"),
    ),
)
