package app.eightsix.extension.gboard.backup;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** The settings of Gboard as JSON, with the type of each value. */
final class SavedPreferences {
    /** Gboard also saves what it did and what it knows about the phone, which is not true on a different one. */
    private static final Pattern NOT_A_SETTING = Pattern.compile("app_.*|periodic_.*|latest_.*|mdd_.*"
            + "|current_(device|oem)_.*|system_subtypes_.*|data_file_manager_.*|normal_mode_.*_portrait"
            + "|normal_mode_.*_landscape|pref_key_(last|latest|first)_.*|.*_(time|times|timestamp|migrated)"
            + "|.*_last_shown.*|.*_version.*");

    private SavedPreferences() {
    }

    static JSONObject read(SharedPreferences preferences) throws JSONException {
        JSONObject saved = new JSONObject();
        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            if (NOT_A_SETTING.matcher(entry.getKey()).matches()) continue;
            Object value = entry.getValue();
            boolean isSet = value instanceof Set;
            saved.put(entry.getKey(), new JSONObject()
                    .put("type", isSet ? "Set" : value.getClass().getSimpleName())
                    // JSON has no exact form of a Float.
                    .put("value", isSet ? new JSONArray((Set<?>) value) : value.toString()));
        }
        return saved;
    }

    /** A setting that is not in the backup gets its first value again. */
    static void write(JSONObject saved, SharedPreferences preferences) throws JSONException {
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : preferences.getAll().keySet()) {
            if (!NOT_A_SETTING.matcher(key).matches()) editor.remove(key);
        }
        for (Iterator<String> keys = saved.keys(); keys.hasNext(); ) {
            String key = keys.next();
            if (!NOT_A_SETTING.matcher(key).matches()) put(editor, key, saved.getJSONObject(key));
        }
        editor.commit();
    }

    private static void put(SharedPreferences.Editor editor, String key, JSONObject saved) throws JSONException {
        String value = saved.getString("value");
        switch (saved.getString("type")) {
            case "Boolean":
                editor.putBoolean(key, Boolean.parseBoolean(value));
                break;
            case "Integer":
                editor.putInt(key, Integer.parseInt(value));
                break;
            case "Long":
                editor.putLong(key, Long.parseLong(value));
                break;
            case "Float":
                editor.putFloat(key, Float.parseFloat(value));
                break;
            case "Set":
                Set<String> values = new HashSet<>();
                JSONArray array = saved.getJSONArray("value");
                for (int i = 0; i < array.length(); i++) values.add(array.getString(i));
                editor.putStringSet(key, values);
                break;
            default:
                editor.putString(key, value);
        }
    }
}
