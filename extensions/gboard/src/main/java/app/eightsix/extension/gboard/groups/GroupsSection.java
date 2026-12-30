package app.eightsix.extension.gboard.groups;

import android.preference.PreferenceCategory;

import app.eightsix.extension.shared.PreferencePage;

/** The settings of the connected groups. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
public final class GroupsSection {
    public static final String FILE = GroupSettings.FILE;

    private GroupsSection() {
    }

    public static void addTo(PreferencePage page) {
        PreferenceCategory keys = page.category("Keys");
        toggle(page, keys, Part.KEYS, "Replaces the key shape of the theme");
        page.toggle(keys, GroupSettings.BY_COLOR, "One group for each color",
                "Separates the letters from keys such as Enter");
        page.toggle(keys, GroupSettings.FILL, "Fill the short rows",
                "Makes the first and the last key of a short row wider");
        toggle(page, keys, Part.POPUPS, null);

        PreferenceCategory toolbar = page.category("Toolbar");
        toggle(page, toolbar, Part.TOOLBAR, null);
        toolbar.addPreference(new ToolbarGroupsPreference(page.getActivity()));
        toggle(page, toolbar, Part.SUGGESTIONS, null);

        // A preference finds the one it depends on only after both are on the page.
        page.findPreference(GroupSettings.BY_COLOR).setDependency(Part.KEYS.key);
        page.findPreference(GroupSettings.FILL).setDependency(Part.KEYS.key);
        page.findPreference(GroupSettings.SEPARATORS).setDependency(Part.TOOLBAR.key);

        PreferenceCategory more = page.category("Style");
        more.addPreference(new PanelsPreference(page.getActivity()));
        more.addPreference(new ShapePreference(page.getActivity()));
    }

    private static void toggle(PreferencePage page, PreferenceCategory category, Part part, String summary) {
        page.toggle(category, part.key, part.title, summary);
    }
}
