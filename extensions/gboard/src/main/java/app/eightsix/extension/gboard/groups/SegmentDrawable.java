package app.eightsix.extension.gboard.groups;

import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.animation.OvershootInterpolator;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Draws one segment of a group in the color of the background that it replaces. */
public final class SegmentDrawable extends Drawable {
    private static final int[] NORMAL_STATE = {android.R.attr.state_enabled};

    /** The background that this one replaces, or null if there was none. */
    final Drawable source;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF shape = new RectF();
    /** The space between the bounds of the view and the shape. A negative value draws outside the view. */
    private final RectF insets = new RectF();
    private final float[] radii = new float[8];
    private final float[] drawnRadii = new float[8];
    private final Map<Integer, Integer> stateColors = new HashMap<>();
    private Drawable colorSource;
    private Integer normalColor;
    private int fallbackColor;
    private int selectedColor;
    private boolean isUniform;
    private boolean isRound;
    private float roundness;
    private ValueAnimator animator;

    public SegmentDrawable(Drawable source) {
        this.source = source;
        colorSource = source;
    }

    /** Sets a different background to get the color from. */
    void setColorSource(Drawable drawable) {
        colorSource = drawable;
        stateColors.clear();
        normalColor = null;
        updateColor();
    }

    /** Uses the color of the keys, unless the segment is selected. */
    void setUniform() {
        if (isUniform) return;
        isUniform = true;
        updateColor();
    }

    /** Shows the segment as selected in this color, or as not selected if the color is 0. */
    public void setSelectedColor(int color) {
        if (selectedColor == color) return;
        selectedColor = color;
        updateColor();
        updateRoundness();
    }

    public void setFallbackColor(int color) {
        if (fallbackColor == color) return;
        fallbackColor = color;
        normalColor = null;
        updateColor();
    }

    public void setShape(float left, float top, float right, float bottom, float[] corners) {
        if (insets.left == left && insets.top == top && insets.right == right && insets.bottom == bottom
                && Arrays.equals(radii, corners)) {
            return;
        }
        insets.set(left, top, right, bottom);
        System.arraycopy(corners, 0, radii, 0, radii.length);
        invalidateSelf();
    }

    /** The color without a touch, which tells the type of a key. */
    int normalColor() {
        if (normalColor == null) normalColor = color(NORMAL_STATE);
        return normalColor;
    }

    private void updateColor() {
        paint.setColor(selectedColor != 0 ? selectedColor : color(getState()));
        invalidateSelf();
    }

    private int color(int[] state) {
        if (colorSource == null || isUniform && !isSelected(state)) return fallbackColor;
        // Each touch changes the state, and a sample needs a bitmap.
        int color = stateColors.computeIfAbsent(Arrays.hashCode(state), key -> sample(colorSource, state));
        return Color.alpha(color) == 0 ? fallbackColor : color;
    }

    /** The shape of the source does not fit, but the pixel in its center has the right color. */
    static int sample(Drawable source, int[] state) {
        Rect bounds = source.copyBounds();
        int[] previousState = source.getState();
        source.setState(state);
        source.jumpToCurrentState();
        source.setBounds(0, 0, 101, 101);
        Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(pixel);
        canvas.translate(-50, -50);
        source.draw(canvas);
        source.setBounds(bounds);
        source.setState(previousState);
        return pixel.getPixel(0, 0);
    }

    static int normalColor(Drawable source) {
        return sample(source, NORMAL_STATE);
    }

    private static boolean isSelected(int[] state) {
        return contains(state, android.R.attr.state_selected) || contains(state, android.R.attr.state_activated)
                || contains(state, android.R.attr.state_checked);
    }

    private static boolean contains(int[] state, int attribute) {
        for (int value : state) {
            if (value == attribute) return true;
        }
        return false;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        shape.set(bounds.left + insets.left, bounds.top + insets.top,
                bounds.right - insets.right, bounds.bottom - insets.bottom);
        float round = Math.min(shape.width(), shape.height()) / 2;
        for (int i = 0; i < radii.length; i++) {
            float radius = Math.min(radii[i], round);
            drawnRadii[i] = Math.max(0, radius + (round - radius) * roundness);
        }
        path.rewind();
        path.addRoundRect(shape, drawnRadii, Path.Direction.CW);
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        updateColor();
        updateRoundness();
        return true;
    }

    private void updateRoundness() {
        boolean isRoundNow = selectedColor != 0 || isSelected(getState())
                || contains(getState(), android.R.attr.state_pressed);
        if (isRoundNow == isRound) return;
        isRound = isRoundNow;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(roundness, isRound ? 1 : 0);
        animator.setDuration(isRound ? 90 : 220);
        animator.setInterpolator(new OvershootInterpolator(isRound ? 0 : 1.5f));
        animator.addUpdateListener(animation -> {
            roundness = (float) animation.getAnimatedValue();
            invalidateSelf();
        });
        animator.start();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
