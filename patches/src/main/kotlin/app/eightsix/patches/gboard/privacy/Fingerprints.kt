package app.eightsix.patches.gboard.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/** `GooglePlayServicesUtil.isGooglePlayServicesAvailable`, which returns the code of a `ConnectionResult`. */
internal object GetPlayServicesStatusFingerprint : Fingerprint(
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(string("Google Play services out of date for ", StringComparisonType.STARTS_WITH)),
)

internal object ShowPlayServicesNotificationFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("GMS core API Availability. ConnectionResult=%s, methodKey=%d, tag=%s")),
)

private object GCoreUtilsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("com/google/android/libraries/inputmethod/gcore/GCoreUtils")),
)

/** Gboard turns this off by itself when Play services crash. */
internal object CanUsePlayServicesFingerprint : Fingerprint(
    classFingerprint = GCoreUtilsFingerprint,
    returnType = "Z",
    parameters = listOf(),
)

internal object LauncherOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;",
    name = "onResume",
    filters = listOf(methodCall(definingClass = "Landroid/app/Activity;", name = "onResume")),
)

/** Opens the setup or the settings. The parameter is whether a dynamic link was handled. */
internal object LauncherContinueFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;",
    returnType = "V",
    parameters = listOf("Z"),
)

/** Opens the file with the flags from the server, or the one with the flags that the user set. */
internal object OpenStoredFlagsFingerprint : Fingerprint(
    filters = listOf(string("flag_value"), string("flag_override")),
)

internal object IsHttpEngineEnabledFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/net/impl/HttpEngineNativeProvider;",
    name = "isEnabled",
)

internal object IsPlayServicesCronetEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/net/PlayServicesCronetProvider;",
    name = "isEnabled",
)

/** All the loggers call this method of Clearcut, the logging library of Google. It returns a task. */
internal object SendLogFingerprint : Fingerprint(
    filters = listOf(string("resolveComplianceData should not be invoked more than once per log.")),
)

internal object StartNativeCrashHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;",
    returnType = "V",
    filters = listOf(string("Primes-nativecrash-sidecar")),
)
