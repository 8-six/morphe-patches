package app.eightsix.extension.gboard.groups;

import android.content.SharedPreferences;
import android.preference.MultiSelectListPreference;
import android.preference.PreferenceCategory;

import app.eightsix.extension.shared.PreferencePage;

/** The settings of the connected groups. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
public final class GroupsSection {
    public static final String FILE = GroupSettings.FILE;

    private GroupsSection() {
    }

    public static void addTo(PreferencePage page) {
        PreferenceCategory parts = page.category("Connected groups");
        for (Part part : Part.values()) page.toggle(parts, part.key, part.title, null);

        PreferenceCategory keys = page.category("Keys");
        page.toggle(keys, GroupSettings.FILL, "Fill the short rows",
                "Makes the first and the last key of a short row wider");
        page.toggle(keys, GroupSettings.BY_COLOR, "Group the keys by color",
                "Connects only the keys that have the same color");

        PreferenceCategory toolbar = page.category("Toolbar");
        separators(page, toolbar);
        sizes(page, toolbar, GroupSettings.SEPARATOR, "Space at a separator", "4", "8", "12", "16");

        PreferenceCategory shape = page.category("Shape of the groups");
        sizes(page, shape, GroupSettings.GAP, "Space between the parts", "1", "2", "3", "4", "6");
        sizes(page, shape, GroupSettings.INNER, "Inner corners", "0", "2", "4", "6", "8", "12");
        sizes(page, shape, GroupSettings.OUTER, "Outer corners", "8", "12", "16", "20", "28");
    }

    private static void sizes(PreferencePage page, PreferenceCategory category, String key, String title,
                              String... values) {
        page.sizes(category, key, title, GroupSettings.defaultSize(key), values);
    }

    private static void separators(PreferencePage page, PreferenceCategory category) {
        SharedPreferences settings = page.getPreferenceManager().getSharedPreferences();
        String[] buttons = settings.getString(GroupSettings.BUTTONS, "").split("\n");
        MultiSelectListPreference preference = new MultiSelectListPreference(page.getActivity());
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
}
