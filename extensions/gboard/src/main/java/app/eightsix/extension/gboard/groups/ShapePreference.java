package app.eightsix.extension.gboard.groups;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.preference.DialogPreference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/** Changes the sizes of the groups, and shows the result before the user saves it. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
final class ShapePreference extends DialogPreference {
    private static final String[] KEYS = {
            GroupSettings.GAP, GroupSettings.INNER, GroupSettings.OUTER, GroupSettings.SEPARATOR,
    };
    private static final String[] TITLES = {
            "Space in a group", "Inner corners", "Outer corners", "Space between groups of buttons",
    };
    private static final int[] MINIMUMS = {0, 0, 0, 4};
    private static final int[] MAXIMUMS = {8, 16, 28, 24};

    private final int[] sizes = new int[KEYS.length];

    ShapePreference(Context context) {
        super(context);
        setKey("shape");
        setPersistent(false);
        setTitle("Spaces and corners");
        setDialogTitle("Spaces and corners");
        setPositiveButtonText(android.R.string.ok);
        setNegativeButtonText(android.R.string.cancel);
    }

    private int saved(int index) {
        String standard = String.valueOf(GroupSettings.defaultSize(KEYS[index]));
        return Integer.parseInt(getSharedPreferences().getString(KEYS[index], standard));
    }

    @Override
    public CharSequence getSummary() {
        return "Space " + saved(0) + " dp, corners " + saved(1) + " and " + saved(2) + " dp";
    }

    @Override
    protected View onCreateDialogView() {
        Context context = getContext();
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(24), dp(16), dp(24), dp(8));

        Preview preview = new Preview(context);
        rows.addView(preview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(136)));
        for (int i = 0; i < KEYS.length; i++) {
            int index = i;
            sizes[index] = saved(index);
            TextView title = new TextView(context);
            title.setText(label(index));
            title.setPadding(0, dp(16), 0, dp(4));

            SeekBar slider = new SeekBar(context);
            slider.setTag(KEYS[index]);
            slider.setMin(MINIMUMS[index]);
            slider.setMax(MAXIMUMS[index]);
            slider.setProgress(sizes[index]);
            slider.setContentDescription(TITLES[index]);
            slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int progress, boolean isFromUser) {
                    sizes[index] = progress;
                    title.setText(label(index));
                    preview.invalidate();
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar bar) {
                }
            });
            rows.addView(title);
            rows.addView(slider);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(rows);
        return scroll;
    }

    private String label(int index) {
        return TITLES[index] + ": " + sizes[index] + " dp";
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
            for (String key : KEYS) {
                SeekBar slider = dialog.getWindow().getDecorView().findViewWithTag(key);
                slider.setProgress(GroupSettings.defaultSize(key));
            }
        });
    }

    @Override
    protected void onDialogClosed(boolean isAccepted) {
        if (!isAccepted) return;
        SharedPreferences.Editor editor = getSharedPreferences().edit();
        for (int i = 0; i < KEYS.length; i++) editor.putString(KEYS[i], String.valueOf(sizes[i]));
        editor.apply();
        notifyChanged();
    }

    private int dp(int size) {
        return Math.round(size * getContext().getResources().getDisplayMetrics().density);
    }

    /** Draws a toolbar with three groups, and two rows of keys. */
    private final class Preview extends View {
        private static final int KEYS_IN_ROW = 6;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Preview(Context context) {
            super(context);
            paint.setColor(CardColor.get(context));
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float width = (float) getWidth() / KEYS_IN_ROW;
            float bar = dp(40);
            float half = (float) dp(Math.max(0, sizes[3] - sizes[0])) / 2;
            for (int i = 0; i < KEYS_IN_ROW; i++) {
                boolean isStart = i <= 1 || i == KEYS_IN_ROW - 1;
                boolean isEnd = i == 0 || i >= KEYS_IN_ROW - 2;
                draw(canvas, i * width + (i > 0 && isStart ? half : 0), 0,
                        (i + 1) * width - (i < KEYS_IN_ROW - 1 && isEnd ? half : 0), bar,
                        isStart, isEnd, isEnd, isStart);
            }
            float top = bar + dp(8);
            float height = (getHeight() - top) / 2;
            for (int row = 0; row < 2; row++) {
                for (int i = 0; i < KEYS_IN_ROW; i++) {
                    boolean isLeft = i == 0;
                    boolean isRight = i == KEYS_IN_ROW - 1;
                    draw(canvas, i * width, top + row * height, (i + 1) * width, top + (row + 1) * height,
                            isLeft && row == 0, isRight && row == 0, isRight && row == 1, isLeft && row == 1);
                }
            }
        }

        /** The corners go clockwise from the top left. */
        private void draw(Canvas canvas, float left, float top, float right, float bottom, boolean... areOuter) {
            float gap = (float) dp(sizes[0]) / 2;
            float[] corners = new float[8];
            for (int i = 0; i < 8; i++) corners[i] = dp(areOuter[i / 2] ? sizes[2] : sizes[1]);
            path.rewind();
            path.addRoundRect(left + gap, top + gap, right - gap, bottom - gap, corners, Path.Direction.CW);
            canvas.drawPath(path, paint);
        }
    }
}
