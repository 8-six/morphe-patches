package app.eightsix.patches.gboard.flags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException

/** Gives each flag a value of the type `Boolean` or `Long`, which a server cannot change. */
internal fun forceFlags(vararg flags: Pair<String, Any>) {
    val overrides = flags.withIndex().joinToString("\n") { (index, flag) ->
        val (name, value) = flag
        val type = when (value) {
            is Boolean -> "Ljava/lang/Boolean;"
            is Long -> "Ljava/lang/Long;"
            else -> throw PatchException("$name has an unsupported value: $value")
        }

        """
            const-string t0, "$name"
            invoke-virtual { t0, p2 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result t0
            if-eqz t0, :other_$index
            const-string t0, "$value"
            invoke-static { t0 }, $type->valueOf(Ljava/lang/String;)$type
            move-result-object p3
            const/4 p4, 0x0
            :other_$index
            nop
        """
    }

    CreateFlagFingerprint.method.addInstructions(0, overrides)
}
