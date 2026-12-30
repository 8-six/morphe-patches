package app.eightsix.extension.dialer.groups;

import android.graphics.Outline;
import android.graphics.Path;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;

/** Connects the 12 keys. Only the corners of the complete keypad are fully round. */
@SuppressWarnings("unused")
public final class ConnectedKeypad extends ViewOutlineProvider {
    private static final int LAST_COLUMN = 2;
    private static final int LAST_ROW = 3;

    private final ViewOutlineProvider original;
    private final GroupSettings settings;
    private final float density;

    private ConnectedKeypad(View key, ViewOutlineProvider original) {
        this.original = original;
        settings = new GroupSettings(key.getContext());
        density = key.getResources().getDisplayMetrics().density;
    }

    /** Called when a key is created, with the object that makes its shape. */
    public static ViewOutlineProvider shape(View key, ViewOutlineProvider original) {
        return isOn(key) ? new ConnectedKeypad(key, original) : original;
    }

    /** Called with the space between the keys, in pixels. */
    public static float gap(View keypad, float original) {
        if (!isOn(keypad)) return original;
        return new GroupSettings(keypad.getContext()).size(GroupSettings.GAP)
                * keypad.getResources().getDisplayMetrics().density;
    }

    private static boolean isOn(View view) {
        // Older versions cannot cut a view with corners of different sizes.
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && new GroupSettings(view.getContext()).isOn(GroupSettings.KEYPAD);
    }

    @Override
    public void getOutline(View key, Outline outline) {
        original.getOutline(key, outline);
        float largest = Math.min(key.getWidth(), key.getHeight()) / 2f;
        if (largest == 0) return;

        // Phone changes the radius to a half while a finger is on the key.
        float pressed = 2 * (1 - outline.getRadius() / largest);
        float outer = Math.min(settings.size(GroupSettings.OUTER) * density, largest);
        float inner = Math.min(settings.size(GroupSettings.INNER) * density, largest);
        inner += (outer - inner) * pressed;

        int column = keysBefore(key);
        int row = keysBefore((View) key.getParent());
        boolean isTop = row == 0;
        boolean isBottom = row == LAST_ROW;
        float topLeft = isTop && column == 0 ? outer : inner;
        float topRight = isTop && column == LAST_COLUMN ? outer : inner;
        float bottomRight = isBottom && column == LAST_COLUMN ? outer : inner;
        float bottomLeft = isBottom && column == 0 ? outer : inner;

        Path path = new Path();
        path.addRoundRect(0, 0, key.getWidth(), key.getHeight(), new float[]{topLeft, topLeft, topRight, topRight,
                bottomRight, bottomRight, bottomLeft, bottomLeft}, Path.Direction.CW);
        outline.setPath(path);
    }

    /** Counts the siblings of the same type, because there are spaces between the keys and between the rows. */
    private static int keysBefore(View view) {
        ViewGroup parent = (ViewGroup) view.getParent();
        int count = 0;
        for (int i = 0; parent.getChildAt(i) != view; i++) {
            if (parent.getChildAt(i).getClass() == view.getClass()) count++;
        }
        return count;
    }
}
