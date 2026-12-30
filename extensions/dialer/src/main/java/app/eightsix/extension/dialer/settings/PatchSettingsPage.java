package app.eightsix.extension.dialer.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;

import app.eightsix.extension.dialer.EntryIcon;
import app.eightsix.extension.dialer.groups.GroupsSection;
import app.eightsix.extension.dialer.spam.SpamSection;
import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

/** The settings of all patches. */
@SuppressWarnings("unused") // Only the patched app calls the page.
public final class PatchSettingsPage extends PreferencePage {
    public static final String FILE = "eightsix_spam";

    private static final String PAGE = "app.eightsix.SETTINGS";

    private SpamSection spam;

    /** Called for the entry in the settings of Phone. */
    public static Intent intent(Context context) {
        return SettingsPage.intent(context, PAGE);
    }

    /** Called for the entry in the settings of Phone. */
    public static Drawable icon(Context context) {
        return EntryIcon.groups(context);
    }

    /** Called when the activity is created. Returns false if it was not opened by the patches. */
    public static boolean show(Activity activity) {
        return SpamSection.allowNumber(activity)
                || SettingsPage.show(activity, PAGE, "Patch settings", PatchSettingsPage::new);
    }

    public PatchSettingsPage() {
        super(FILE);
    }

    @Override
    protected void addSettings() {
        if (hasSpamProtection()) spam = new SpamSection(this);
        if (hasConnectedGroups()) GroupsSection.addTo(this);
    }

    /** The patch "Spam protection" changes the result. */
    private static boolean hasSpamProtection() {
        return false;
    }

    /** The patch "Connected groups" changes the result. */
    private static boolean hasConnectedGroups() {
        return false;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (spam != null) spam.startUpdates();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (spam != null) spam.stopUpdates();
    }
}
