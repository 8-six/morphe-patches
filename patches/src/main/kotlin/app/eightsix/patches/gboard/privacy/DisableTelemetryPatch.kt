package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused") // Morphe finds patches by reflection.
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops the usage logs, crash reports and performance measurements that Gboard sends to Google.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        StartNativeCrashHandlerFingerprint.method.returnEarly()

        SendLogFingerprint.method.apply {
            // `Tasks.forResult`. The callers wait for the task, so they get one that is already complete.
            val createCompletedTask = Fingerprint(
                isStatic = true,
                returnType = returnType,
                parameters = listOf("Ljava/lang/Object;"),
            ).method

            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-static { v0 }, $createCompletedTask
                    move-result-object v0
                    return-object v0
                """,
            )
        }
    }
}
