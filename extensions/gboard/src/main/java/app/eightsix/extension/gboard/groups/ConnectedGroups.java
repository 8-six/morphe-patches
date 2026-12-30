package app.eightsix.extension.gboard.groups;

import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Finds the parts of the keyboard before each frame, because Gboard replaces its views and their backgrounds. */
@SuppressWarnings("unused")
public final class ConnectedGroups {
    private static final String TAG = "ConnectedGroups";

    /** The widest space that a group closes, in dp. */
    private static final int CLOSED_SPACE = 28;

    private static final Map<View, ConnectedGroups> WINDOWS = new WeakHashMap<>();

    private final GroupSettings settings;
    private final SparseArray<String> idNames = new SparseArray<>();
    private final Map<Part, List<Segment>> groups = new EnumMap<>(Part.class);
    private final Map<Drawable, Integer> keyColors = new WeakHashMap<>();
    private final float density;
    /** The number of visible keys for each color. */
    private final Map<Integer, Integer> colorCounts = new HashMap<>();
    private int keyColor;
    private final Map<Class<?>, String> classNames = new HashMap<>();
    /** Describes the segments of the last frame. Most frames have the same ones. */
    private long lastLayout;

    private ConnectedGroups(InputMethodService service) {
        settings = new GroupSettings(service);
        density = service.getResources().getDisplayMetrics().density;
    }

    /** Called when Gboard shows its window. */
    public static void attach(InputMethodService service) {
        View root = service.getWindow().getWindow().getDecorView();
        if (WINDOWS.containsKey(root)) return;

        ConnectedGroups connectedGroups = new ConnectedGroups(service);
        WINDOWS.put(root, connectedGroups);
        root.getViewTreeObserver().addOnPreDrawListener(() -> {
            try {
                connectedGroups.style((ViewGroup) root);
            } catch (RuntimeException exception) {
                // The keyboard must stay usable if a view is not as expected.
                Log.e(TAG, "Cannot style the keyboard", exception);
            }
            return true;
        });
    }

    private void style(ViewGroup root) {
        for (Part part : Part.values()) groups.put(part, new ArrayList<>());
        colorCounts.clear();
        new Search(root).find(root, false, null);
        updateKeyColor();

        long layout = settings.changes();
        for (List<Segment> group : groups.values()) {
            for (Segment segment : group) layout = 31 * layout + segment.layout();
            layout = 31 * layout + group.size();
        }
        if (layout == lastLayout) return;
        lastLayout = layout;

        List<Segment> toolbar = groups.get(Part.TOOLBAR);
        List<Segment> suggestions = groups.get(Part.SUGGESTIONS);
        List<Segment> header = new ArrayList<>(toolbar);
        header.addAll(suggestions);
        join(header);
        alignEnd(header, groups.get(Part.KEYS));
        separate(header, toolbar);
        join(groups.get(Part.CLIPBOARD_BAR));
        join(groups.get(Part.EMOJI_CATEGORIES));
        join(groups.get(Part.EMOJI_TABS));

        float gap = settings.size(GroupSettings.GAP);
        float inner = settings.size(GroupSettings.INNER);
        float outer = settings.size(GroupSettings.OUTER);
        boolean isSplitByColor = settings.isOn(GroupSettings.BY_COLOR);
        for (Map.Entry<Part, List<Segment>> group : groups.entrySet()) {
            Part part = group.getKey();
            boolean isHeader = part == Part.TOOLBAR || part == Part.SUGGESTIONS;
            for (Segment segment : group.getValue()) {
                segment.setShape(isHeader ? header : group.getValue(),
                        isSplitByColor && part == Part.KEYS, gap, inner, outer);
            }
        }
    }

    /** The most frequent color is the one of the letters. Parts without a color use it. */
    private void updateKeyColor() {
        int best = 0;
        for (Map.Entry<Integer, Integer> count : colorCounts.entrySet()) {
            if (count.getValue() > best) {
                best = count.getValue();
                keyColor = count.getKey();
            }
        }
        for (List<Segment> group : groups.values()) {
            for (Segment segment : group) segment.drawable.setFallbackColor(keyColor);
        }
    }

