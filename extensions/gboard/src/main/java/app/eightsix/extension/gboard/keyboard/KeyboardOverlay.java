package app.eightsix.extension.gboard.keyboard;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Shows a view in the place of a part of the keyboard. Gboard keeps its own views, which are only transparent. */
public final class KeyboardOverlay {

    private final FrameLayout frame;
    private final Supplier<List<View>> covered;
    private List<View> hidden = List.of();
    private boolean isShown;

    /** The part of the keyboard can change at any time, so [covered] finds it again before each frame. */
    public KeyboardOverlay(KeyboardViews views, Supplier<List<View>> covered) {
        this.covered = covered;
        frame = new FrameLayout(views.root.getContext());
        // A touch between two keys must not go to the key of Gboard below.
        frame.setClickable(true);
        frame.setVisibility(View.GONE);
        frame.setPivotX(0);
        frame.setPivotY(0);
        // Gboard replaces the content of the window for a different theme, but not the views next to the content.
        views.root.addView(frame, new FrameLayout.LayoutParams(0, 0));
        views.root.getViewTreeObserver().addOnPreDrawListener(() -> {
            place();
            return true;
        });
    }

    public void show(View content) {
        frame.removeAllViews();
        frame.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        isShown = true;
        frame.setVisibility(View.INVISIBLE);
        frame.requestLayout();
    }

    public void hide() {
        isShown = false;
        frame.setVisibility(View.GONE);
        frame.removeAllViews();
        setHidden(List.of());
    }

    private void place() {
        if (!isShown) return;
        List<View> parts = covered.get();
        setHidden(parts);
        if (parts.isEmpty()) {
            frame.setVisibility(View.INVISIBLE);
            return;
        }

        int[] origin = new int[2];
        ((View) frame.getParent()).getLocationInWindow(origin);
        // The floating keyboard has a scale, which the size of a view does not include.
        float scale = 1;
        for (Object view = parts.get(0); view instanceof View; view = ((View) view).getParent()) {
            scale *= ((View) view).getScaleX();
        }
        float left = Float.MAX_VALUE;
        float top = Float.MAX_VALUE;
        float right = 0;
        float bottom = 0;
        for (View view : parts) {
            int[] position = new int[2];
            view.getLocationInWindow(position);
            left = Math.min(left, position[0]);
            top = Math.min(top, position[1]);
            right = Math.max(right, position[0] + view.getWidth() * scale);
            bottom = Math.max(bottom, position[1] + view.getHeight() * scale);
        }
        frame.setTranslationX(left - origin[0]);
        frame.setTranslationY(top - origin[1]);
        frame.setScaleX(scale);
        frame.setScaleY(scale);

        ViewGroup.LayoutParams size = frame.getLayoutParams();
        int width = Math.round((right - left) / scale);
        int height = Math.round((bottom - top) / scale);
        if (size.width != width || size.height != height) {
            size.width = width;
            size.height = height;
            frame.requestLayout();
        }
        frame.setVisibility(View.VISIBLE);
    }

    private void setHidden(List<View> views) {
        if (views.equals(hidden)) return;
        for (View view : hidden) view.setAlpha(1);
        for (View view : views) view.setAlpha(0);
        hidden = new ArrayList<>(views);
    }
}
