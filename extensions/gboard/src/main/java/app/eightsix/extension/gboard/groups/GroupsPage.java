package app.eightsix.extension.gboard.groups;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.MultiSelectListPreference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import app.eightsix.extension.gboard.SettingsPage;

@SuppressWarnings({"deprecation", "unused"}) // Gboard has its own copy of AndroidX, under other names.
public final class GroupsPage extends PreferenceFragment {
    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, "app.eightsix.GROUPS", "Connected groups", GroupsPage::new);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getPreferenceManager().setSharedPreferencesName(GroupSettings.FILE);
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(getActivity());
        setPreferenceScreen(screen);

        PreferenceCategory parts = category(screen, "Parts");
        for (Part part : Part.values()) toggle(parts, part.key, part.title, null);

        PreferenceCategory keys = category(screen, "Keys");
        toggle(keys, GroupSettings.FILL, "Fill the short rows",
                "Makes the first and the last key of a short row wider");
        toggle(keys, GroupSettings.BY_COLOR, "Group the keys by color",
                "Connects only the keys that have the same color");

        PreferenceCategory toolbar = category(screen, "Toolbar");
        separators(toolbar);
        choice(toolbar, GroupSettings.SEPARATOR, "Space at a separator", "4", "8", "12", "16");

        PreferenceCategory shape = category(screen, "Shape");
        choice(shape, GroupSettings.GAP, "Space between the parts", "1", "2", "3", "4", "6");
        choice(shape, GroupSettings.INNER, "Inner corners", "0", "2", "4", "6", "8", "12");
        choice(shape, GroupSettings.OUTER, "Outer corners", "8", "12", "16", "20", "28");
    }

    private PreferenceCategory category(PreferenceScreen screen, String title) {
        PreferenceCategory category = new PreferenceCategory(getActivity());
        category.setTitle(title);
        screen.addPreference(category);
        return category;
    }

    private void toggle(PreferenceCategory category, String key, String title, String summary) {
        SwitchPreference preference = new SwitchPreference(getActivity());
        preference.setKey(key);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setDefaultValue(true);
        category.addPreference(preference);
    }

    private void separators(PreferenceCategory category) {
        SharedPreferences settings = getPreferenceManager().getSharedPreferences();
        String[] buttons = settings.getString(GroupSettings.BUTTONS, "").split("\n");
        MultiSelectListPreference preference = new MultiSelectListPreference(getActivity());
        preference.setKey(GroupSettings.SEPARATORS);
        preference.setTitle("Separators");
        preference.setDialogTitle("Put a separator after");
        if (buttons.length < 2) {
            preference.setSummary("Open the keyboard one time to see the buttons here");
            preference.setEnabled(false);
        } else {
            preference.setSummary("Divide the toolbar into groups");
        }

        // There is nothing to separate after the last button.
        String[] entries = new String[buttons.length - 1];
        String[] values = new String[buttons.length - 1];
        for (int i = 0; i < entries.length; i++) {
            entries[i] = (i + 1) + ". " + buttons[i];
            values[i] = String.valueOf(i + 1);
        }
        preference.setEntries(entries);
        preference.setEntryValues(values);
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
