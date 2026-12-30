package app.eightsix.patches.dialer.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** Describes the request for the name behind a number. */
internal object GetCallInfoFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(string("google.internal.dialer.v1.DialerCallInfoLookupService"), string("GetCallInfo")),
)

/** Asks whether one number is spam. The download of the list of spam numbers does not use it. */
internal object GetSpamCallerInfoFingerprint : Fingerprint(
    filters = listOf(string("scooby.SpamProtectionService"), string("GetCallerInfo")),
)
