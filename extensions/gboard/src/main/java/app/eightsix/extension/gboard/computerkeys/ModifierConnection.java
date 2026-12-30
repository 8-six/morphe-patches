package app.eightsix.extension.gboard.computerkeys;

import android.view.KeyEvent;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.view.inputmethod.TextAttribute;

/** The connection that Gboard writes to. While a modifier is on, a character becomes a key. */
final class ModifierConnection extends InputConnectionWrapper {
    final InputConnection target;
    private final Modifiers modifiers;

    ModifierConnection(InputConnection target, Modifiers modifiers) {
        super(target, false);
        this.target = target;
        this.modifiers = modifiers;
    }

    @Override
    public boolean setComposingText(CharSequence text, int cursor) {
        return modifiers.type(target, text) || super.setComposingText(text, cursor);
    }

    @Override
    public boolean setComposingText(CharSequence text, int cursor, TextAttribute attribute) {
        return modifiers.type(target, text) || super.setComposingText(text, cursor, attribute);
    }

    @Override
    public boolean commitText(CharSequence text, int cursor) {
        return modifiers.type(target, text) || super.commitText(text, cursor);
    }

    @Override
    public boolean commitText(CharSequence text, int cursor, TextAttribute attribute) {
        return modifiers.type(target, text) || super.commitText(text, cursor, attribute);
    }

    /** Gboard sends Backspace, and Enter in some fields, as a key. */
    @Override
    public boolean sendKeyEvent(KeyEvent event) {
        if (modifiers.areAllOff()) return super.sendKeyEvent(event);
        if (event.getAction() == KeyEvent.ACTION_DOWN) modifiers.press(target, event.getKeyCode(), 0);
        return true;
    }
}
