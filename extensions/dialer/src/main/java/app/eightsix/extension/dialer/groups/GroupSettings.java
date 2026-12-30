package app.eightsix.extension.dialer.groups;

import android.content.Context;
import android.content.SharedPreferences;

import app.eightsix.extension.dialer.settings.PatchSettingsPage;

import java.util.Map;

/** The values that the user selects on {@link PatchSettingsPage}. */
final class GroupSettings {
    /** Version 1.2.0 had one page and one file for the groups. */
    private static final String OLD_FILE = "eightsix_groups";

    static final String KEYPAD = "keypad";
    static final String FILTERS = "filters";
    static final String GAP = "gap";
    static final String INNER = "inner";
    static final String OUTER = "outer";

    private final SharedPreferences preferences;

    GroupSettings(Context context) {
        moveOldFile(context);
        preferences = context.getSharedPreferences(PatchSettingsPage.FILE, Context.MODE_PRIVATE);
    }

    static void moveOldFile(Context context) {
        SharedPreferences old = context.getSharedPreferences(OLD_FILE, Context.MODE_PRIVATE);
        if (old.getAll().isEmpty()) return;

        SharedPreferences.Editor editor = context.getSharedPreferences(PatchSettingsPage.FILE, Context.MODE_PRIVATE)
                .edit();
        for (Map.Entry<String, ?> value : old.getAll().entrySet()) {
            if (value.getValue() instanceof Boolean) editor.putBoolean(value.getKey(), (Boolean) value.getValue());
            else editor.putString(value.getKey(), (String) value.getValue());
        }
        editor.commit();
        old.edit().clear().apply();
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
