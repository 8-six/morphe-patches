package app.eightsix.extension.gboard.groups;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The values that the user selects on the page of the patches. */
final class GroupSettings {
    static final String FILE = "eightsix_groups";
    static final String FILL = "fill";
    static final String BY_COLOR = "by_color";
    static final String SEPARATORS = "separators";
    static final String SEPARATOR = "separator";
    static final String GAP = "gap";
    static final String INNER = "inner";
    static final String OUTER = "outer";

    /** The names of the buttons in the toolbar, for the list of separators. */
    static final String BUTTONS = "buttons";

    private final SharedPreferences preferences;
    private final float density;
    /** The keyboard reads the values for each frame, and most of them are text in the preferences. */
    private final Map<String, Boolean> switches = new HashMap<>();
    private final Map<String, Float> sizes = new HashMap<>();
    private int changes;
    /** Android does not keep the listener. */
    private final OnSharedPreferenceChangeListener listener = (preferences, key) -> {
        switches.clear();
        sizes.clear();
        changes++;
    };

    GroupSettings(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        density = context.getResources().getDisplayMetrics().density;
        preferences.registerOnSharedPreferenceChangeListener(listener);
    }

    /** Returns a different number after each change. */
    int changes() {
        return changes;
    }

    static int defaultSize(String key) {
        switch (key) {
            case SEPARATOR:
                return 8;
            case GAP:
                return 2;
            case INNER:
                return 6;
            default:
                return 20;
        }
    }

    boolean isOn(Part part) {
        return isOn(part.key);
    }

    boolean isOn(String key) {
        return switches.computeIfAbsent(key, name -> preferences.getBoolean(name, true));
    }

    /** Returns the size in pixels. */
    float size(String key) {
        return sizes.computeIfAbsent(key, name ->
                Integer.parseInt(preferences.getString(name, String.valueOf(defaultSize(name)))) * density);
    }

    /** Tells if there is a separator after the button at this position, which starts at 1. */
    boolean isSeparated(int position) {
        return preferences.getStringSet(SEPARATORS, Set.of()).contains(String.valueOf(position));
    }

    int buttonCount() {
        return preferences.getString(BUTTONS, "").split("\n").length;
    }

    void saveButtons(List<String> names) {
        String buttons = String.join("\n", names);
        if (!buttons.equals(preferences.getString(BUTTONS, ""))) {
            preferences.edit().putString(BUTTONS, buttons).apply();
        }
    }
}
