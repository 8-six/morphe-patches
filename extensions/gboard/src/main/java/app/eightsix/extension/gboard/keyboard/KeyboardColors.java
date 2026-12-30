package app.eightsix.extension.gboard.keyboard;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** The colors of the theme, which Gboard calculates, so the keys tell them. */
public final class KeyboardColors {
    final int key;
    final int text;
    final int accent;
    final int textOnAccent;

    private KeyboardColors(int key, int text, int accent) {
        this.text = text;
        // Some themes have keys without a background.
        this.key = Color.alpha(key) == 0 ? withAlpha(text, 32) : key;
        boolean hasAccent = Color.alpha(accent) != 0 && accent != key;
        this.accent = hasAccent ? accent : text;
        textOnAccent = Color.luminance(this.accent) > 0.4f ? Color.BLACK : Color.WHITE;
    }

    /** Returns null if the keyboard shows no letters or numbers. */
    public static KeyboardColors of(KeyboardViews views) {
        View keys = views.find("input_area");
        TextView label = keys == null ? null : letter(keys, null);
        if (label == null) return null;

        int key = 0;
        // The background is on the label or on one of the views around it.
        for (View view = label; Color.alpha(key) == 0 && view != keys; view = (View) view.getParent()) {
            key = colorInCenter(view);
        }
        View enter = views.find("key_pos_ime_action");
        return new KeyboardColors(key, label.getCurrentTextColor(), enter == null ? 0 : colorInCenter(enter));
    }

    static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    /**
     * Finds the largest letter, because the number in the corner of a key has a different color. Gboard draws
     * the letter without the text of the view, so the text can be empty.
     */
    private static TextView letter(View view, TextView largest) {
        if (view.getVisibility() != View.VISIBLE) return largest;
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            boolean isLarger = largest == null || text.getTextSize() > largest.getTextSize();
            return isLarger ? text : largest;
        }
        if (!(view instanceof ViewGroup)) return largest;
        ViewGroup parent = (ViewGroup) view;
        for (int i = 0; i < parent.getChildCount(); i++) largest = letter(parent.getChildAt(i), largest);
        return largest;
    }

    private static int colorInCenter(View view) {
        Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(pixel);
        canvas.translate(-view.getWidth() / 2f, -view.getHeight() / 2f);
        drawBackgrounds(view, canvas);
        return pixel.getPixel(0, 0);
    }

    private static void drawBackgrounds(View view, Canvas canvas) {
        if (view.getBackground() != null) view.getBackground().draw(canvas);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) view;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            canvas.save();
            canvas.translate(child.getLeft(), child.getTop());
            drawBackgrounds(child, canvas);
            canvas.restore();
        }
    }
}
