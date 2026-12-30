package app.eightsix.extension.gboard.computerkeys;

import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;

import app.eightsix.extension.gboard.groups.GroupSettings;
import app.eightsix.extension.gboard.keyboard.KeyCell;
import app.eightsix.extension.gboard.keyboard.KeyboardColors;
import app.eightsix.extension.gboard.keyboard.KeyboardOverlay;
import app.eightsix.extension.gboard.keyboard.KeyboardViews;

import java.util.HashMap;
import java.util.Map;

/** The keys of a computer, in a row in the place of the toolbar and on a page in the place of the letters. */
@SuppressWarnings("unused")
public final class ComputerKeys {
    private static final int REPEAT_MILLIS = 50;

    private static ComputerKeys current;
    /** The row stays when the keyboard closes, or when Android makes the window again. */
    private static boolean isOpen;

    private final InputMethodService service;
    private final KeyboardViews views;
    private final KeyboardOverlay row;
    private final KeyboardOverlay page;
    private final GroupSettings groups;
    private final Modifiers modifiers;
    private final Map<KeyCell, Integer> modifierCells = new HashMap<>();
    private KeyboardColors colors;
    private KeyCell more;
    private boolean isPageOpen;
    private ModifierConnection connection;

    private ComputerKeys(InputMethodService service, KeyboardViews views) {
        this.service = service;
        this.views = views;
        row = new KeyboardOverlay(views, views::header);
        page = new KeyboardOverlay(views, views::body);
        groups = new GroupSettings(service);
        modifiers = new Modifiers(service, this::showModifiers);
    }

    /** Called when Gboard shows its window. */
    public static void attach(InputMethodService service) {
        KeyboardViews views = new KeyboardViews(service);
        if (current == null || current.views.root != views.root) {
            current = new ComputerKeys(service, views);
            ToolbarButton.add(service, "eightsix_computer_keys",
                    views.identifier("eightsix_computer_keys", "drawable"),
                    views.identifier("eightsix_computer_keys", "string"), ComputerKeys::toggle);
        }
        current.openAgain();
    }

    /** Called with the connection to the app, which is null while there is no field. */
    public static InputConnection wrap(InputConnection target) {
        if (target == null || current == null || target instanceof ModifierConnection) return target;
        if (current.connection == null || current.connection.target != target) {
            current.connection = new ModifierConnection(target, current.modifiers);
        }
        return current.connection;
    }

    /** Called when the user goes to a field, and when Gboard makes the keyboard again. */
    public static void onStartInputView(InputMethodService service, EditorInfo field, boolean isSameField) {
        if (current == null) return;
        current.modifiers.setSelection(field.initialSelStart, field.initialSelEnd);
        current.openAgain();
    }

    /** Called when the cursor moves. */
    public static void onUpdateSelection(InputMethodService service, int oldStart, int oldEnd, int start, int end,
                                         int composingStart, int composingEnd) {
        // The other calls come from the modifiers.
        if (current != null && oldStart != -1) current.modifiers.setSelection(start, end);
    }

    private static void toggle() {
        if (current == null) return;
        if (isOpen) current.close();
        else current.open();
    }

    private void openAgain() {
        // The keyboard has its keys after the first frame.
        views.root.post(() -> {
            if (isOpen) open();
        });
    }

    private void open() {
        KeyboardColors now = KeyboardColors.of(views);
        if (now == null) now = colors;
        if (now == null) return;
        colors = now;
        isOpen = true;
        modifierCells.clear();
        LinearLayout cells = line();
        int margin = Math.round(cells.getResources().getDisplayMetrics().density * 4);
        cells.setPadding(margin / 2, margin, margin / 2, margin);
        add(cells, action("✕", "Close", this::close), true, true, true, true);
        add(cells, key("Esc", KeyEvent.KEYCODE_ESCAPE), true, true, false, true);
        add(cells, key("Tab", KeyEvent.KEYCODE_TAB), false, true, false, true);
        add(cells, modifier("Ctrl", Modifiers.CTRL), false, true, false, true);
        add(cells, modifier("Alt", Modifiers.ALT), false, true, true, true);
        add(cells, described(key("←", KeyEvent.KEYCODE_DPAD_LEFT), "Left"), true, true, false, true);
        add(cells, described(key("↑", KeyEvent.KEYCODE_DPAD_UP), "Up"), false, true, false, true);
        add(cells, described(key("↓", KeyEvent.KEYCODE_DPAD_DOWN), "Down"), false, true, false, true);
        add(cells, described(key("→", KeyEvent.KEYCODE_DPAD_RIGHT), "Right"), false, true, true, true);
        more = action("Fn", "More keys", this::togglePage);
        add(cells, more, true, true, true, true);
        row.show(cells);
        if (isPageOpen) showPage();
        showModifiers();
    }

