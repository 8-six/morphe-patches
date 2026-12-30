package app.eightsix.extension.gboard.groups;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.preference.DialogPreference;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/** Shows the toolbar with its icons. A button below each pair of buttons separates or joins them. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
final class ToolbarGroupsPreference extends DialogPreference {
    private Set<String> separators = new HashSet<>();
    private GroupSettings settings;

    ToolbarGroupsPreference(Context context) {
        super(context);
        setKey(GroupSettings.SEPARATORS);
        setTitle("Groups of buttons");
        setDialogTitle("Groups of buttons");
        setPositiveButtonText(android.R.string.ok);
        setNegativeButtonText(android.R.string.cancel);
    }

    private String[] buttons() {
        String names = getSharedPreferences().getString(GroupSettings.BUTTONS, "");
        return names.isEmpty() ? new String[0] : names.split("\n");
    }

    private Set<String> saved() {
        return new HashSet<>(getSharedPreferences().getStringSet(GroupSettings.SEPARATORS, Set.of()));
    }

    @Override
    public CharSequence getSummary() {
        int count = buttons().length;
        if (count < 2) return "Open the keyboard one time to see the buttons here";
        Set<String> saved = saved();
        StringBuilder sizes = new StringBuilder();
        int size = 0;
        int groups = 0;
        for (int position = 1; position <= count; position++) {
            size++;
            if (position < count && !saved.contains(String.valueOf(position))) continue;
            sizes.append(groups++ == 0 ? "" : " + ").append(size);
            size = 0;
        }
        return groups == 1 ? "One group of " + count + " buttons" : groups + " groups: " + sizes + " buttons";
    }

    @Override
    protected void onClick() {
        if (buttons().length >= 2) super.onClick();
    }

    @Override
    protected View onCreateDialogView() {
        separators = saved();
        Context context = getContext();
        settings = new GroupSettings(context);
        String[] names = buttons();

        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(20), dp(20), dp(8));

        Toolbar toolbar = new Toolbar(context, names.length);
        page.addView(toolbar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        // With half of a button at each end, each switch is below the line between two buttons.
        LinearLayout switches = new LinearLayout(context);
        switches.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 0.5f));
        for (int position = 1; position < names.length; position++) {
            String key = String.valueOf(position);
            String pair = names[position - 1] + ", " + names[position];
            TextView button = new TextView(context);
            button.setTag(key);
            button.setTextSize(18);
            button.setGravity(Gravity.CENTER);
            button.setOnClickListener(view -> {
                if (!separators.remove(key)) separators.add(key);
                show(button, pair);
                toolbar.invalidate();
            });
            show(button, pair);
            switches.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        switches.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 0.5f));
        page.addView(switches);

        TextView help = new TextView(context);
        help.setText("+ separates two buttons. − joins them.");
        help.setGravity(Gravity.CENTER);
        help.setPadding(0, dp(8), 0, 0);
        page.addView(help);
        return page;
    }

    /** The circle is full where a group ends. */
    private void show(TextView button, String pair) {
        boolean isSeparated = separators.contains((String) button.getTag());
        int accent = CardColor.attribute(getContext(), android.R.attr.colorAccent);
        GradientDrawable circle = new GradientDrawable();
        circle.setCornerRadius(dp(14));
        if (isSeparated) circle.setColor(accent);
        else circle.setStroke(dp(1), accent);
        int highlight = CardColor.attribute(getContext(), android.R.attr.colorControlHighlight);
        button.setText(isSeparated ? "−" : "+");
        button.setTextColor(isSeparated
                ? CardColor.attribute(getContext(), android.R.attr.colorBackground)
                : accent);
        button.setBackground(new InsetDrawable(
                new RippleDrawable(ColorStateList.valueOf(highlight), circle, null), dp(3), dp(10), dp(3), dp(10)));
        button.setPadding(0, 0, 0, 0);
        button.setContentDescription((isSeparated ? "Join: " : "Separate: ") + pair);
    }

    @Override
    protected void onPrepareDialogBuilder(AlertDialog.Builder builder) {
        builder.setNeutralButton("Reset", null);
    }

    @Override
    protected void showDialog(Bundle state) {
        super.showDialog(state);
        AlertDialog dialog = (AlertDialog) getDialog();
        // The listener of the builder would close the dialog.
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(button -> {
            for (String key : new HashSet<>(separators)) {
                View view = dialog.getWindow().getDecorView().findViewWithTag(key);
                if (view == null) separators.remove(key);
                else view.performClick();
            }
        });
    }

    @Override
    protected void onDialogClosed(boolean isAccepted) {
        if (!isAccepted) return;
        getSharedPreferences().edit().putStringSet(GroupSettings.SEPARATORS, separators).apply();
        notifyChanged();
    }

    private int dp(int size) {
        return Math.round(size * getContext().getResources().getDisplayMetrics().density);
    }

    private final class Toolbar extends View {
        private final SegmentPainter painter;
        private final Paint iconPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final RectF area = new RectF();
        private final Bitmap[] icons;
        private final int count;

        Toolbar(Context context, int count) {
            super(context);
            this.count = count;
            painter = new SegmentPainter(context);
            icons = settings.icons(count);
            iconPaint.setColorFilter(new PorterDuffColorFilter(
                    CardColor.attribute(context, android.R.attr.textColorPrimary), PorterDuff.Mode.SRC_IN));
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        private boolean isEnd(int position) {
            return position == 0 || position == count || separators.contains(String.valueOf(position));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float width = (float) getWidth() / count;
            float gap = settings.size(GroupSettings.GAP);
            float half = Math.max(0, settings.size(GroupSettings.SEPARATOR) - gap) / 2;
            float icon = Math.min(dp(22), width - dp(10));
            for (int i = 0; i < count; i++) {
                boolean isStart = isEnd(i);
                boolean isEnd = isEnd(i + 1);
                float left = i * width + (isStart && i > 0 ? half : 0);
                float right = (i + 1) * width - (isEnd && i < count - 1 ? half : 0);
                painter.draw(canvas, left, 0, right, getHeight(), gap, settings.size(GroupSettings.INNER),
                        settings.size(GroupSettings.OUTER), isStart, isEnd, isEnd, isStart);
                if (icons[i] == null) continue;
                float x = (left + right - icon) / 2;
                float y = (getHeight() - icon) / 2;
                area.set(x, y, x + icon, y + icon);
                canvas.drawBitmap(icons[i], null, area, iconPaint);
            }
        }
    }
}
