package app.eightsix.extension.dialer.groups;

import android.os.Build;
import android.preference.PreferenceCategory;

import app.eightsix.extension.shared.PreferencePage;

/** The settings of the connected groups. */
@SuppressWarnings("deprecation") // Phone has its own copy of AndroidX, under other names.
public final class GroupsSection {
    private GroupsSection() {
    }

    public static void addTo(PreferencePage page) {
        GroupSettings.moveOldFile(page.getActivity());

        PreferenceCategory parts = page.category("Connected groups");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            page.toggle(parts, GroupSettings.KEYPAD, "Keypad", null);
        }
        page.toggle(parts, GroupSettings.FILTERS, "Filters above the calls", null);

        PreferenceCategory shape = page.category("Shape of the groups");
        sizes(page, shape, GroupSettings.GAP, "Space between the parts", "1", "2", "3", "4", "6");
        sizes(page, shape, GroupSettings.INNER, "Inner corners", "0", "4", "6", "8", "12");
        sizes(page, shape, GroupSettings.OUTER, "Outer corners of the keypad", "16", "20", "28", "36");
    }

    private static void sizes(PreferencePage page, PreferenceCategory category, String key, String title,
                              String... values) {
        page.sizes(category, key, title, GroupSettings.defaultSize(key), values);
    }
}
