package app.eightsix.extension.dialer.spam;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CallLog.Calls;
import android.provider.ContactsContract.PhoneLookup;
import android.telecom.Call;
import android.telecom.Connection;
import android.telecom.TelecomManager;
import android.telephony.TelephonyManager;

import java.time.Duration;
import java.util.List;

/** Tells if a call is spam. Only {@link SpamCheck} uses data that is not on the phone. */
final class CallRules {
    /** Brazil gives this prefix to telemarketing. The country code can replace the zero. */
    private static final List<String> TELEMARKETING_PREFIXES = List.of("0303", "+550303", "+55303");

    private static final int INSISTENT_CALLS = 3;
    private static final Duration INSISTENT_PERIOD = Duration.ofDays(1);

    private final Context context;
    private final SpamSettings settings;

    CallRules(Context context, SpamSettings settings) {
        this.context = context;
        this.settings = settings;
    }

    /** Returns why the call is spam, or null if it is not. */
    String reasonToBlock(Call.Details call) {
        Uri handle = call.getHandle();
        String number = handle == null ? "" : handle.getSchemeSpecificPart();
        if (number.isEmpty() || call.getHandlePresentation() != TelecomManager.PRESENTATION_ALLOWED) {
            return settings.isOn(SpamSettings.HIDDEN) ? "Hidden number" : null;
        }

        CallerNumber caller = CallerNumber.of(number, settings.country());
        if (caller.startsWithAny(settings.prefixes(SpamSettings.ALLOWED_PREFIXES)) || isKnown(number)) return null;

        if (caller.startsWithAny(settings.prefixes(SpamSettings.BLOCKED_PREFIXES))) return "Blocked prefix";
        if (settings.isOn(SpamSettings.TELEMARKETING) && caller.startsWithAny(TELEMARKETING_PREFIXES)) {
            return "Telemarketing number";
        }
        if (settings.isOn(SpamSettings.UNVERIFIED)
                && call.getCallerNumberVerificationStatus() == Connection.VERIFICATION_STATUS_FAILED) {
            return "The network says that the number is false";
        }
        if (settings.isOn(SpamSettings.INSISTENT) && isInsistent(number)) return "Many calls in one day";
        if (settings.isOn(SpamSettings.GOOGLE_LIST) && SpamNumbers.of(context).contains(caller.international)) {
            return "In the spam list of Google";
        }
        // Last, so that Google gets only the numbers that no other rule knows.
        if (SpamCheck.isAvailable() && settings.isOn(SpamSettings.GOOGLE_CHECK)
                && SpamCheck.isSpam(caller.international, settings.country())) {
            return "Google says that it is spam";
        }
        return null;
    }

    private boolean isKnown(String number) {
        return context.getSystemService(TelephonyManager.class).isEmergencyNumber(number)
                || isContact(number)
                || countCalls(number, Calls.TYPE + " = " + Calls.OUTGOING_TYPE) > 0;
    }

    private boolean isContact(String number) {
        // Without the permission, a contact looks like a stranger. No call is blocked then.
        if (!isGranted(Manifest.permission.READ_CONTACTS)) return true;
        Uri contacts = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number));
        return countRows(contacts, PhoneLookup._ID, null) > 0;
    }

    private boolean isInsistent(String number) {
        String recent = Calls.DATE + " > " + (System.currentTimeMillis() - INSISTENT_PERIOD.toMillis());
        return countCalls(number, recent + " AND " + Calls.TYPE + " = " + Calls.INCOMING_TYPE) == 0
                && countCalls(number, recent) >= INSISTENT_CALLS;
    }

    private int countCalls(String number, String selection) {
        if (!isGranted(Manifest.permission.READ_CALL_LOG)) return 0;
        return countRows(Uri.withAppendedPath(Calls.CONTENT_FILTER_URI, Uri.encode(number)), Calls._ID, selection);
    }

    private int countRows(Uri uri, String column, String selection) {
        try (Cursor rows = context.getContentResolver().query(uri, new String[]{column}, selection, null, null)) {
            return rows == null ? 0 : rows.getCount();
        }
    }

    private boolean isGranted(String permission) {
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }
}
