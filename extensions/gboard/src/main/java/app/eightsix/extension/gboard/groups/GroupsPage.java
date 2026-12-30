package app.eightsix.extension.gboard.groups;

import android.app.Activity;
import android.content.SharedPreferences;
import android.preference.MultiSelectListPreference;
import android.preference.PreferenceCategory;

import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

@SuppressWarnings({"deprecation", "unused"}) // Only the patched app calls the page.
public final class GroupsPage extends PreferencePage {
    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, "app.eightsix.GROUPS", "Connected groups", GroupsPage::new);
    }

    public GroupsPage() {
        super(GroupSettings.FILE);
    }

    @Override
    protected void addSettings() {
        PreferenceCategory parts = category("Parts");
        for (Part part : Part.values()) toggle(parts, part.key, part.title, null);

        PreferenceCategory keys = category("Keys");
        toggle(keys, GroupSettings.FILL, "Fill the short rows",
                "Makes the first and the last key of a short row wider");
        toggle(keys, GroupSettings.BY_COLOR, "Group the keys by color",
                "Connects only the keys that have the same color");

        PreferenceCategory toolbar = category("Toolbar");
        separators(toolbar);
        sizes(toolbar, GroupSettings.SEPARATOR, "Space at a separator", "4", "8", "12", "16");

        PreferenceCategory shape = category("Shape");
        sizes(shape, GroupSettings.GAP, "Space between the parts", "1", "2", "3", "4", "6");
        sizes(shape, GroupSettings.INNER, "Inner corners", "0", "2", "4", "6", "8", "12");
        sizes(shape, GroupSettings.OUTER, "Outer corners", "8", "12", "16", "20", "28");
    }

    @Override
    protected int defaultSize(String key) {
        return GroupSettings.defaultSize(key);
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
}
