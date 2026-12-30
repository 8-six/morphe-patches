package app.eightsix.extension.dialer.groups;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import app.eightsix.extension.dialer.EntryIcon;
import app.eightsix.extension.shared.SettingsPage;

@SuppressWarnings({"deprecation", "unused"}) // Phone has its own copy of AndroidX, under other names.
public final class GroupsPage extends PreferenceFragment {
    private static final String PAGE = "app.eightsix.GROUPS";

    /** Called for the entry in the settings of Phone. */
    public static Intent intent(Context context) {
        return SettingsPage.intent(context, PAGE);
    }

    /** Called for the entry in the settings of Phone. */
    public static Drawable icon(Context context) {
        return EntryIcon.groups(context);
    }

    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, PAGE, "Connected groups", GroupsPage::new);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getPreferenceManager().setSharedPreferencesName(GroupSettings.FILE);
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(getActivity());
        setPreferenceScreen(screen);

        PreferenceCategory parts = category(screen, "Parts");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) toggle(parts, GroupSettings.KEYPAD, "Keypad");
        toggle(parts, GroupSettings.FILTERS, "Filters above the calls");

        PreferenceCategory shape = category(screen, "Shape");
        choice(shape, GroupSettings.GAP, "Space between the parts", "1", "2", "3", "4", "6");
        choice(shape, GroupSettings.INNER, "Inner corners", "0", "4", "6", "8", "12");
        choice(shape, GroupSettings.OUTER, "Outer corners of the keypad", "16", "20", "28", "36");
    }

    private PreferenceCategory category(PreferenceScreen screen, String title) {
        PreferenceCategory category = new PreferenceCategory(getActivity());
        category.setTitle(title);
        screen.addPreference(category);
        return category;
    }

    private void toggle(PreferenceCategory category, String key, String title) {
        SwitchPreference preference = new SwitchPreference(getActivity());
        preference.setKey(key);
        preference.setTitle(title);
        preference.setDefaultValue(true);
        category.addPreference(preference);
    }

    private void choice(PreferenceCategory category, String key, String title, String... values) {
        ListPreference preference = new ListPreference(getActivity());
        String[] labels = new String[values.length];
        for (int i = 0; i < values.length; i++) labels[i] = values[i] + " dp";
        preference.setKey(key);
        preference.setTitle(title);
        preference.setDialogTitle(title);
        preference.setEntries(labels);
        preference.setEntryValues(values);
        preference.setDefaultValue(String.valueOf(GroupSettings.defaultSize(key)));
        preference.setSummary("%s");
        category.addPreference(preference);
    }
}
