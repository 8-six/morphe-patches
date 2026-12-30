package app.eightsix.extension.dialer.groups;

import android.content.Context;
import android.content.SharedPreferences;

/** The values that the user selects on {@link GroupsPage}. */
final class GroupSettings {
    static final String FILE = "eightsix_groups";
    static final String KEYPAD = "keypad";
    static final String FILTERS = "filters";
    static final String GAP = "gap";
    static final String INNER = "inner";
    static final String OUTER = "outer";

    private final SharedPreferences preferences;

    GroupSettings(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static int defaultSize(String key) {
        switch (key) {
            case GAP:
                return 2;
            case INNER:
                return 8;
            default:
                return 28;
        }
    }

    boolean isOn(String part) {
        return preferences.getBoolean(part, true);
    }

    /** Returns the size in dp. */
    int size(String key) {
        return Integer.parseInt(preferences.getString(key, String.valueOf(defaultSize(key))));
    }
}
