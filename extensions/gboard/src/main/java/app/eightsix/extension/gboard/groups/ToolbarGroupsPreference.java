package app.eightsix.extension.gboard.groups;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.preference.DialogPreference;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/** Shows the buttons of the toolbar as the groups that they make. A tap divides or joins them after a button. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
final class ToolbarGroupsPreference extends DialogPreference {
    private Set<String> separators = new HashSet<>();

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
        int side = dp(24);

        TextView help = new TextView(context);
        help.setText("Tap a button to divide the toolbar after it. Tap it again to join the groups.");
        help.setPadding(0, 0, 0, dp(16));

        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(side, dp(8), side, dp(8));
        rows.addView(help);
        String[] names = buttons();
        for (int i = 0; i < names.length; i++) {
            String position = String.valueOf(i + 1);
            TextView row = new TextView(context, null, 0, android.R.style.TextAppearance_DeviceDefault_Medium);
            row.setText(names[i]);
            row.setTextSize(16);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight(dp(52));
            row.setPadding(dp(16), dp(8), dp(16), dp(8));
            // Nothing follows the last button.
            if (i < names.length - 1) {
                row.setOnClickListener(view -> {
                    if (!separators.remove(position)) separators.add(position);
                    shape(rows);
                });
            }
            rows.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        shape(rows);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(rows);
        return scroll;
    }

    /** The first child is the help. */
    private void shape(LinearLayout rows) {
        int color = CardColor.get(getContext());
        ColorStateList pressed = ColorStateList.valueOf(
                CardColor.attribute(getContext(), android.R.attr.colorControlHighlight));
        int count = rows.getChildCount() - 1;
        for (int position = 1; position <= count; position++) {
            boolean isFirst = position == 1 || separators.contains(String.valueOf(position - 1));
            boolean isLast = position == count || separators.contains(String.valueOf(position));
            float top = dp(isFirst ? 20 : 4);
            float bottom = dp(isLast ? 20 : 4);
            GradientDrawable card = new GradientDrawable();
            card.setColor(color);
            card.setCornerRadii(new float[]{top, top, top, top, bottom, bottom, bottom, bottom});

            View row = rows.getChildAt(position);
            row.setBackground(new RippleDrawable(pressed, card, null));
            LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) row.getLayoutParams();
            layout.bottomMargin = dp(position == count ? 0 : isLast ? 16 : 2);
            row.setLayoutParams(layout);
            if (position < count && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                row.setStateDescription(isLast ? "A group ends here" : "Joined to the next button");
            }
        }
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
}
