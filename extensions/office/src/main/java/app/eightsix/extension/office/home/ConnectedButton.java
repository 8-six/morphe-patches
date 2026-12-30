package app.eightsix.extension.office.home;

import android.R;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;

/** One button of a connected group. The corners between two buttons are small until a finger is on the button. */
@SuppressWarnings("ViewConstructor") // Only the page makes it.
final class ConnectedButton extends TextView {
    private static final int HEIGHT_DP = 64;
    private static final int INNER_DP = 8;
    private static final int PRESS_MS = 90;
    private static final int RELEASE_MS = 220;

    private final GradientDrawable shape = new GradientDrawable();
    private final boolean isFirst;
    private final float outer;
    private final float inner;
    private boolean isRound;
    private float roundness;
    private ValueAnimator animator;

    ConnectedButton(Context context, String label, boolean isFirst, boolean isMain) {
        super(context);
        this.isFirst = isFirst;
        float density = getResources().getDisplayMetrics().density;
        outer = HEIGHT_DP * density / 2;
        inner = INNER_DP * density;

        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = mode == Configuration.UI_MODE_NIGHT_YES;
        setText(label);
        setTextSize(18);
        setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setGravity(Gravity.CENTER);
        setMinHeight(Math.round(2 * outer));
        setTextColor(textColor(isNight, isMain));
        setClickable(true);
        setFocusable(true);
        shape.setColor(color(isNight, isMain));
        setBackground(new RippleDrawable(ColorStateList.valueOf(getCurrentTextColor() & 0x33ffffff), shape, null));
        updateShape();
    }

    private int color(boolean isNight, boolean isMain) {
        // Older versions do not have the colors of the wallpaper.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (isMain) return isNight ? 0xffa8c7fa : 0xff0b57d0;
            return isNight ? 0xff004a77 : 0xffc2e7ff;
        }
        if (isMain) return getContext().getColor(isNight ? R.color.system_accent1_200 : R.color.system_accent1_600);
        return getContext().getColor(isNight ? R.color.system_accent2_700 : R.color.system_accent2_100);
    }

    private int textColor(boolean isNight, boolean isMain) {
        if (isMain != isNight) return Color.WHITE;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return isMain ? 0xff062e6f : 0xff001d35;
        return getContext().getColor(isMain ? R.color.system_accent1_800 : R.color.system_accent2_900);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (isPressed() == isRound) return;
        isRound = isPressed();
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(roundness, isRound ? 1 : 0);
        animator.setDuration(isRound ? PRESS_MS : RELEASE_MS);
        animator.setInterpolator(new OvershootInterpolator(isRound ? 0 : 1.5f));
        animator.addUpdateListener(animation -> {
            roundness = (float) animation.getAnimatedValue();
            updateShape();
        });
        animator.start();
    }

    private void updateShape() {
        float side = Math.max(0, inner + (outer - inner) * roundness);
        float left = isFirst ? outer : side;
        float right = isFirst ? side : outer;
        shape.setCornerRadii(new float[]{left, left, right, right, right, right, left, left});
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(getAccessibilityClassName());
    }
}
