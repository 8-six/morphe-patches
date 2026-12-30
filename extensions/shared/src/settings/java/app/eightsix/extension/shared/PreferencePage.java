package app.eightsix.extension.shared;

import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.SwitchPreference;

/** A page of settings that is made in code. */
@SuppressWarnings("deprecation") // The apps have their own copy of AndroidX, under other names.
public abstract class PreferencePage extends PreferenceFragment {
    private final String file;

    /** The page saves its values in the preferences with this name. */
    protected PreferencePage(String file) {
        this.file = file;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getPreferenceManager().setSharedPreferencesName(file);
        setPreferenceScreen(getPreferenceManager().createPreferenceScreen(getActivity()));
        addSettings();
    }

    protected abstract void addSettings();

    /** Returns the size in dp that applies until the user selects one. */
    protected abstract int defaultSize(String key);

    protected final PreferenceCategory category(String title) {
        PreferenceCategory category = new PreferenceCategory(getActivity());
        category.setTitle(title);
        getPreferenceScreen().addPreference(category);
        return category;
    }

    /** Adds a switch that is on at first. */
    protected final void toggle(PreferenceCategory category, String key, String title, String summary) {
        SwitchPreference preference = new SwitchPreference(getActivity());
        preference.setKey(key);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setDefaultValue(true);
        category.addPreference(preference);
    }

    /** Adds a list of sizes in dp. */
    protected final void sizes(PreferenceCategory category, String key, String title, String... values) {
        ListPreference preference = new ListPreference(getActivity());
        String[] labels = new String[values.length];
        for (int i = 0; i < values.length; i++) labels[i] = values[i] + " dp";
        preference.setKey(key);
        preference.setTitle(title);
        preference.setDialogTitle(title);
        preference.setEntries(labels);
        preference.setEntryValues(values);
        preference.setDefaultValue(String.valueOf(defaultSize(key)));
        preference.setSummary("%s");
        category.addPreference(preference);
    }
}
