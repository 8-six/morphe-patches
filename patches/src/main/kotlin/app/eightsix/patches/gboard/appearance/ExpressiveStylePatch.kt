package app.eightsix.patches.gboard.appearance

import app.eightsix.patches.gboard.flags.CreateFlagFingerprint
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/flags/ExpressiveStyle;"

@Suppress("unused") // Morphe finds patches by reflection.
val expressiveStylePatch = patch(
    name = "Material 3 Expressive",
    description = "Turns on the rounded keys and the Material 3 Expressive theme that Gboard contains but does not use.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        // The last parameter lets a server change the flag.
        CreateFlagFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $EXTENSION_CLASS->isPart(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :other
                sget-object p3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                const/4 p4, 0x0
                :other
                nop
            """,
        )
    }
}
