package app.eightsix.extension.gboard.keyboard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.widget.TextView;

import app.eightsix.extension.gboard.groups.GroupSettings;
import app.eightsix.extension.gboard.groups.SegmentDrawable;

/** A key of a patch, with the shape and the colors of the other keys. */
@SuppressLint("ViewConstructor") // No layout file uses it.
public final class KeyCell extends TextView {
    private final KeyboardColors colors;
    private final SegmentDrawable segment = new SegmentDrawable(null);

    public KeyCell(Context context, KeyboardColors colors, String label) {
        super(context);
        this.colors = colors;
        segment.setFallbackColor(colors.key);
        setBackground(segment);
        setText(label);
        setTextColor(colors.text);
        // A sign is smaller than a letter of the same size.
        setTextSize(label.length() == 1 ? 21 : 15);
        setGravity(Gravity.CENTER);
        setSingleLine();
        setEllipsize(TextUtils.TruncateAt.END);
        setSoundEffectsEnabled(false);
    }

    /** Each edge that is true is the end of a group. */
    public KeyCell setEnds(GroupSettings settings, boolean isLeft, boolean isTop, boolean isRight, boolean isBottom) {
        float half = settings.size(GroupSettings.GAP) / 2;
        float wide = settings.size(GroupSettings.SEPARATOR) / 2;
        float inner = settings.size(GroupSettings.INNER);
        float outer = settings.size(GroupSettings.OUTER);
        float topLeft = isLeft && isTop ? outer : inner;
        float topRight = isRight && isTop ? outer : inner;
        float bottomRight = isRight && isBottom ? outer : inner;
        float bottomLeft = isLeft && isBottom ? outer : inner;
        segment.setShape(isLeft ? wide : half, half, isRight ? wide : half, half, new float[]{
                topLeft, topLeft, topRight, topRight, bottomRight, bottomRight, bottomLeft, bottomLeft});
        return this;
    }

    public void setOn(boolean isOn) {
        segment.setSelectedColor(isOn ? colors.accent : 0);
        setTextColor(isOn ? colors.textOnAccent : colors.text);
    }

    public void vibrate() {
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }
}
