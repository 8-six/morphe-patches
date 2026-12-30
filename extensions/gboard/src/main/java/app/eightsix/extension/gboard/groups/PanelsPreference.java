package app.eightsix.extension.gboard.groups;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.DialogPreference;

import java.util.ArrayList;
import java.util.List;

/** Selects the parts, other than the keys and the toolbar, that show connected groups. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
final class PanelsPreference extends DialogPreference {
    private static final Part[] PANELS = {
            Part.MENU, Part.CLIPBOARD, Part.CLIPBOARD_BAR, Part.EMOJIS, Part.EMOJI_CATEGORIES, Part.EMOJI_TABS,
    };

    private final boolean[] isOn = new boolean[PANELS.length];

    PanelsPreference(Context context) {
        super(context);
        setKey("panels");
        setPersistent(false);
        setTitle("Panels with connected groups");
        setDialogTitle("Panels with connected groups");
        setPositiveButtonText(android.R.string.ok);
        setNegativeButtonText(android.R.string.cancel);
    }

    private boolean isOn(Part part) {
        return getSharedPreferences().getBoolean(part.key, true);
    }

    @Override
    public CharSequence getSummary() {
        List<String> names = new ArrayList<>();
        for (Part panel : PANELS) if (isOn(panel)) names.add(panel.title);
        if (names.size() == PANELS.length) return "All: menu, clipboard and emojis";
        return names.isEmpty() ? "None" : String.join(", ", names);
    }

    @Override
    protected void onPrepareDialogBuilder(AlertDialog.Builder builder) {
        String[] titles = new String[PANELS.length];
        for (int i = 0; i < PANELS.length; i++) {
            titles[i] = PANELS[i].title;
            isOn[i] = isOn(PANELS[i]);
        }
        builder.setMultiChoiceItems(titles, isOn, (dialog, position, isChecked) -> isOn[position] = isChecked);
    }

    @Override
    protected void onDialogClosed(boolean isAccepted) {
        if (!isAccepted) return;
        SharedPreferences.Editor editor = getSharedPreferences().edit();
        for (int i = 0; i < PANELS.length; i++) editor.putBoolean(PANELS[i].key, isOn[i]);
        editor.apply();
        notifyChanged();
    }
}
