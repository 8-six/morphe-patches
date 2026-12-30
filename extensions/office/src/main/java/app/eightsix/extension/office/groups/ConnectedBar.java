package app.eightsix.extension.office.groups;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

/** The format bar. It draws a shape behind each button, and each line between the buttons starts a new group. */
@SuppressWarnings("unused") // The layouts of the app contain it.
public final class ConnectedBar extends LinearLayout {
    private static final int EDGE_DP = 3;

    private final Path shape = new Path();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float edge = EDGE_DP * getResources().getDisplayMetrics().density;
    private boolean isOn;
    private float gap;
    private float inner;
    private float outer;

    public ConnectedBar(Context context, AttributeSet attributes) {
        super(context, attributes);
        // The names of the attributes are not obfuscated, but their numbers change with each version.
        int color = getResources().getIdentifier(
                "colorSurfaceBright", "attr", getResources().getResourcePackageName(getId()));
        TypedArray colors = context.obtainStyledAttributes(new int[]{color});
        paint.setColor(colors.getColor(0, 0));
        colors.recycle();
    }

    /** The user can change the settings while the editor is open. */
    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != VISIBLE) return;
        GroupSettings settings = new GroupSettings(getContext());
        isOn = settings.isOn(GroupSettings.FORMAT_BAR);
        gap = settings.size(GroupSettings.GAP);
        inner = settings.size(GroupSettings.INNER);
        outer = settings.size(GroupSettings.OUTER);
        invalidate();
    }

    @Override
    public void childDrawableStateChanged(View child) {
        super.childDrawableStateChanged(child);
        invalidate();
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (isOn) {
            boolean isFirst = true;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() != VISIBLE) continue;
                if (isLine(child)) {
                    isFirst = true;
                    continue;
                }
                drawShape(canvas, child, isFirst, isLast(i));
                isFirst = false;
            }
        }
        super.dispatchDraw(canvas);
    }

    @Override
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
        // The space between two groups replaces the line.
        return !(isOn && isLine(child)) && super.drawChild(canvas, child, drawingTime);
    }

    private static boolean isLine(View child) {
        return child instanceof ViewGroup && !child.isClickable();
    }

    private boolean isLast(int index) {
        for (int i = index + 1; i < getChildCount(); i++) {
            View next = getChildAt(i);
            if (next.getVisibility() == VISIBLE) return isLine(next);
        }
        return true;
    }

    private void drawShape(Canvas canvas, View child, boolean isFirst, boolean isLast) {
        boolean isRtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        float left = (isRtl ? isLast : isFirst) || child.isPressed() ? outer : inner;
        float right = (isRtl ? isFirst : isLast) || child.isPressed() ? outer : inner;
        shape.rewind();
        shape.addRoundRect(
                child.getLeft() + gap / 2, child.getTop() + edge, child.getRight() - gap / 2, child.getBottom() - edge,
                new float[]{left, left, right, right, right, right, left, left}, Path.Direction.CW);
        canvas.drawPath(shape, paint);
    }
}
