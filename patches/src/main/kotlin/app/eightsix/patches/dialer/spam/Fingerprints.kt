package app.eightsix.patches.dialer.spam

import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/** Android calls it before the phone rings. */
internal object OnScreenCallFingerprint : Fingerprint(
    definingClass = "Lcom/android/dialer/externals/androidapis/telecom/callscreeningservice/DialerCallScreeningService;",
    name = "onScreenCall",
)

internal object OnStartSpamJobFingerprint : Fingerprint(
    definingClass = "Lcom/android/dialer/spam/inapp/SpamJobService;",
    name = "onStartJob",
)

/** Removes the old entries from the settings, and adds the new ones. */
internal object ShowSettingsFingerprint : Fingerprint(
    filters = listOf(
        string("com/android/dialer/multibindingsettings/impl/DialerSettingsFragmentPeer\$1"),
        methodCall(definingClass = "Landroidx/preference/Preference;", parameters = listOf(), returnType = "V"),
        string("has banner data"),
        methodCall(
            definingClass = "Landroidx/preference/PreferenceGroup;",
            parameters = listOf("Landroidx/preference/Preference;"),
            returnType = "V",
        ),
    ),
)

internal object DownloadSpamListFingerprint : Fingerprint(
    filters = listOf(
        string("X-Goog-Api-Key"),
        string("AIza", StringComparisonType.STARTS_WITH),
        string("getAndUpdateServerSpamList"),
    ),
)

internal object IsSpamListAvailableFingerprint : Fingerprint(
    definingClass = "$EXTENSION_PACKAGE/spam/SpamList;",
    name = "isAvailable",
)

internal object IsSpamCheckAvailableFingerprint : Fingerprint(
    definingClass = "$EXTENSION_PACKAGE/spam/SpamCheck;",
    name = "isAvailable",
)

internal object GetApiKeyFingerprint : Fingerprint(
    definingClass = "$EXTENSION_PACKAGE/spam/GoogleServer;",
    name = "apiKey",
)
