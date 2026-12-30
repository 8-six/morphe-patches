package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly

/** `ConnectionResult.SERVICE_MISSING` */
private const val SERVICE_MISSING = 1

/** `GooglePlayServicesUtil.isGooglePlayServicesAvailable`, which returns the code of a `ConnectionResult`. */
private object GetPlayServicesStatusFingerprint : Fingerprint(
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(string("Google Play services out of date for ", StringComparisonType.STARTS_WITH)),
)

private object ShowPlayServicesNotificationFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("GMS core API Availability. ConnectionResult=%s, methodKey=%d, tag=%s")),
)

/** Makes the client library of Play services report that they are not installed. */
internal fun reportPlayServicesMissing() {
    GetPlayServicesStatusFingerprint.method.returnEarly(SERVICE_MISSING)
    // It asks to install Play services.
    ShowPlayServicesNotificationFingerprint.method.returnEarly()
}
