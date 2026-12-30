package app.eightsix.extension.gboard.settings;

import android.app.Activity;

import app.eightsix.extension.gboard.dictionaries.DictionariesPage;
import app.eightsix.extension.gboard.groups.GroupsSection;
import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

/** The settings of all patches. */
@SuppressWarnings("unused") // Only the patched app calls the page.
public final class PatchSettingsPage extends PreferencePage {
    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, "app.eightsix.SETTINGS", "Patch settings", PatchSettingsPage::new);
    }

    public PatchSettingsPage() {
        super(GroupsSection.FILE);
    }

    @Override
    protected void addSettings() {
        if (hasDictionaries()) DictionariesPage.addTo(this);
        if (hasConnectedGroups()) GroupsSection.addTo(this);
    }

    /** The patch "Download dictionaries" changes the result. */
    private static boolean hasDictionaries() {
        return false;
    }

    /** The patch "Connected groups" changes the result. */
    private static boolean hasConnectedGroups() {
        return false;
    }
}
