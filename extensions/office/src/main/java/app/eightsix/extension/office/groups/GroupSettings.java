package app.eightsix.extension.office.groups;

import android.content.Context;
import android.content.SharedPreferences;

/** The values that the user selects on {@link GroupsPage}. */
final class GroupSettings {
    static final String FILE = "eightsix_groups";
    static final String FORMAT_BAR = "format_bar";
    static final String GAP = "gap";
    static final String INNER = "inner";
    static final String OUTER = "outer";

    private final SharedPreferences preferences;
    private final float density;

    GroupSettings(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        density = context.getResources().getDisplayMetrics().density;
    }

    static int defaultSize(String key) {
        switch (key) {
            case GAP:
                return 2;
            case INNER:
                return 6;
            default:
                return 20;
        }
    }

    boolean isOn(String part) {
        return preferences.getBoolean(part, true);
    }

    /** Returns the size in pixels. */
    float size(String key) {
        return Integer.parseInt(preferences.getString(key, String.valueOf(defaultSize(key)))) * density;
    }
}
