package app.eightsix.patches.gboard.typing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object PressEffectPlayerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("com/google/android/libraries/inputmethod/keypresseffect/module/PressEffectPlayerImpl"),
    ),
)