    /** Closes the spaces between the segments of a row. */
    private void join(List<Segment> row) {
        row.sort((first, second) -> first.area.left - second.area.left);
        for (int i = 1; i < row.size(); i++) {
            Rect left = row.get(i - 1).area;
            Rect right = row.get(i).area;
            if (right.left - left.right > CLOSED_SPACE * density) continue;
            // A list cannot draw outside its bounds, and its first segment can be partly off the screen.
            Rect list = row.get(i).listBounds;
            if (list != null && !list.equals(row.get(i - 1).listBounds)) {
                left.right = list.left;
                right.left = Math.min(right.left, list.left);
            } else {
                int middle = (left.right + right.left) / 2;
                left.right = middle;
                right.left = middle;
            }
            int top = Math.max(left.top, right.top);
            int bottom = Math.min(left.bottom, right.bottom);
            left.top = right.top = top;
            left.bottom = right.bottom = bottom;
        }
    }

    /** Without a microphone, Gboard leaves a small space after the last button. */
    private void alignEnd(List<Segment> row, List<Segment> keys) {
        if (row.isEmpty()) return;
        int end = 0;
        for (Segment key : keys) end = Math.max(end, key.area.right);
        Rect last = row.get(row.size() - 1).area;
        if (end > last.right && end - last.right <= CLOSED_SPACE * density) last.right = end;
    }

    /** Opens the spaces that the user selected. The suggestions are one group, in the place of the middle buttons. */
    private void separate(List<Segment> row, List<Segment> buttons) {
        if (row.size() < 2) return;
        boolean hasAllButtons = false;
        for (Segment button : buttons) hasAllButtons |= isMiddleButton(button.view.getClass().getSimpleName());
        if (hasAllButtons) {
            List<String> names = new ArrayList<>();
            List<View> views = new ArrayList<>();
            for (Segment segment : row) {
                names.add(String.valueOf(segment.view.getContentDescription()));
                views.add(segment.view);
            }
            settings.saveButtons(names, views);
            for (int i = 1; i < row.size(); i++) {
                if (settings.isSeparated(i)) open(row.get(i - 1), row.get(i));
            }
            return;
        }
        int last = row.size() - 1;
        if (settings.isSeparated(1) && buttons.contains(row.get(0))) open(row.get(0), row.get(1));
        if (settings.isSeparated(settings.buttonCount() - 1) && buttons.contains(row.get(last))) {
            open(row.get(last - 1), row.get(last));
        }
    }

    /** The first and the last button stay in the toolbar while it shows suggestions. */
    private static boolean isMiddleButton(String className) {
        return className.startsWith("AccessPointsBarItem");
    }

    private void open(Segment left, Segment right) {
        int half = Math.round((settings.size(GroupSettings.SEPARATOR) - settings.size(GroupSettings.GAP)) / 2);
        // Two segments touch each other up to a distance of a few pixels.
        half = Math.max(half, Math.round(2 * density));
        left.area.right -= half;
        right.area.left += half;
    }

    private String idName(View view) {
        int id = view.getId();
        if (id <= 0) return "";
        String name = idNames.get(id);
        if (name == null) {
            try {
                name = view.getResources().getResourceEntryName(id);
            } catch (Resources.NotFoundException exception) {
                name = "";
            }
            idNames.put(id, name);
        }
        return name;
    }

    private final class Search {
        private final ViewGroup root;

        Search(ViewGroup root) {
            this.root = root;
        }

