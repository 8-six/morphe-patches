package app.eightsix.extension.shared;

import android.app.Activity;
import android.app.Fragment;
import android.content.res.Configuration;
import android.os.Build;
import android.view.View;

import java.util.function.Supplier;

@SuppressWarnings("deprecation") // The apps have their own copy of AndroidX, under other names.
public final class SettingsPage {
    private SettingsPage() {
    }

    /** Returns false if the activity was not opened with the action of the page. */
    public static boolean show(Activity activity, String action, String title, Supplier<Fragment> page) {
        if (!action.equals(activity.getIntent().getAction())) return false;

        // The theme of the activity is translucent and has no title.
        activity.setTheme(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        activity.setTitle(title);
        int nightMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && nightMode == Configuration.UI_MODE_NIGHT_YES;
        // The theme does not set the color of the icons in the status bar.
        if (!isNight) {
            activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        if (activity.getFragmentManager().findFragmentByTag(action) == null) {
            activity.getFragmentManager().beginTransaction()
                    .add(android.R.id.content, page.get(), action)
                    .commit();
        }
        return true;
    }
}
