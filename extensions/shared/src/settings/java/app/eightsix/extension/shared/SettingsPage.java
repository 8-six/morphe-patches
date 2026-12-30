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
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Supplier;

@SuppressWarnings("deprecation") // The apps have their own copy of AndroidX, under other names.
public final class SettingsPage {
    /** The same after a rotation, because Android puts the fragment back into the view with this id. */
    private static final int FRAGMENT = android.R.id.tabcontent;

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
        // Newer versions draw the page behind the action bar, so the page has its own title.
        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    /** Returns false if the activity was not opened with the action of the page. */
    public static boolean show(Activity activity, String action, String title, Supplier<Fragment> page) {
        if (!action.equals(activity.getIntent().getAction())) return false;

        activity.setTitle(title);
        activity.setContentView(frame(activity, title));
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
                    .add(FRAGMENT, page.get(), action)
                    .commit();
        }
        return true;
    }

    private static View frame(Activity activity, String title) {
        LinearLayout frame = new LinearLayout(activity);
        frame.setOrientation(LinearLayout.VERTICAL);
        // Newer versions draw the page behind the bars of the system.
        frame.setFitsSystemWindows(true);

        TextView heading = new TextView(activity, null, 0, android.R.style.TextAppearance_DeviceDefault_Large);
        heading.setText(title);
        heading.setTextSize(32);
        boolean isLow = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        float density = activity.getResources().getDisplayMetrics().density;
        int side = Math.round(28 * density);
        heading.setPadding(side, Math.round((isLow ? 8 : 40) * density), side, Math.round(12 * density));
        heading.setAccessibilityHeading(true);
        frame.addView(heading);

        FrameLayout content = new FrameLayout(activity);
        content.setId(FRAGMENT);
        frame.addView(content, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        return frame;
    }
}
