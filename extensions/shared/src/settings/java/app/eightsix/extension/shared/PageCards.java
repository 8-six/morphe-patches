package app.eightsix.extension.shared;

import android.R;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsetsController;
import android.widget.ListView;

/** Shows each category of a page as a group of connected cards, as in the settings of Phone. */
@SuppressWarnings("deprecation") // The apps have their own copy of AndroidX, under other names.
final class PageCards {
    private static final int GAP_DP = 2;
    private static final int MARGIN_DP = 12;
    private static final int INNER_DP = 4;
    private static final int OUTER_DP = 20;

    private final ListView list;
    private final float density;
    private final int cardColor;
    private final int pressedColor;

    private PageCards(Activity activity, ListView list, boolean isNight) {
        this.list = list;
        density = activity.getResources().getDisplayMetrics().density;
        cardColor = activity.getColor(isNight ? R.color.system_neutral1_800 : R.color.system_neutral1_10);
        pressedColor = activity.getColor(isNight ? R.color.system_neutral1_600 : R.color.system_neutral1_200);
    }

    static void show(Activity activity) {
        ListView list = activity.findViewById(R.id.list);
        // Older versions do not have the colors of the wallpaper.
        if (list == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;

        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = mode == Configuration.UI_MODE_NIGHT_YES;
        int page = activity.getColor(isNight ? R.color.system_neutral1_900 : R.color.system_neutral1_50);
        activity.getWindow().setBackgroundDrawable(new ColorDrawable(page));
        activity.getWindow().setStatusBarColor(page);
        activity.getWindow().setNavigationBarColor(page);
        int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        activity.getWindow().getInsetsController().setSystemBarsAppearance(isNight ? 0 : light, light);
        if (activity.getActionBar() != null) {
            activity.getActionBar().setBackgroundDrawable(new ColorDrawable(page));
            activity.getActionBar().setElevation(0);
        }
        new PageCards(activity, list, isNight).connect();
    }

    private void connect() {
        list.setDivider(null);
        list.setDividerHeight(dp(GAP_DP));
        list.setSelector(new ColorDrawable(0));
        list.setClipToPadding(false);
        ((ViewGroup.MarginLayoutParams) list.getLayoutParams()).setMargins(dp(MARGIN_DP), 0, dp(MARGIN_DP), 0);
        // The list uses the same view for different positions.
        list.getViewTreeObserver().addOnPreDrawListener(() -> {
            for (int i = 0; i < list.getChildCount(); i++) {
                shape(list.getChildAt(i), list.getFirstVisiblePosition() + i);
            }
            return true;
        });
    }

    private void shape(View row, int position) {
        if (!isCard(position)) {
            row.setBackground(null);
            row.setTag(null);
            return;
        }
        int edges = (isCard(position - 1) ? 0 : 1) | (isCard(position + 1) ? 0 : 2);
        if (Integer.valueOf(edges).equals(row.getTag())) return;

        float top = dp((edges & 1) == 0 ? INNER_DP : OUTER_DP);
        float bottom = dp((edges & 2) == 0 ? INNER_DP : OUTER_DP);
        GradientDrawable card = new GradientDrawable();
        card.setColor(cardColor);
        card.setCornerRadii(new float[]{top, top, top, top, bottom, bottom, bottom, bottom});
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(pressedColor), card, null));
        row.setTag(edges);
    }

    /** The titles of the categories are not cards. */
    private boolean isCard(int position) {
        return position >= 0 && position < list.getCount()
                && list.getItemAtPosition(position) instanceof Preference
                && !(list.getItemAtPosition(position) instanceof PreferenceCategory);
    }

    private int dp(int size) {
        return Math.round(size * density);
    }
}
