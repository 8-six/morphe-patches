package app.eightsix.extension.gboard.groups;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;

/** A view that is one part of a group. */
final class Segment {
    /** Points this far from an edge tell if there is a neighbor on the other side. */
    private static final int REACH = 6;

    final View view;
    /** The area that the segment and half of the spaces around it take. */
    final Rect area;
    final SegmentDrawable drawable;
    /** The visible area of the list that contains the segment, or null. */
    final Rect listBounds;

    private final Rect bounds;
    private final View list;

    /** All of the areas are in the coordinates of the root. */
    Segment(View view, Rect bounds, Rect area, View list, Rect listBounds) {
        this.view = view;
        this.bounds = bounds;
        this.area = area;
        this.list = list;
        this.listBounds = listBounds;
        Drawable background = view.getBackground();
        if (background instanceof SegmentDrawable) {
            drawable = (SegmentDrawable) background;
        } else {
            drawable = new SegmentDrawable(background);
            view.setBackground(drawable);
            allowDrawingOutside(view);
        }
    }

    /** Returns a number that changes when the segment needs a different shape. */
    long layout() {
        long layout = System.identityHashCode(drawable);
        layout = 31 * layout + bounds.hashCode();
        layout = 31 * layout + area.hashCode();
        layout = 31 * layout + drawable.normalColor();
        if (list == null) return layout;

        layout = 31 * layout + listBounds.hashCode();
        for (int direction = -1; direction <= 1; direction += 2) {
            layout = 2 * layout + (list.canScrollVertically(direction) ? 1 : 0);
            layout = 2 * layout + (list.canScrollHorizontally(direction) ? 1 : 0);
        }
        return layout;
    }

    static void remove(View view) {
        if (view.getBackground() instanceof SegmentDrawable) {
            view.setBackground(((SegmentDrawable) view.getBackground()).source);
        }
    }

    private static void allowDrawingOutside(View view) {
        while (view.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) view.getParent();
            String name = parent.getClass().getSimpleName();
            if (name.endsWith("SoftKeyboardView") || name.endsWith("PopupView")) return;
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
            parent.setClipToOutline(false);
            // The parent of a list still clips the list.
            if (name.endsWith("RecyclerView")) return;
            view = parent;
        }
    }

    void setShape(List<Segment> group, boolean isSplitByColor, float gap, float inner, float outer) {
        float[] corners = new float[8];
        for (int corner = 0; corner < 4; corner++) {
            boolean isRight = corner == 1 || corner == 2;
            boolean isBottom = corner >= 2;
            float radius = hasNeighbor(group, isSplitByColor, isRight, isBottom) ? inner : outer;
            corners[2 * corner] = radius;
            corners[2 * corner + 1] = radius;
        }
        drawable.setShape(area.left - bounds.left + gap / 2, area.top - bounds.top + gap / 2,
                bounds.right - area.right + gap / 2, bounds.bottom - area.bottom + gap / 2, corners);
    }

    /** Tells if a different segment touches the corner. */
    private boolean hasNeighbor(List<Segment> group, boolean isSplitByColor, boolean isRight, boolean isBottom) {
        int insideX = isRight ? area.right - REACH : area.left + REACH;
        int outsideX = isRight ? area.right + REACH : area.left - REACH;
        int insideY = isBottom ? area.bottom - REACH : area.top + REACH;
        int outsideY = isBottom ? area.bottom + REACH : area.top - REACH;

        // The next segment of a list has no view while it is not on the screen.
        if (list != null) {
            boolean isAboveOrBelow = isBottom ? outsideY >= listBounds.bottom : outsideY <= listBounds.top;
            if (isAboveOrBelow && list.canScrollVertically(isBottom ? 1 : -1)) return true;
            boolean isBeside = isRight ? outsideX >= listBounds.right : outsideX <= listBounds.left;
            if (isBeside && list.canScrollHorizontally(isRight ? 1 : -1)) return true;
        }
        for (Segment other : group) {
            if (other == this || isSplitByColor && other.drawable.normalColor() != drawable.normalColor()) continue;
            if (other.area.contains(outsideX, insideY) || other.area.contains(insideX, outsideY)
                    || other.area.contains(outsideX, outsideY)) {
                return true;
            }
        }
        return false;
    }
}
