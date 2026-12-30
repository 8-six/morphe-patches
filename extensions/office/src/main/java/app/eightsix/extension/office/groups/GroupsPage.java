package app.eightsix.extension.office.groups;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.preference.PreferenceCategory;

import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

@SuppressWarnings({"deprecation", "unused"}) // Only the patched app calls the page.
public final class GroupsPage extends PreferencePage {
    private static final String PAGE = "app.eightsix.GROUPS";

    public GroupsPage() {
        super(GroupSettings.FILE);
    }

    public static Intent intent(Context context) {
        return SettingsPage.intent(context, PAGE);
    }

    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, PAGE, "Connected groups", GroupsPage::new);
    }

    @Override
    protected void addSettings() {
        PreferenceCategory parts = category("Parts");
        toggle(parts, GroupSettings.FORMAT_BAR, "Format bar", null);

        PreferenceCategory shape = category("Shape");
        sizes(shape, GroupSettings.GAP, "Space between the parts", GroupSettings.defaultSize(GroupSettings.GAP), "1", "2", "3", "4", "6");
        sizes(shape, GroupSettings.INNER, "Inner corners", GroupSettings.defaultSize(GroupSettings.INNER), "0", "2", "4", "6", "8", "12");
        sizes(shape, GroupSettings.OUTER, "Outer corners", GroupSettings.defaultSize(GroupSettings.OUTER), "8", "12", "16", "20");
    }
}