    private void close() {
        isOpen = false;
        isPageOpen = false;
        modifiers.turnOff();
        page.hide();
        row.hide();
    }

    private void togglePage() {
        isPageOpen = !isPageOpen;
        more.setOn(isPageOpen);
        if (isPageOpen) showPage();
        else page.hide();
        showModifiers();
    }

    private void showPage() {
        more.setOn(true);
        LinearLayout lines = line();
        lines.setOrientation(LinearLayout.VERTICAL);
        int margin = Math.round(lines.getResources().getDisplayMetrics().density * 2);
        lines.setPadding(margin, margin, margin, margin * 2);
        KeyCell[][] keys = {
                functionKeys(1),
                functionKeys(7),
                {
                        key("Ins", KeyEvent.KEYCODE_INSERT), key("Home", KeyEvent.KEYCODE_MOVE_HOME),
                        key("PgUp", KeyEvent.KEYCODE_PAGE_UP), modifier("Shift", Modifiers.SHIFT),
                        modifier("Win", Modifiers.WIN), described(key("⌫", KeyEvent.KEYCODE_DEL), "Backspace")
                },
                {
                        key("Del", KeyEvent.KEYCODE_FORWARD_DEL), key("End", KeyEvent.KEYCODE_MOVE_END),
                        key("PgDn", KeyEvent.KEYCODE_PAGE_DOWN), key("PrtSc", KeyEvent.KEYCODE_SYSRQ),
                        key("Space", KeyEvent.KEYCODE_SPACE), described(key("⏎", KeyEvent.KEYCODE_ENTER), "Enter")
                },
        };
        for (int line = 0; line < keys.length; line++) {
            LinearLayout cells = line();
            for (int column = 0; column < keys[line].length; column++) {
                add(cells, keys[line][column], column == 0, line == 0, column == keys[line].length - 1,
                        line == keys.length - 1);
            }
            lines.addView(cells, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        }
        page.show(lines);
    }

    private KeyCell[] functionKeys(int first) {
        KeyCell[] keys = new KeyCell[6];
        for (int i = 0; i < keys.length; i++) keys[i] = key("F" + (first + i), KeyEvent.KEYCODE_F1 + first - 1 + i);
        return keys;
    }

    private LinearLayout line() {
        return new LinearLayout(service);
    }

    private void add(LinearLayout line, KeyCell cell, boolean isLeft, boolean isTop, boolean isRight, boolean isBottom) {
        cell.setEnds(groups, isLeft, isTop, isRight, isBottom);
        line.addView(cell, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
    }

    private static KeyCell described(KeyCell cell, String description) {
        cell.setContentDescription(description);
        return cell;
    }

    private KeyCell action(String label, String description, Runnable action) {
        KeyCell cell = described(new KeyCell(service, colors, label), description);
        cell.setOnClickListener(view -> {
            cell.vibrate();
            action.run();
        });
        return cell;
    }

    /** A long touch keeps the modifier on for more than one key. */
    private KeyCell modifier(String label, int modifier) {
        KeyCell cell = action(label, label, () -> modifiers.toggle(modifier));
        cell.setOnLongClickListener(view -> {
            modifiers.lock(modifier);
            return true;
        });
        modifierCells.put(cell, modifier);
        return cell;
    }

    private void showModifiers() {
        modifierCells.forEach((cell, modifier) -> cell.setOn(modifiers.isOn(modifier)));
    }

    /** The key repeats while the user holds it. */
    private KeyCell key(String label, int keyCode) {
        KeyCell cell = new KeyCell(service, colors, label);
        Runnable repeat = new Runnable() {
            @Override
            public void run() {
                press(keyCode);
                cell.postDelayed(this, REPEAT_MILLIS);
            }
        };
        // A screen reader clicks and does not touch.
        cell.setOnClickListener(view -> press(keyCode));
        cell.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    cell.setPressed(true);
                    cell.vibrate();
                    press(keyCode);
                    cell.postDelayed(repeat, ViewConfiguration.getLongPressTimeout());
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    cell.setPressed(false);
                    cell.removeCallbacks(repeat);
                    break;
                default:
            }
            return true;
        });
        cell.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                view.removeCallbacks(repeat);
            }
        });
        return cell;
    }

    private void press(int keyCode) {
        InputConnection now = service.getCurrentInputConnection();
        if (now == null) return;
        now.finishComposingText();
        modifiers.press(now instanceof ModifierConnection ? ((ModifierConnection) now).target : now, keyCode, 0);
    }
}
