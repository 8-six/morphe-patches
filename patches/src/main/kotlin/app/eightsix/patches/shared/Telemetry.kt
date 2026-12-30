package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly

/** All the loggers call this method of Clearcut, the logging library of Google. It returns a task. */
private object SendLogFingerprint : Fingerprint(
    filters = listOf(string("resolveComplianceData should not be invoked more than once per log.")),
)

/** The task of Play services that keeps its result. */
private object GetTaskResultFingerprint : Fingerprint(
    filters = listOf(string("Task is already canceled.")),
)

private object SetTaskResultFingerprint : Fingerprint(
    classFingerprint = GetTaskResultFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
)

private object StartNativeCrashHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;",
    returnType = "V",
    filters = listOf(string("Primes-nativecrash-sidecar")),
)

internal fun disableNativeCrashReports() = StartNativeCrashHandlerFingerprint.method.returnEarly()

/** Makes the app drop its logs instead of handing them to Play services, which send them to Google. */
internal fun discardLogs() = SendLogFingerprint.method.apply {
    // The callers wait for the task, so they get one that is already complete.
    val setResult = SetTaskResultFingerprint.method
    val task = setResult.definingClass

    addInstructions(
        0,
        """
            new-instance v0, $task
            invoke-direct { v0 }, $task-><init>()V
            const/4 v1, 0x0
            invoke-virtual { v0, v1 }, $setResult
            return-object v0
        """,
    )
}
