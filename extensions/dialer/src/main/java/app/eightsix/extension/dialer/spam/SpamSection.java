package app.eightsix.extension.dialer.spam;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.SwitchPreference;
import android.widget.Toast;

import app.eightsix.extension.shared.PreferencePage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** The settings of the spam protection. */
@SuppressWarnings("deprecation") // Phone has its own copy of AndroidX, under other names.
public final class SpamSection implements SharedPreferences.OnSharedPreferenceChangeListener {
    static final String ALLOW = "app.eightsix.ALLOW_NUMBER";

    private final PreferencePage page;
    private final Activity activity;
    private final SpamSettings settings;
    private Preference update;

    /** Called for the button of a notification. Returns false if the activity was not opened by it. */
    public static boolean allowNumber(Activity activity) {
        Intent intent = activity.getIntent();
        if (!ALLOW.equals(intent.getAction())) return false;

        String number = intent.getData().getSchemeSpecificPart();
        new SpamSettings(activity).allow(number);
        SpamNotification.cancel(activity, number);
        Toast.makeText(activity, number + " can call you", Toast.LENGTH_LONG).show();
        activity.finish();
        return true;
    }

    public SpamSection(PreferencePage page) {
        this.page = page;
        activity = page.getActivity();
        settings = new SpamSettings(activity);

        PreferenceCategory calls = page.category("Spam calls");
        choice(calls, SpamSettings.ACTION, "When a spam call comes", SpamSettings.IGNORE,
                List.of("Ignore it: the phone does not ring",
                        "Reject it: the call ends",
                        "Let it ring, and show a warning"),
                List.of(SpamSettings.IGNORE, SpamSettings.REJECT, SpamSettings.WARN));

        PreferenceCategory rules = page.category("Block spam calls");
        toggle(rules, SpamSettings.TELEMARKETING, "Telemarketing", "Numbers that start with 0303, in Brazil");
        toggle(rules, SpamSettings.UNVERIFIED, "False numbers",
                "Calls where the network finds that the number is not the one of the caller");
        toggle(rules, SpamSettings.HIDDEN, "Hidden numbers", "Hospitals and companies also hide their number");
        toggle(rules, SpamSettings.INSISTENT, "Insistent numbers", "The fourth call in one day, if you answered none");
        prefixes(rules, SpamSettings.BLOCKED_PREFIXES, "Other numbers", "None");

        PreferenceCategory allowed = page.category("Never block");
        prefixes(allowed, SpamSettings.ALLOWED_PREFIXES, "Allowed numbers",
                "Your contacts and the numbers that you called always pass");

        SpamList.restoreSchedule(activity);
        if (!SpamList.isAvailable() && !SpamCheck.isAvailable()) return;

        PreferenceCategory google = page.category("Spam protection of Google");
        countries(google);
        if (SpamList.isAvailable()) addList(google);
        if (SpamCheck.isAvailable()) {
            toggle(google, SpamSettings.GOOGLE_CHECK, "Ask Google about unknown numbers",
                    "Google gets the number that calls you, your country and your IP address, but not your number or "
                            + "account. Contacts and numbers that a rule knows stay on the phone.");
        }
    }

    private void addList(PreferenceCategory list) {
        toggle(list, SpamSettings.GOOGLE_LIST, "Block the numbers in the list",
                "Phone downloads the list and searches it on the phone. Google gets your country and IP address, "
                        + "but not who calls you.");
        Preference interval = choice(list, SpamSettings.INTERVAL_HOURS, "Update the list", "24",
                List.of("Every 6 hours", "Every 12 hours", "Every day", "Every week", "Only when I select it"),
                List.of("6", "12", "24", "168", "0"));
        Preference wifiOnly = toggle(list, SpamSettings.WIFI_ONLY, "Only on Wi-Fi", "The list uses about 0.4 MB");

        update = new Preference(activity);
        update.setTitle("Update now");
        update.setOnPreferenceClickListener(preference -> {
            preference.setSummary("Downloading…");
            Context context = activity.getApplicationContext();
            new Thread(() -> SpamList.update(context), "SpamList").start();
            return true;
        });
        list.addPreference(update);
        showStatus();

        for (Preference preference : List.of(interval, wifiOnly, update)) {
            preference.setDependency(SpamSettings.GOOGLE_LIST);
        }
    }

    private void showStatus() {
        update.setSummary(settings.preferences.getString(SpamSettings.LIST_STATUS, "Not downloaded"));
    }

    public void startUpdates() {
        settings.preferences.registerOnSharedPreferenceChangeListener(this);
    }

    public void stopUpdates() {
        settings.preferences.unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        switch (key) {
            case SpamSettings.LIST_STATUS:
                activity.runOnUiThread(this::showStatus);
                break;
            case SpamSettings.GOOGLE_LIST:
            case SpamSettings.COUNTRY:
            case SpamSettings.INTERVAL_HOURS:
            case SpamSettings.WIFI_ONLY:
                SpamList.schedule(activity);
                break;
            default:
        }
    }

    private Preference toggle(PreferenceCategory category, String key, String title, String summary) {
        SwitchPreference preference = new SwitchPreference(activity);
        preference.setKey(key);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setDefaultValue(SpamSettings.isOnByDefault(key));
        category.addPreference(preference);
        return preference;
    }

    private void prefixes(PreferenceCategory category, String key, String title, String emptySummary) {
        EditTextPreference preference = new EditTextPreference(activity);
        preference.setKey(key);
        preference.setTitle(title);
        preference.setDialogTitle(title);
        preference.setDialogMessage("Write numbers, or the start of numbers such as 0303 or +5511. Put each one on a "
                + "new line.");
        preference.getEditText().setSingleLine(false);
        preference.setOnPreferenceChangeListener((changed, value) -> {
            changed.setSummary(summary((String) value, emptySummary));
            return true;
        });
        preference.setSummary(summary(settings.preferences.getString(key, ""), emptySummary));
        category.addPreference(preference);
    }

    private static String summary(String prefixes, String emptySummary) {
        List<String> parsed = CallerNumber.parsePrefixes(prefixes);
        return parsed.isEmpty() ? emptySummary : String.join(", ", parsed);
    }

    private void countries(PreferenceCategory category) {
        List<String> codes = new ArrayList<>(List.of(Locale.getISOCountries()));
        codes.sort(Comparator.comparing(SpamSection::countryName));
        List<String> names = new ArrayList<>();
        for (String code : codes) names.add(countryName(code));

        names.add(0, "Country of the phone: " + countryName(settings.countryOfPhone()));
        codes.add(0, "");
        choice(category, SpamSettings.COUNTRY, "Country", "", names, codes);
    }

    private static String countryName(String code) {
        return new Locale("", code).getDisplayCountry();
    }

    private Preference choice(PreferenceCategory category, String key, String title, String defaultValue,
                        List<String> names, List<String> values) {
        ListPreference preference = new ListPreference(activity);
        preference.setKey(key);
        preference.setTitle(title);
        preference.setDialogTitle(title);
        preference.setEntries(names.toArray(new String[0]));
        preference.setEntryValues(values.toArray(new String[0]));
        preference.setDefaultValue(defaultValue);
        preference.setSummary("%s");
        category.addPreference(preference);
        return preference;
    }
}
