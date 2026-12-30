package app.eightsix.extension.gboard.dictionaries;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.Formatter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import app.eightsix.extension.gboard.dictionaries.DictionaryCatalog.Dictionary;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The page that lists the dictionaries, opens their downloads in the browser and imports the files. */
@SuppressWarnings({"deprecation", "unused"}) // Gboard has its own copy of AndroidX, under other names.
public final class DictionariesPage extends Fragment {
    private static final String TAG = "DictionariesPage";
    private static final String ACTION = "app.eightsix.DICTIONARIES";
    private static final int PICK_FILES = 1;

    private DictionaryCatalog catalog;
    private ArrayAdapter<Dictionary> list;
    private String query = "";
    private volatile boolean hasImported;

    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        if (!ACTION.equals(activity.getIntent().getAction())) return false;

        // The theme of the activity is translucent and has no title.
        activity.setTheme(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        activity.setTitle("Dictionary downloads");
        int nightMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && nightMode == Configuration.UI_MODE_NIGHT_YES;
        // The theme does not set the color of the icons in the status bar.
        if (!isNight) {
            activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        if (activity.getFragmentManager().findFragmentByTag(TAG) == null) {
            activity.getFragmentManager().beginTransaction()
                    .add(android.R.id.content, new DictionariesPage(), TAG)
                    .commit();
        }
        return true;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Context context = getActivity();
        try {
            catalog = DictionaryCatalog.get(context);
        } catch (IOException exception) {
            throw new IllegalStateException("The catalog is part of the app", exception);
        }

        TextView help = new TextView(context);
        help.setText("1. Tap a language to open its file in the browser.\n"
                + "2. If the browser shows it as text, download the page from the menu of the browser.\n"
                + "3. Import the file here.");

        Button importButton = new Button(context);
        importButton.setText("Import files");
        importButton.setOnClickListener(view -> pickFiles());

        EditText search = new EditText(context);
        search.setHint("Search languages");
        search.setSingleLine();
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                query = text.toString().trim().toLowerCase(Locale.getDefault());
                refresh();
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        list = new ArrayAdapter<Dictionary>(context, android.R.layout.simple_list_item_2, android.R.id.text1) {
            @Override
            public View getView(int position, View recycled, ViewGroup parent) {
                View row = super.getView(position, recycled, parent);
                Dictionary dictionary = getItem(position);
                String size = Formatter.formatShortFileSize(getContext(), dictionary.downloadSize);
                ((TextView) row.findViewById(android.R.id.text1)).setText(displayName(dictionary));
                ((TextView) row.findViewById(android.R.id.text2)).setText(
                        dictionary.languageTag + " · " + (dictionary.file.exists() ? "Imported" : size));
                return row;
            }
        };
        refresh();

        ListView languages = new ListView(context);
        languages.setAdapter(list);
        languages.setOnItemClickListener((parent, row, position, id) -> openInBrowser(list.getItem(position)));

        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setFitsSystemWindows(true);
        int margin = Math.round(16 * getResources().getDisplayMetrics().density);
        for (View view : new View[]{help, importButton, search}) {
            LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            layout.setMargins(margin, margin / 2, margin, 0);
            page.addView(view, layout);
        }
        page.addView(languages, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return page;
    }

    private void refresh() {
        List<Dictionary> matches = new ArrayList<>();
        for (Dictionary dictionary : catalog.dictionaries) {
            String name = displayName(dictionary).toLowerCase(Locale.getDefault());
            String tag = dictionary.languageTag.toLowerCase(Locale.ROOT);
            if (name.contains(query) || tag.contains(query)) matches.add(dictionary);
        }
        matches.sort((left, right) -> {
            int byLanguageOfPhone = Boolean.compare(isLanguageOfPhone(right), isLanguageOfPhone(left));
            return byLanguageOfPhone != 0 ? byLanguageOfPhone
                    : displayName(left).compareToIgnoreCase(displayName(right));
        });

        list.setNotifyOnChange(false);
        list.clear();
        list.addAll(matches);
        list.notifyDataSetChanged();
    }

    private boolean isLanguageOfPhone(Dictionary dictionary) {
        String language = Locale.forLanguageTag(dictionary.languageTag).getLanguage();
        android.os.LocaleList locales = getResources().getConfiguration().getLocales();
        for (int index = 0; index < locales.size(); index++) {
            if (locales.get(index).getLanguage().equals(language)) return true;
        }
        return false;
    }

    private static String displayName(Dictionary dictionary) {
        return Locale.forLanguageTag(dictionary.languageTag).getDisplayName();
    }

    private void openInBrowser(Dictionary dictionary) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(dictionary.url)));
        } catch (ActivityNotFoundException exception) {
            toast("There is no browser");
        }
    }

    private void pickFiles() {
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                // The type of the file depends on the browser.
                .setType("*/*")
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try {
            startActivityForResult(picker, PICK_FILES);
        } catch (ActivityNotFoundException exception) {
            toast("There is no app to pick files");
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != PICK_FILES || resultCode != Activity.RESULT_OK || data == null) return;

        List<Uri> files = new ArrayList<>();
        ClipData several = data.getClipData();
        if (several == null) {
            files.add(data.getData());
        } else {
            for (int index = 0; index < several.getItemCount(); index++) files.add(several.getItemAt(index).getUri());
        }

        Activity activity = getActivity();
        new Thread(() -> {
            for (Uri file : files) {
                String result = importFile(activity, file);
                activity.runOnUiThread(() -> toast(result));
            }
            activity.runOnUiThread(this::refresh);
        }, TAG).start();
    }

    /** Gboard only looks for dictionaries when it starts, and Android starts the keyboard again by itself. */
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (hasImported && getActivity().isFinishing()) Process.killProcess(Process.myPid());
    }

    /** Copies the file next to the others, and returns what to tell about it. */
    private String importFile(Context context, Uri uri) {
        File copy = null;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (!catalog.directory.isDirectory() && !catalog.directory.mkdirs()) {
                throw new IOException("Cannot create " + catalog.directory);
            }
            copy = File.createTempFile("import", null, catalog.directory);
            String sha256 = copyAndHash(input, copy);

            for (Dictionary dictionary : catalog.dictionaries) {
                // The name of the file is up to the browser, so only its content tells the language.
                if (!dictionary.sha256.equals(sha256)) continue;
                if (!copy.renameTo(dictionary.file)) throw new IOException("Cannot create " + dictionary.file);
                hasImported = true;
                return displayName(dictionary) + " is imported";
            }
            return "This is not a dictionary of this version, or the download is incomplete";
        } catch (IOException | SecurityException exception) {
            Log.e(TAG, "Cannot import " + uri, exception);
            return "The file cannot be read";
        } finally {
            // Nothing is left of it after the rename.
            if (copy != null) copy.delete();
        }
    }

    private static String copyAndHash(InputStream input, File target) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new AssertionError("Every Android has SHA-256", exception);
        }
        try (OutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[1 << 16];
            for (int count; (count = input.read(buffer)) != -1; ) {
                output.write(buffer, 0, count);
                digest.update(buffer, 0, count);
            }
        }
        StringBuilder hexadecimal = new StringBuilder();
        for (byte value : digest.digest()) hexadecimal.append(String.format(Locale.ROOT, "%02x", value));
        return hexadecimal.toString();
    }

    private void toast(String text) {
        if (getActivity() != null) Toast.makeText(getActivity(), text, Toast.LENGTH_LONG).show();
    }
}
