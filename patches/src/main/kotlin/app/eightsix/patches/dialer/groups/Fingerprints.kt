package app.eightsix.patches.dialer.groups

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val KEYPAD_PACKAGE = "Lcom/google/android/libraries/communications/ux/views/dialpad"

internal object CreateKeyFingerprint : Fingerprint(
    definingClass = "$KEYPAD_PACKAGE/DialpadKey;",
    name = "<init>",
    filters = listOf(methodCall(name = "setOutlineProvider")),
)

internal object ResizeKeypadFingerprint : Fingerprint(
    definingClass = "$KEYPAD_PACKAGE/Dialpad;",
    name = "onSizeChanged",
    filters = listOf(opcode(Opcode.FLOAT_TO_INT)),
)

internal object FilterToStringFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("CallLogFilterUiData(stringResourceId=")),
)

/** Draws the filter at a position of the row. */
internal fun drawFilterAtFingerprint(filterClass: String) = Fingerprint(
    parameters = List(4) { "Ljava/lang/Object;" },
    filters = listOf(methodCall(definingClass = "Ljava/util/List;", name = "get"), checkCast(filterClass)),
)

/** Draws one filter. It has a space of 8 dp after it. */
internal fun drawFilterFingerprint(filterClass: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    filters = listOf(
        opcode(Opcode.SGET_OBJECT),
        checkCast("Landroid/content/res/Resources;", location = MatchAfterWithin(3)),
        literal(8f),
        literal(FILTER_CHIP_DEFAULTS),
        opcode(Opcode.INVOKE_STATIC_RANGE),
    ),
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == filterClass },
)

/** Reads the context from Compose. The other fields of [localsClass] contain the resources, for example. */
internal fun readContextFingerprint(localsClass: String) = Fingerprint(
    filters = listOf(
        fieldAccess(definingClass = localsClass, opcode = Opcode.SGET_OBJECT),
        methodCall(returnType = "Ljava/lang/Object;", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        checkCast("Landroid/content/Context;", location = MatchAfterImmediately()),
    ),
    // Records which filter the user selected. Many other methods read the context in the same way.
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/Integer;" },
)

/** The parameters of the filter chip for which Compose uses the default value, one bit for each parameter. */
internal const val FILTER_CHIP_DEFAULTS = 0x3bf0

internal object RoundedCornerShapeFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("RoundedCornerShape(topStart = ")),
)

internal object DpCornerSizeFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("CornerSize(size = "), string(".dp)")),
)
