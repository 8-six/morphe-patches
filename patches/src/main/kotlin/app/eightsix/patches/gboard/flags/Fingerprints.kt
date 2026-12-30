package app.eightsix.patches.gboard.flags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val GIF_EXTENSION =
    "Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;"
internal const val STICKER_EXTENSION =
    "Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;"

private object FlagManagerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("com/google/android/libraries/inputmethod/flag/FlagManager")),
)

/** The parameters are the type, the name, the default value and whether a server may change it. */
internal object CreateFlagFingerprint : Fingerprint(
    classFingerprint = FlagManagerFingerprint,
    parameters = listOf("Ljava/lang/Class;", "Ljava/lang/String;", "Ljava/lang/Object;", "Z"),
)

/** Creates a flag whose default value is in a resource. */
internal object CreateResourceFlagFingerprint : Fingerprint(
    classFingerprint = FlagManagerFingerprint,
    parameters = listOf("Ljava/lang/String;", "Z"),
)

/** The first field holds the flag that emojis, GIFs and stickers need. The second one holds the flag of Emoji Kitchen. */
internal object ExpressionFlagsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("config_expression"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
        string("enable_emoji_kitchen_browse_entry_point_v2"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

/** Returns the definition of one module, with the flags and the other modules that it needs. */
internal object GetExpressionModuleFingerprint : Fingerprint(
    name = "getModuleDef",
    custom = { method, _ ->
        val classes = method.instructionsOrNull
            ?.filter { it.opcode == Opcode.CONST_CLASS }
            ?.map { (it as ReferenceInstruction).reference.toString() }
            ?.toSet()
            .orEmpty()

        GIF_EXTENSION in classes && STICKER_EXTENSION in classes
    },
)

internal object GetFlagFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(string("Invalid flag: ")),
)

/** Tells if a keyboard shows the row of Emoji Kitchen. */
internal object ShouldShowEmojiKitchenFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    filters = listOf(string("shouldDisplayContentSuggestions"), string("Emoji Kitchen is not enabled.")),
)
