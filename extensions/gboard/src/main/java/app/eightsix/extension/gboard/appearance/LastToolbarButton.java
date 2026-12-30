package app.eightsix.extension.gboard.appearance;

import android.view.View;

/** The button at the end of the toolbar, which is the microphone at first. */
@SuppressWarnings("unused")
public final class LastToolbarButton {
    private LastToolbarButton() {
    }

    /** Called after each change of the button. While the user moves the buttons, the empty space is a target. */
    public static void update(View button, boolean isEditing) {
        if (button == null || button.getVisibility() == View.VISIBLE) return;
        button.setVisibility(isEditing ? View.INVISIBLE : View.GONE);
    }
}
