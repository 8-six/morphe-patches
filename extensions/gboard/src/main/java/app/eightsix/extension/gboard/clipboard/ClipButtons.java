package app.eightsix.extension.gboard.clipboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.eightsix.extension.gboard.groups.GroupSettings;

import java.lang.ref.WeakReference;
import java.util.List;

/** Adds a button to a clip for each link, email address and number in its text. */
@SuppressWarnings("unused")
public final class ClipButtons {
    public static final String SWITCH = "clip_buttons";

    private static final String TAG = "eightsix_clip_buttons";

    private static WeakReference<InputMethodService> service = new WeakReference<>(null);

    private ClipButtons() {
    }

    /** Called when Gboard shows its window. */
    public static void attach(InputMethodService inputMethodService) {
        service = new WeakReference<>(inputMethodService);
    }

    /** Called when the list puts a clip into a card, which can have the buttons of a different clip. */
    public static void bind(View card) {
        View old = card.findViewWithTag(TAG);
        if (old != null) ((ViewGroup) old.getParent()).removeView(old);

        Context context = card.getContext();
        if (!context.getSharedPreferences(GroupSettings.FILE, Context.MODE_PRIVATE).getBoolean(SWITCH, true)) return;
        TextView text = text(card);
        if (text == null || !(text.getParent() instanceof LinearLayout)) return;
        List<ClipPart> parts = ClipPart.find(text.getText().toString());
        if (parts.isEmpty()) return;

        LinearLayout buttons = new LinearLayout(context);
        buttons.setTag(TAG);
        buttons.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < parts.size(); i++) {
            buttons.addView(button(context, text.getCurrentTextColor(), parts.get(i).text, i == 0,
                    i == parts.size() - 1));
        }
        ((LinearLayout) text.getParent()).addView(buttons, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static TextView text(View view) {
        if (view.getVisibility() != View.VISIBLE || view instanceof CheckBox) return null;
        if (view instanceof TextView) return (TextView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup parent = (ViewGroup) view;
        for (int i = 0; i < parent.getChildCount(); i++) {
            TextView text = text(parent.getChildAt(i));
            if (text != null) return text;
        }
        return null;
    }

    private static View button(Context context, int color, String part, boolean isFirst, boolean isLast) {
        float density = context.getResources().getDisplayMetrics().density;
        float top = (isFirst ? 14 : 4) * density;
        float bottom = (isLast ? 14 : 4) * density;
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.argb(36, Color.red(color), Color.green(color), Color.blue(color)));
        shape.setCornerRadii(new float[]{top, top, top, top, bottom, bottom, bottom, bottom});

        TextView button = new TextView(context);
        button.setText(part);
        button.setTextColor(color);
        button.setTextSize(13);
        button.setSingleLine();
        button.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(Math.round(36 * density));
        int side = Math.round(10 * density);
        button.setPadding(side, 0, side, 0);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(shape.getColor().getDefaultColor()), shape, null));
        button.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            write(part);
        });
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        layout.topMargin = Math.round((isFirst ? 8 : 2) * density);
        button.setLayoutParams(layout);
        return button;
    }

    private static void write(String text) {
        InputMethodService inputMethodService = service.get();
        InputConnection connection = inputMethodService == null ? null : inputMethodService.getCurrentInputConnection();
        if (connection != null) connection.commitText(text, 1);
    }
}
