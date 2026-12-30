package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.string

/** All the loggers call this method of Clearcut, the logging library of Google. It returns a task. */
private object SendLogFingerprint : Fingerprint(
    filters = listOf(string("resolveComplianceData should not be invoked more than once per log.")),
)

/** Makes the app drop its logs instead of handing them to Play services, which send them to Google. */
internal fun discardLogs() = SendLogFingerprint.method.apply {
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
