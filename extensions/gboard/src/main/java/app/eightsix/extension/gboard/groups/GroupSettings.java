package app.eightsix.extension.gboard.groups;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The values that the user selects on the page of the patches. */
public final class GroupSettings {
    public static final String FILE = "eightsix_groups";
    static final String FILL = "fill";
    static final String BY_COLOR = "by_color";
    static final String SEPARATORS = "separators";
    public static final String SEPARATOR = "separator";
    public static final String GAP = "gap";
    public static final String INNER = "inner";
    public static final String OUTER = "outer";

    /** The names of the buttons in the toolbar. */
    static final String BUTTONS = "buttons";
    private static final String ICONS = "icons";
    private static final int ICON_PIXELS = 72;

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

    public GroupSettings(Context context) {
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
    public float size(String key) {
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

    /** Saves the names and the icons for the settings, which can be open while the keyboard is not. */
    void saveButtons(List<String> names, List<View> views) {
        String buttons = String.join("\n", names);
        String savedIcons = preferences.getString(ICONS, "");
        // An icon can be missing until Gboard loads it.
        boolean hasIcons = !savedIcons.isEmpty() && !List.of(savedIcons.split("\n", -1)).contains("");
        if (hasIcons && buttons.equals(preferences.getString(BUTTONS, ""))) return;

        List<String> encoded = new ArrayList<>();
        for (View view : views) encoded.add(encodedIcon(view));
        String icons = String.join("\n", encoded);
        // A change draws the keyboard again, which calls this method again.
        if (icons.equals(savedIcons) && buttons.equals(preferences.getString(BUTTONS, ""))) return;
        preferences.edit().putString(BUTTONS, buttons).putString(ICONS, icons).apply();
    }

    private static String encodedIcon(View button) {
        Drawable icon = icon(button);
        if (icon == null) return "";
        Bitmap bitmap = Bitmap.createBitmap(ICON_PIXELS, ICON_PIXELS, Bitmap.Config.ARGB_8888);
        Rect bounds = icon.copyBounds();
        icon.setBounds(0, 0, ICON_PIXELS, ICON_PIXELS);
        icon.draw(new Canvas(bitmap));
        icon.setBounds(bounds);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, png);
        return Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP);
    }

    private static Drawable icon(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof ImageView) return ((ImageView) view).getDrawable();
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup parent = (ViewGroup) view;
        for (int i = 0; i < parent.getChildCount(); i++) {
            Drawable icon = icon(parent.getChildAt(i));
            if (icon != null) return icon;
        }
        return null;
    }

    /** Returns null in the place of an icon that is not known. */
    Bitmap[] icons(int count) {
        Bitmap[] icons = new Bitmap[count];
        String[] encoded = preferences.getString(ICONS, "").split("\n", -1);
        if (encoded.length != count) return icons;
        for (int i = 0; i < count; i++) {
            byte[] png = Base64.decode(encoded[i], Base64.NO_WRAP);
            icons[i] = BitmapFactory.decodeByteArray(png, 0, png.length);
        }
        return icons;
    }
}
