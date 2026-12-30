package app.eightsix.extension.gboard.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.eightsix.extension.shared.PreferencePage;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.function.Consumer;

/** The part of the page that saves and restores a backup. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
public final class BackupSection {
    private static final String TAG = "Backup";
    private static final int SAVE = 10;
    private static final int RESTORE = 11;
    /** The user must be able to read the message before the process ends. */
    private static final int RESTART_MILLIS = 1500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The page can be made again while the user selects the file. */
    private static char[] password = new char[0];

    private BackupSection() {
    }

    public static void addTo(PreferencePage page) {
        PreferenceCategory category = page.category("Backup");
        add(page, category, "Save a backup", "Settings, clipboard and the words that you added", () ->
                askPassword(page.getActivity(), true, "Password", "You need it to restore the backup. If you leave it "
                        + "empty, any app that reads the file can read your clipboard.", entered -> {
                    password = entered;
                    String extension = entered.length == 0 ? ".zip" : ".backup";
                    open(page, new Intent(Intent.ACTION_CREATE_DOCUMENT)
                            .putExtra(Intent.EXTRA_TITLE, "gboard-" + LocalDate.now() + extension), SAVE);
                }));
        add(page, category, "Restore a backup", "Replaces the current settings, clipboard and words", () ->
                open(page, new Intent(Intent.ACTION_OPEN_DOCUMENT), RESTORE));
    }

    private static void add(PreferencePage page, PreferenceCategory category, String title, String summary,
                            Runnable onClick) {
        Preference preference = new Preference(page.getActivity());
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setOnPreferenceClickListener(clicked -> {
            onClick.run();
            return true;
        });
        category.addPreference(preference);
    }

    private static void open(PreferencePage page, Intent intent, int request) {
        try {
            page.startActivityForResult(
                    // The type of the file depends on the app that keeps it.
                    intent.addCategory(Intent.CATEGORY_OPENABLE)
                            .setType(request == SAVE ? "application/octet-stream" : "*/*"), request);
        } catch (ActivityNotFoundException exception) {
            toast(page.getActivity(), "There is no app to select files");
        }
    }

    public static void onActivityResult(Activity activity, int request, int result, Intent data) {
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (request == SAVE) save(activity.getApplicationContext(), uri);
        if (request == RESTORE) read(activity, uri);
    }

    private static void save(Context context, Uri uri) {
        char[] entered = password;
        password = new char[0];
        run(context, () -> {
            byte[] content = new Backup(context).create();
            byte[] file = entered.length == 0 ? content : BackupFile.encrypt(content, entered);
            try (OutputStream output = context.getContentResolver().openOutputStream(uri, "wt")) {
                if (output == null) throw new FileNotFoundException(uri.toString());
                output.write(file);
            }
            toast(context, "The backup is ready");
        });
    }

    private static void read(Activity activity, Uri uri) {
        Context context = activity.getApplicationContext();
        run(context, () -> {
            byte[] file;
            try (InputStream input = context.getContentResolver().openInputStream(uri)) {
                if (input == null) throw new FileNotFoundException(uri.toString());
                file = Backup.read(input);
            }
            MAIN.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (BackupFile.isEncrypted(file)) {
                    askPassword(activity, false, "Restore the backup?", "This replaces the current settings, "
                                    + "clipboard and words. Type the password of the backup.",
                            entered -> restore(context, file, entered));
                } else {
                    new AlertDialog.Builder(activity)
                            .setTitle("Restore the backup?")
                            .setMessage("This replaces the current settings, clipboard and words.")
                            .setPositiveButton("Restore", (dialog, button) -> restore(context, file, null))
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                }
            });
        });
    }

    private static void restore(Context context, byte[] file, char[] password) {
        run(context, () -> {
            new Backup(context).restore(password == null ? file : BackupFile.decrypt(file, password));
            toast(context, "The backup is restored. The keyboard starts again.");
            // Gboard still has the old data, and Android starts the keyboard again by itself.
            MAIN.postDelayed(() -> Process.killProcess(Process.myPid()), RESTART_MILLIS);
        });
    }

    private static void askPassword(Activity activity, boolean isNew, String title, String message,
                                    Consumer<char[]> next) {
        LinearLayout fields = new LinearLayout(activity);
        fields.setOrientation(LinearLayout.VERTICAL);
        int side = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        fields.setPadding(side, 0, side, 0);
        EditText first = addPassword(fields, "Password");
        // Nobody can open a backup with a mistake in the password.
        EditText second = isNew ? addPassword(fields, "The same password again") : first;
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setView(fields)
                .setPositiveButton(android.R.string.ok, (dialog, button) -> {
                    String entered = first.getText().toString();
                    if (entered.contentEquals(second.getText())) next.accept(entered.toCharArray());
                    else toast(activity, "The passwords are different");
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static EditText addPassword(LinearLayout fields, String hint) {
        EditText field = new EditText(fields.getContext());
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        field.setHint(hint);
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        fields.addView(field);
        return field;
    }

    private interface Task {
        void run() throws IOException;
    }

    private static void run(Context context, Task task) {
        new Thread(() -> {
            try {
                task.run();
            } catch (BackupFile.WrongPasswordException exception) {
                toast(context, exception.getMessage());
            } catch (IOException | SecurityException exception) {
                Log.e(TAG, "The backup failed", exception);
                toast(context, "The backup failed: " + exception.getMessage());
            }
        }, TAG).start();
    }

    private static void toast(Context context, String text) {
        MAIN.post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }
}
