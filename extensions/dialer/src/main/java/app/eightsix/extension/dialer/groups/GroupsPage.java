package app.eightsix.extension.dialer.groups;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.preference.PreferenceCategory;

import app.eightsix.extension.dialer.EntryIcon;
import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

@SuppressWarnings({"deprecation", "unused"}) // Only the patched app calls the page.
public final class GroupsPage extends PreferencePage {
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

    public GroupsPage() {
        super(GroupSettings.FILE);
    }

    @Override
    protected void addSettings() {
        PreferenceCategory parts = category("Parts");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) toggle(parts, GroupSettings.KEYPAD, "Keypad", null);
        toggle(parts, GroupSettings.FILTERS, "Filters above the calls", null);

        PreferenceCategory shape = category("Shape");
        sizes(shape, GroupSettings.GAP, "Space between the parts", "1", "2", "3", "4", "6");
        sizes(shape, GroupSettings.INNER, "Inner corners", "0", "4", "6", "8", "12");
        sizes(shape, GroupSettings.OUTER, "Outer corners of the keypad", "16", "20", "28", "36");
    }

    @Override
    protected int defaultSize(String key) {
        return GroupSettings.defaultSize(key);
    }
}
