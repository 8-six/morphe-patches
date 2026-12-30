package app.eightsix.extension.dialer.spam;

import android.content.Context;
import android.content.SharedPreferences;
import android.telephony.TelephonyManager;

import app.eightsix.extension.dialer.settings.PatchSettingsPage;

import java.util.List;
import java.util.Locale;

/** The values that the user selects on {@link PatchSettingsPage}. */
final class SpamSettings {
    static final String ACTION = "action";
    static final String IGNORE = "ignore";
    static final String REJECT = "reject";
    static final String WARN = "warn";

    static final String TELEMARKETING = "telemarketing";
    static final String UNVERIFIED = "unverified";
    static final String HIDDEN = "hidden";
    static final String INSISTENT = "insistent";
    static final String BLOCKED_PREFIXES = "blocked_prefixes";
    static final String ALLOWED_PREFIXES = "allowed_prefixes";

    static final String GOOGLE_CHECK = "google_check";
    static final String GOOGLE_LIST = "google_list";
    static final String COUNTRY = "country";
    static final String INTERVAL_HOURS = "interval_hours";
    static final String WIFI_ONLY = "wifi_only";

    /** The result of the last download, for the page. */
    static final String LIST_STATUS = "list_status";

    final SharedPreferences preferences;
    private final Context context;

    SpamSettings(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PatchSettingsPage.FILE, Context.MODE_PRIVATE);
    }

    static boolean isOnByDefault(String key) {
        return key.equals(TELEMARKETING) || key.equals(UNVERIFIED) || key.equals(WIFI_ONLY);
    }

    boolean isOn(String key) {
        return preferences.getBoolean(key, isOnByDefault(key));
    }

    String action() {
        return preferences.getString(ACTION, IGNORE);
    }

    List<String> prefixes(String key) {
        return CallerNumber.parsePrefixes(preferences.getString(key, ""));
    }

    void allow(String number) {
        String allowed = preferences.getString(ALLOWED_PREFIXES, "");
        preferences.edit()
                .putString(ALLOWED_PREFIXES, allowed.isEmpty() ? number : allowed + "\n" + number)
                .apply();
    }

    /** Zero means that only the button on the page updates the list. */
    int intervalHours() {
        return Integer.parseInt(preferences.getString(INTERVAL_HOURS, "24"));
    }

    /** Returns the ISO code of the selected country, in lower case. */
    String country() {
        String selected = preferences.getString(COUNTRY, "");
        return selected.isEmpty() ? countryOfPhone() : selected;
    }

    String countryOfPhone() {
        TelephonyManager telephony = context.getSystemService(TelephonyManager.class);
        String country = telephony.getSimCountryIso();
        if (country.isEmpty()) country = telephony.getNetworkCountryIso();
        if (country.isEmpty()) country = Locale.getDefault().getCountry();
        return country.toLowerCase(Locale.ROOT);
    }
}
