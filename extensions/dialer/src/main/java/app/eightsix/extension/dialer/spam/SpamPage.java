package app.eightsix.extension.dialer.spam;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.widget.Toast;

import app.eightsix.extension.shared.SettingsPage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@SuppressWarnings({"deprecation", "unused"}) // Phone has its own copy of AndroidX, under other names.
public final class SpamPage extends PreferenceFragment implements SharedPreferences.OnSharedPreferenceChangeListener {
    static final String ALLOW = "app.eightsix.ALLOW_NUMBER";
    private static final String PAGE = "app.eightsix.SPAM";

    private SpamSettings settings;
    private Preference update;

    /** Called for the entry in the settings of Phone. */
    public static Intent intent(Context context) {
        return intent(context, PAGE);
    }

    /** An activity of the original manifest, because a mounted app cannot add one. */
    static Intent intent(Context context, String action) {
        return new Intent(action).setClassName(context, "com.google.android.gms.common.api.GoogleApiActivity");
    }

    /** Called when the activity is created. Returns false if it was not opened by this class. */
    public static boolean show(Activity activity) {
        Intent intent = activity.getIntent();
        if (!ALLOW.equals(intent.getAction())) {
            return SettingsPage.show(activity, PAGE, "Spam protection", SpamPage::new);
        }

        String number = intent.getData().getSchemeSpecificPart();
        new SpamSettings(activity).allow(number);
        SpamNotification.cancel(activity, number);
        Toast.makeText(activity, number + " can call you", Toast.LENGTH_LONG).show();
        activity.finish();
        return true;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = new SpamSettings(getActivity());
        getPreferenceManager().setSharedPreferencesName(SpamSettings.FILE);
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(getActivity());
        setPreferenceScreen(screen);

        PreferenceCategory calls = category(screen, "Spam calls");
        choice(calls, SpamSettings.ACTION, "When a spam call comes", SpamSettings.IGNORE,
                List.of("Ignore it: the phone does not ring",
                        "Reject it: the call ends",
                        "Let it ring, and show a warning"),
                List.of(SpamSettings.IGNORE, SpamSettings.REJECT, SpamSettings.WARN));

        PreferenceCategory rules = category(screen, "Block");
        toggle(rules, SpamSettings.TELEMARKETING, "Telemarketing", "Numbers that start with 0303, in Brazil");
        toggle(rules, SpamSettings.UNVERIFIED, "False numbers",
                "Calls where the network finds that the number is not the one of the caller");
        toggle(rules, SpamSettings.HIDDEN, "Hidden numbers", "Hospitals and companies also hide their number");
        toggle(rules, SpamSettings.INSISTENT, "Insistent numbers", "The fourth call in one day, if you answered none");
        prefixes(rules, SpamSettings.BLOCKED_PREFIXES, "Other numbers", "None");

        PreferenceCategory allowed = category(screen, "Never block");
        prefixes(allowed, SpamSettings.ALLOWED_PREFIXES, "Allowed numbers",
                "Your contacts and the numbers that you called always pass");

        SpamList.restoreSchedule(getActivity());
        if (!SpamList.isAvailable() && !SpamCheck.isAvailable()) return;

        PreferenceCategory google = category(screen, "Google");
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

        update = new Preference(getActivity());
        update.setTitle("Update now");
        update.setOnPreferenceClickListener(preference -> {
            preference.setSummary("Downloading…");
            Context context = getActivity().getApplicationContext();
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

    @Override
    public void onResume() {
        super.onResume();
        settings.preferences.registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onPause() {
        super.onPause();
        settings.preferences.unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        switch (key) {
            case SpamSettings.LIST_STATUS:
                getActivity().runOnUiThread(this::showStatus);
                break;
            case SpamSettings.GOOGLE_LIST:
            case SpamSettings.COUNTRY:
            case SpamSettings.INTERVAL_HOURS:
            case SpamSettings.WIFI_ONLY:
                SpamList.schedule(getActivity());
                break;
            default:
        }
    }

    private PreferenceCategory category(PreferenceScreen screen, String title) {
        PreferenceCategory category = new PreferenceCategory(getActivity());
        category.setTitle(title);
        screen.addPreference(category);
        return category;
    }

    private Preference toggle(PreferenceCategory category, String key, String title, String summary) {
        SwitchPreference preference = new SwitchPreference(getActivity());
        preference.setKey(key);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setDefaultValue(SpamSettings.isOnByDefault(key));
        category.addPreference(preference);
        return preference;
    }

    private void prefixes(PreferenceCategory category, String key, String title, String emptySummary) {
        EditTextPreference preference = new EditTextPreference(getActivity());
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
        codes.sort(Comparator.comparing(SpamPage::countryName));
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
        ListPreference preference = new ListPreference(getActivity());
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
