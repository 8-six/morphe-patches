package app.eightsix.patches.gboard.flags

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/flags/ServerDefaults;"

@Suppress("unused") // Morphe finds patches by reflection.
val restoreServerDefaultsPatch = patch(
    name = "Restore server defaults",
    description = "Builds in the typing settings that Gboard normally gets from Google, such as when to correct an " +
        "earlier word.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        CreateFlagFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2, p3 }, $EXTENSION_CLASS->get(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p3
            """,
        )
        CreateResourceFlagFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->get(Ljava/lang/String;Z)Z
                move-result p2
            """,
        )
    }
}
