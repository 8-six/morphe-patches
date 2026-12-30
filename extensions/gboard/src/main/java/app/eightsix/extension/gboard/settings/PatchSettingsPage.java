package app.eightsix.extension.gboard.settings;

import android.app.Activity;
import android.content.Intent;
import android.preference.PreferenceCategory;

import app.eightsix.extension.gboard.backup.BackupSection;
import app.eightsix.extension.gboard.calculator.Calculator;
import app.eightsix.extension.gboard.clipboard.ClipButtons;
import app.eightsix.extension.gboard.dictionaries.DictionariesPage;
import app.eightsix.extension.gboard.groups.GroupsSection;
import app.eightsix.extension.gboard.themes.ImageThemesPreference;
import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

/** The settings of all patches. */
@SuppressWarnings({"deprecation", "unused"}) // Gboard has its own copy of AndroidX. Only the patched app calls the page.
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
        if (hasDictionaries() || hasImageThemes()) {
            PreferenceCategory downloads = category("Downloads");
            if (hasDictionaries()) DictionariesPage.addTo(this, downloads);
            if (hasImageThemes()) downloads.addPreference(new ImageThemesPreference(getActivity()));
        }
        if (hasCalculator() || hasClipButtons()) {
            PreferenceCategory tools = category("Tools");
            if (hasCalculator()) {
                toggle(tools, Calculator.SWITCH, "Results of calculations", "Shows 96 above the letters after 12*8");
            }
            if (hasClipButtons()) {
                toggle(tools, ClipButtons.SWITCH, "Buttons in the clipboard",
                        "One for each link, email address and number in a text");
            }
        }
        if (hasConnectedGroups()) GroupsSection.addTo(this);
        if (hasBackup()) BackupSection.addTo(this);
    }

    @Override
    public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        BackupSection.onActivityResult(getActivity(), request, result, data);
    }

    /** The patch "Download dictionaries" changes the result. */
    private static boolean hasDictionaries() {
        return false;
    }

    /** The patch "Download image themes" changes the result. */
    private static boolean hasImageThemes() {
        return false;
    }

    /** The patch "Connected groups" changes the result. */
    private static boolean hasConnectedGroups() {
        return false;
    }

    /** The patch "Results of calculations" changes the result. */
    private static boolean hasCalculator() {
        return false;
    }

    /** The patch "Buttons in the clipboard" changes the result. */
    private static boolean hasClipButtons() {
        return false;
    }

    /** The patch "Backup" changes the result. */
    private static boolean hasBackup() {
        return false;
    }
}