        void find(View view, boolean isHeader, View list) {
            if (view.getVisibility() != View.VISIBLE || view.getWidth() == 0 || view.getHeight() == 0) return;
            // The names of these classes are not obfuscated.
            String name = classNames.computeIfAbsent(view.getClass(), Class::getSimpleName);
            switch (name) {
                case "EmojiView":
                    add(Part.EMOJIS, view, bounds(view), list);
                    return;
                case "AccessPointsPanelViewPage":
                    addCards(Part.MENU, (ViewGroup) view, null);
                    return;
                case "FixedHeightNavigationRow":
                    addButtons(Part.EMOJI_TABS, view, null);
                    return;
                case "ConstraintHeaderViewImpl":
                    addButtons(Part.EMOJI_CATEGORIES, view, null);
                    return;
                case "RecyclerView":
                    if (!isHeader && addCards(Part.CLIPBOARD, (ViewGroup) view, view)) return;
                    break;
                case "KeyboardViewHolder":
                    isHeader = idName(view).equals("keyboard_header_view_holder");
                    break;
                default:
                    if (name.endsWith("RectangularPopupView")) {
                        addPopup((ViewGroup) view);
                        return;
                    }
                    if (name.endsWith("SoftKeyView")) {
                        if (isHeader) addHeaderKey(view, name);
                        else addKey(view);
                        return;
                    }
            }
            if (!(view instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) view;
            for (int i = 0; i < parent.getChildCount(); i++) {
                find(parent.getChildAt(i), isHeader, name.endsWith("RecyclerView") ? view : list);
            }
        }

        private void addHeaderKey(View key, String name) {
            String id = idName(key);
            Rect area = bounds(key);
            area.left += key.getPaddingLeft();
            area.right -= key.getPaddingRight();
            area.inset(0, Math.round(area.height() * 0.09f));
            if (isMiddleButton(name) || id.startsWith("key_pos_header_")) {
                add(Part.TOOLBAR, key, area, null);
            } else if (!id.isEmpty()) {
                add(Part.CLIPBOARD_BAR, key, area, null);
            } else if (key.getBackground() instanceof ColorDrawable
                    || key.getBackground() instanceof SegmentDrawable) {
                add(Part.SUGGESTIONS, key, area, null);
                setDividersVisible(key, !settings.isOn(Part.SUGGESTIONS));
            }
        }

        private void setDividersVisible(View view, boolean isVisible) {
            if (view.getWidth() <= 2 * density) view.setAlpha(isVisible ? 1 : 0);
            if (!(view instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) view;
            for (int i = 0; i < parent.getChildCount(); i++) setDividersVisible(parent.getChildAt(i), isVisible);
        }

        private void addKey(View key) {
            View holder = key;
            // The first and the last key of a short row have the background on an inner view.
            while (!(holder.getBackground() instanceof InsetDrawable)
                    && !(holder.getBackground() instanceof SegmentDrawable)) {
                if (!(holder instanceof ViewGroup) || ((ViewGroup) holder).getChildCount() == 0) return;
                holder = ((ViewGroup) holder).getChildAt(0);
            }
            Drawable background = holder.getBackground();
            Drawable source = background instanceof SegmentDrawable ? ((SegmentDrawable) background).source : background;
            if (source == null) return;
            if (!keyColors.containsKey(source)) keyColors.put(source, SegmentDrawable.normalColor(source));
            colorCounts.merge(keyColors.get(source), 1, Integer::sum);

            Rect holderBounds = bounds(holder);
            Rect area = new Rect(holderBounds);
            int shift = 0;
            if (holder != key && settings.isOn(Part.KEYS) && settings.isOn(GroupSettings.FILL)) {
                area = bounds(key);
                shift = area.centerX() - holderBounds.centerX();
                holderBounds.offset(shift, 0);
            }
            if (holder != key) holder.setTranslationX(shift);
            // The label is in the center of the part inside the padding.
            Rect padding = new Rect();
            source.getPadding(padding);
            area.offset(0, (padding.top - padding.bottom) / 2);
            add(Part.KEYS, holder, holderBounds, area, null);
            if (idName(key).equals("key_pos_ime_action")) moveBackgroundOfContent((ViewGroup) key);
        }

        /** The Enter key has its color on an inner view. */
        private void moveBackgroundOfContent(ViewGroup key) {
            View content = key.getChildAt(0);
            if (content == null) return;
            if (settings.isOn(Part.KEYS)) {
                Drawable background = content.getBackground();
                if (background == null) return;
                ((SegmentDrawable) key.getBackground()).setColorSource(background);
                content.setTag(background);
                content.setBackground(null);
            } else if (content.getBackground() == null && content.getTag() instanceof Drawable) {
                content.setBackground((Drawable) content.getTag());
            }
        }

        /** Adds the children of a grid, and makes them larger to close the spaces between them. */
        private boolean addCards(Part part, ViewGroup grid, View list) {
            boolean hasCards = false;
            for (int i = 0; i < grid.getChildCount(); i++) {
                View card = grid.getChildAt(i);
                if (card.getVisibility() != View.VISIBLE) continue;
                while (card != null && !hasCardBackground(card)) {
                    card = card instanceof ViewGroup ? ((ViewGroup) card).getChildAt(0) : null;
                }
                if (card == null || card.getWidth() == 0) continue;
                hasCards = true;
                Rect area = bounds(card);
                int half = Math.round(4 * density);
                area.inset(-half, -half);
                add(part, card, area, list);
                for (View outer = (View) card.getParent(); outer != grid; outer = (View) outer.getParent()) {
                    if (outer.getBackground() != null) setHidden(outer.getBackground(), settings.isOn(part));
                }
            }
            return hasCards;
        }

        private boolean hasCardBackground(View view) {
            return view.getBackground() instanceof RippleDrawable || view.getBackground() instanceof SegmentDrawable;
        }

        /** Adds the views of a bar that have a background, which can be transparent. */
        private void addButtons(Part part, View view, View list) {
            if (view.getVisibility() != View.VISIBLE || view.getWidth() == 0) return;
            if (view.getBackground() != null && !(view instanceof ViewGroup && isBar(view))) {
                add(part, view, bounds(view), list);
                if (view.getBackground() instanceof SegmentDrawable) {
                    ((SegmentDrawable) view.getBackground()).setUniform();
                }
            } else if (view instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) view;
                View childList = view.getClass().getSimpleName().endsWith("RecyclerView") ? view : list;
                for (int i = 0; i < parent.getChildCount(); i++) addButtons(part, parent.getChildAt(i), childList);
            }
        }

        private boolean isBar(View view) {
            return view.getClass().getSimpleName().equals("FixedHeightNavigationRow");
        }

        /** The popup has one background for all of its letters, and a view that marks the selected letter. */
        private void addPopup(ViewGroup popup) {
            ViewGroup card = (ViewGroup) popup.getChildAt(0);
            if (card == null || card.getBackground() == null || card.getChildCount() < 2) return;
            boolean isOn = settings.isOn(Part.POPUPS);
            View mark = card.getChildAt(0);
            setHidden(card.getBackground(), isOn);
            int markColor = 0;
            Drawable markBackground = mark.getBackground();
            if (markBackground != null) {
                if (!keyColors.containsKey(markBackground)) {
                    keyColors.put(markBackground, SegmentDrawable.normalColor(markBackground));
                }
                if (mark.getVisibility() == View.VISIBLE) markColor = keyColors.get(markBackground);
                setHidden(markBackground, isOn);
            }
            Rect markBounds = bounds(mark);
            markBounds.offset(Math.round(mark.getTranslationX()), Math.round(mark.getTranslationY()));
            addLetters(card.getChildAt(1), markBounds, markColor);
        }

        /** A change of the alpha draws one more frame, which calls this method again. */
        private void setHidden(Drawable background, boolean isHidden) {
            int alpha = isHidden ? 0 : 255;
            if (background.getAlpha() != alpha) background.setAlpha(alpha);
        }

        private void addLetters(View view, Rect markBounds, int markColor) {
            if (view.getVisibility() != View.VISIBLE) return;
            if (view.getContentDescription() != null) {
                Rect area = bounds(view);
                add(Part.POPUPS, view, area, null);
                if (settings.isOn(Part.POPUPS)) {
                    boolean isMarked = area.contains(markBounds.centerX(), markBounds.centerY());
                    ((SegmentDrawable) view.getBackground()).setSelectedColor(isMarked ? markColor : 0);
                }
            } else if (view instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) view;
                for (int i = 0; i < parent.getChildCount(); i++) {
                    addLetters(parent.getChildAt(i), markBounds, markColor);
                }
            }
        }

        private void add(Part part, View view, Rect area, View list) {
            add(part, view, bounds(view), area, list);
        }

        private void add(Part part, View view, Rect bounds, Rect area, View list) {
            if (settings.isOn(part)) {
                Rect listBounds = list == null ? null : bounds(list);
                if (listBounds != null && !Rect.intersects(area, listBounds)) return;
                groups.get(part).add(new Segment(view, bounds, area, list, listBounds));
            } else {
                Segment.remove(view);
            }
        }

        /** The position in the layout. The floating keyboard has a scale, which this position does not include. */
        private Rect bounds(View view) {
            Rect bounds = new Rect(0, 0, view.getWidth(), view.getHeight());
            root.offsetDescendantRectToMyCoords(view, bounds);
            return bounds;
        }
    }
}
