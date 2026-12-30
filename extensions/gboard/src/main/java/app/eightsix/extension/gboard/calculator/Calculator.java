package app.eightsix.extension.gboard.calculator;

import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;

import app.eightsix.extension.gboard.groups.GroupSettings;
import app.eightsix.extension.gboard.keyboard.KeyCell;
import app.eightsix.extension.gboard.keyboard.KeyboardColors;
import app.eightsix.extension.gboard.keyboard.KeyboardOverlay;
import app.eightsix.extension.gboard.keyboard.KeyboardViews;

import java.text.DecimalFormatSymbols;

/** Shows the result of the calculation before the cursor in the place of the suggestions. */
@SuppressWarnings("unused")
public final class Calculator {
    public static final String SWITCH = "calculator";

    /** The app needs time to answer, so there is one question for a quick series of letters. */
    private static final int DELAY_MILLIS = 120;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Handler worker;
    private static Calculator current;

    private final InputMethodService service;
    private final KeyboardViews views;
    private final KeyboardOverlay overlay;
    private final GroupSettings groups;
    private final SharedPreferences preferences;
    private final Runnable read = this::read;
    private String shown = "";

    private Calculator(InputMethodService service, KeyboardViews views) {
        this.service = service;
        this.views = views;
        overlay = new KeyboardOverlay(views, views::middleOfToolbar);
        groups = new GroupSettings(service);
        preferences = service.getSharedPreferences(GroupSettings.FILE, Context.MODE_PRIVATE);
    }

    /** Called when Gboard shows its window. */
    public static void attach(InputMethodService service) {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("Calculator");
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        KeyboardViews views = new KeyboardViews(service);
        if (current == null || current.views.root != views.root) current = new Calculator(service, views);
        current.update(false);
    }

    /** Called when the user goes to a field, and when Gboard makes the keyboard again. */
    public static void onStartInputView(InputMethodService service, EditorInfo field, boolean isSameField) {
        if (current != null) current.update(field.initialSelStart != field.initialSelEnd);
    }

    /** Called when the cursor moves, which includes each letter. */
    public static void onUpdateSelection(InputMethodService service, int oldStart, int oldEnd, int start, int end,
                                         int composingStart, int composingEnd) {
        if (current != null) current.update(start != end);
    }

    /** Called when the user leaves the field. */
    public static void onFinishInputView(InputMethodService service, boolean isFinished) {
        if (current != null) current.show(null);
    }

    private void update(boolean hasSelection) {
        worker.removeCallbacks(read);
        if (hasSelection || !preferences.getBoolean(SWITCH, true) || isPassword()) show(null);
        else worker.postDelayed(read, DELAY_MILLIS);
    }

    private boolean isPassword() {
        EditorInfo field = service.getCurrentInputEditorInfo();
        if (field == null) return true;
        int type = field.inputType & InputType.TYPE_MASK_CLASS;
        int variation = field.inputType & InputType.TYPE_MASK_VARIATION;
        return type == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                || type == InputType.TYPE_CLASS_TEXT && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
    }

    private void read() {
        Calculation calculation = find();
        MAIN.post(() -> show(calculation));
    }

    private Calculation find() {
        InputConnection connection = service.getCurrentInputConnection();
        CharSequence before = connection == null ? null : connection.getTextBeforeCursor(Calculation.LONGEST, 0);
        char decimalSeparator = DecimalFormatSymbols.getInstance().getDecimalSeparator();
        return before == null ? null : Calculation.find(before, decimalSeparator);
    }

    private void show(Calculation calculation) {
        String text = calculation == null ? "" : calculation.withResult();
        if (text.equals(shown)) return;
        KeyboardColors colors = calculation == null ? null : KeyboardColors.of(views);
        shown = colors == null ? "" : text;
        if (colors == null) {
            overlay.hide();
            return;
        }

        LinearLayout row = new LinearLayout(service);
        int margin = Math.round(row.getResources().getDisplayMetrics().density * 4);
        row.setPadding(0, margin, 0, margin);
        add(row, new KeyCell(service, colors, calculation.result).setEnds(groups, true, true, false, true),
                calculation, calculation.result, 2);
        add(row, new KeyCell(service, colors, text).setEnds(groups, false, true, true, true), calculation, text, 3);
        overlay.show(row);
    }

    private void add(LinearLayout row, KeyCell cell, Calculation calculation, String text, int weight) {
        cell.setOnClickListener(view -> {
            cell.vibrate();
            replace(calculation, text);
        });
        row.addView(cell, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, weight));
    }

    private void replace(Calculation calculation, String text) {
        InputConnection connection = service.getCurrentInputConnection();
        int length = calculation.text.length();
        CharSequence before = connection == null ? null : connection.getTextBeforeCursor(length, 0);
        // The text can be different since the result came.
        if (before != null && calculation.text.contentEquals(before)) {
            connection.beginBatchEdit();
            connection.finishComposingText();
            connection.deleteSurroundingText(length, 0);
            connection.commitText(text, 1);
            connection.endBatchEdit();
        }
        show(null);
    }
}
