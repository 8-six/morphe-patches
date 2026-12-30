package app.eightsix.extension.gboard.keyboard;

import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

/** The parts of the window of Gboard. Only these views have a name that is the same in each version. */
public final class KeyboardViews {
    public final ViewGroup root;
    private final Resources resources;
    /** The table of the resources keeps the original name in a clone. */
    private final String resourcePackage;

    public KeyboardViews(InputMethodService service) {
        root = (ViewGroup) service.getWindow().getWindow().getDecorView();
        resources = service.getResources();
        resourcePackage = resources.getResourcePackageName(service.getApplicationInfo().icon);
    }

    public int identifier(String name, String type) {
        return resources.getIdentifier(name, type, resourcePackage);
    }

    /** Returns null if the view is not on the screen. */
    View find(String name) {
        int id = identifier(name, "id");
        return id == 0 ? null : find(root, id);
    }

    /** The window can contain a hidden view with the same name, so {@code findViewById} is not sufficient. */
    private static View find(View view, int id) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view.getId() == id && view.getWidth() > 0) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup parent = (ViewGroup) view;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View found = find(parent.getChildAt(i), id);
            if (found != null) return found;
        }
        return null;
    }

    /** The button of the menu, which the pages for emojis and for the clipboard do not have. */
    private View menu() {
        return find("key_pos_header_access_points_menu");
    }

    public List<View> header() {
        View header = find("keyboard_header_view_holder");
        return header == null || menu() == null ? List.of() : List.of(header);
    }

    /** The suggestions or the buttons between the first and the last button of the toolbar. */
    public List<View> middleOfToolbar() {
        View menu = menu();
        View header = find("keyboard_header_view_holder");
        List<View> middle = new ArrayList<>();
        // A different part of the extension can cover all of the toolbar.
        if (menu == null || header == null || header.getAlpha() == 0) return middle;
        ViewGroup toolbar = (ViewGroup) menu.getParent();
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof LinearLayout && child.isShown() && child.getWidth() > 0) middle.add(child);
        }
        return middle;
    }

    /** All that is below the toolbar. */
    public List<View> body() {
        List<View> body = new ArrayList<>();
        for (View header : header()) {
            ViewGroup holder = (ViewGroup) header.getParent();
            for (int i = holder.indexOfChild(header) + 1; i < holder.getChildCount(); i++) {
                View child = holder.getChildAt(i);
                if (child.isShown() && child.getHeight() > 0) body.add(child);
            }
        }
        return body;
    }
}
