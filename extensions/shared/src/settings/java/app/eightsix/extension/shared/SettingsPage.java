package app.eightsix.extension.shared;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentManager.FragmentLifecycleCallbacks;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import java.util.function.Supplier;

@SuppressWarnings("deprecation") // The apps have their own copy of AndroidX, under other names.
public final class SettingsPage {
    private SettingsPage() {
    }

    /** Opens an activity of the original manifest, because a mounted app cannot add one. */
    public static Intent intent(Context context, String action) {
        return new Intent(action).setClassName(context, "com.google.android.gms.common.api.GoogleApiActivity");
    }

    /** Called before the activity is created. Replaces its theme, which is translucent and has no title. */
    public static void setTheme(Activity activity) {
        String action = activity.getIntent().getAction();
        if (action == null || !action.startsWith("app.eightsix.")) return;

        activity.setTheme(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
    }

    /** Returns false if the activity was not opened with the action of the page. */
    public static boolean show(Activity activity, String action, String title, Supplier<Fragment> page) {
        if (!action.equals(activity.getIntent().getAction())) return false;

        activity.setTitle(title);
        int nightMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && nightMode == Configuration.UI_MODE_NIGHT_YES;
        // The theme does not set the color of the icons in the status bar.
        if (!isNight) {
            activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        activity.getFragmentManager().registerFragmentLifecycleCallbacks(new FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentViewCreated(FragmentManager manager, Fragment fragment, View view,
                                              Bundle savedInstanceState) {
                // A dialog of a setting is a fragment too, and has no list.
                if (action.equals(fragment.getTag())) PageCards.show(activity);
            }
        }, false);
        if (activity.getFragmentManager().findFragmentByTag(action) == null) {
            activity.getFragmentManager().beginTransaction()
                    .add(android.R.id.content, page.get(), action)
                    .commit();
        }
        return true;
    }
}
