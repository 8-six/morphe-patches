package app.eightsix.extension.gboard.computerkeys;

import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.InputConnection;

/** Ctrl, Alt, Shift and Win, which also apply to the letters of Gboard. */
final class Modifiers {
    static final int CTRL = KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
    static final int ALT = KeyEvent.META_ALT_ON | KeyEvent.META_ALT_LEFT_ON;
    static final int SHIFT = KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON;
    static final int WIN = KeyEvent.META_META_ON | KeyEvent.META_META_LEFT_ON;

    private static final int[] ALL = {CTRL, ALT, SHIFT, WIN};
    private static final int[] KEYS = {KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_ALT_LEFT,
            KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_META_LEFT};

    private final InputMethodService service;
    private final Runnable onChange;
    private final KeyCharacterMap characters = KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD);
    /** These apply to the next key only. */
    private int once;
    /** These apply until the user turns them off. */
    private int locked;
    private int cursor;
    private boolean hasSelection;
    /** Gboard has not finished the character that became a key. */
    private boolean isTyping;

    Modifiers(InputMethodService service, Runnable onChange) {
        this.service = service;
        this.onChange = onChange;
    }

    boolean isOn(int modifier) {
        return ((once | locked) & modifier) != 0;
    }

    boolean areAllOff() {
        return (once | locked) == 0;
    }

    void toggle(int modifier) {
        boolean wasOn = isOn(modifier);
        once &= ~modifier;
        locked &= ~modifier;
        if (!wasOn) once |= modifier;
        endWord();
        onChange.run();
    }

    void lock(int modifier) {
        once &= ~modifier;
        locked |= modifier;
        endWord();
        onChange.run();
    }

    void turnOff() {
        once = 0;
        locked = 0;
        onChange.run();
    }

    /** Gboard removes the selected text when it writes a letter. Without this, Ctrl+C has nothing to copy. */
    boolean keepsSelection() {
        return hasSelection && (isTyping || !areAllOff());
    }

    void setSelection(int start, int end) {
        cursor = end;
        hasSelection = start != end;
    }

    /** Sends the key with the modifiers as keys of their own, because a text field selects only while Shift is down. */
    void press(InputConnection connection, int keyCode, int additional) {
        int state = once | locked | additional;
        int current = 0;
        for (int i = 0; i < ALL.length; i++) {
            if ((state & ALL[i]) == 0) continue;
            current |= ALL[i];
            send(connection, KeyEvent.ACTION_DOWN, KEYS[i], current);
        }
        send(connection, KeyEvent.ACTION_DOWN, keyCode, state);
        send(connection, KeyEvent.ACTION_UP, keyCode, state);
        for (int i = ALL.length - 1; i >= 0; i--) {
            if ((state & ALL[i]) == 0) continue;
            current &= ~ALL[i];
            send(connection, KeyEvent.ACTION_UP, KEYS[i], current);
        }
        if (once == 0) return;
        once = 0;
        onChange.run();
    }

    /** Presses the key of the character that Gboard writes. Returns false if there is no key for it. */
    boolean type(InputConnection connection, CharSequence text) {
        if (text == null) return false;
        if (text.length() == 0) return keepsSelection();
        if (areAllOff() || text.length() != 1) return false;
        // Gboard starts a sentence with a capital letter, but only the key Shift tells what the user wants.
        KeyEvent[] events = characters.getEvents(new char[]{Character.toLowerCase(text.charAt(0))});
        if (events == null) return false;
        for (KeyEvent event : events) {
            if (event.getAction() != KeyEvent.ACTION_DOWN || KeyEvent.isModifierKey(event.getKeyCode())) continue;
            isTyping = true;
            press(connection, event.getKeyCode(), event.isShiftPressed() ? SHIFT : 0);
            // Gboard believes that the character is in the text, and would write it again with the next one.
            service.getWindow().getWindow().getDecorView().post(() -> {
                isTyping = false;
                restart();
            });
            return true;
        }
        return false;
    }

    private void endWord() {
        InputConnection connection = service.getCurrentInputConnection();
        if (connection != null) connection.finishComposingText();
        restart();
    }

    /** Tells Gboard that the cursor moved. It ignores a position that it knows, so there are two moves. */
    private void restart() {
        int position = cursor;
        service.onUpdateSelection(-1, -1, position + 1, position + 1, -1, -1);
        service.onUpdateSelection(-1, -1, position, position, -1, -1);
    }

    private static void send(InputConnection connection, int action, int keyCode, int state) {
        long now = SystemClock.uptimeMillis();
        connection.sendKeyEvent(new KeyEvent(now, now, action, keyCode, 0, state, KeyCharacterMap.VIRTUAL_KEYBOARD, 0,
                KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE, InputDevice.SOURCE_KEYBOARD));
    }
}
