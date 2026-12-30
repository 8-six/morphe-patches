package app.eightsix.patches.gboard.clipboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/** The number of recent items that Gboard shows. */
private const val RECENT_ITEMS = 5

/** The number of items that Gboard keeps, which includes the pinned ones. */
internal const val ALL_ITEMS = 100

/** Uses the same constant for the size of an array and for the number of recent items. */
internal object LoadItemsFingerprint : Fingerprint(
    filters = listOf(
        literal(RECENT_ITEMS),
        opcode(Opcode.NEW_ARRAY, MatchAfterImmediately()),
        string("(%s & %d) = 0 AND (%s & %d) = 0 AND %s >= ?"),
    ),
)

/** Loads the items again after a change. */
internal object ReloadItemsFingerprint : Fingerprint(
    filters = listOf(
        string("timestamp DESC limit %d"),
        newInstance("Ljava/util/HashSet;"),
        literal(RECENT_ITEMS),
    ),
)

private object ClipboardAdapterFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;",
    ),
)

/** Removes the oldest items from the list on the screen. */
internal object TrimItemsFingerprint : Fingerprint(
    classFingerprint = ClipboardAdapterFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(ALL_ITEMS),
        newInstance("Ljava/util/HashSet;"),
        literal(RECENT_ITEMS),
    ),
)

/** Puts a clip into a card. The card is the first view that gets a listener. */
internal object BindClipFingerprint : Fingerprint(
    classFingerprint = ClipboardAdapterFingerprint,
    returnType = "V",
    parameters = listOf("L", "I"),
    filters = listOf(
        methodCall(smali = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"),
        methodCall(smali = "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V"),
    ),
)
