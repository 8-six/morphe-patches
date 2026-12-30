package app.eightsix.extension.gboard.dictionaries;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.os.Process;
import android.preference.Preference;
import android.preference.PreferenceCategory;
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
import app.eightsix.extension.shared.PreferencePage;
import app.eightsix.extension.shared.SettingsPage;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** The page that lists the dictionaries, downloads them and imports files. */
@SuppressWarnings({"deprecation", "unused"}) // Gboard has its own copy of AndroidX, under other names.
public final class DictionariesPage extends Fragment {
    private static final String TAG = "DictionariesPage";
    private static final String ACTION = "app.eightsix.DICTIONARIES";
    private static final int PICK_FILES = 1;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final Set<Dictionary> downloads = new HashSet<>();
    /** Android needs some time to find each name, so the search does not ask for it again. */
    private final Map<Dictionary, String> names = new HashMap<>();
    /** All dictionaries, in the order of the page. */
    private final List<Dictionary> sorted = new ArrayList<>();
    private Context context;
    private DictionaryCatalog catalog;
    private ArrayAdapter<Dictionary> list;
    private String query = "";
    private volatile boolean hasNew;
    private boolean isImporting;
    private boolean isClosed;

    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, ACTION, "Dictionaries", DictionariesPage::new);
    }

    /** Adds the entry that opens this page. */
    public static void addTo(PreferencePage page, PreferenceCategory category) {
        Preference entry = new Preference(page.getActivity());
        entry.setTitle("Dictionaries");
        entry.setSummary(summary(page.getActivity()));
        entry.setIntent(SettingsPage.intent(page.getActivity(), ACTION));
        category.addPreference(entry);
    }

    private static String summary(Context context) {
        List<String> names = new ArrayList<>();
        for (Dictionary dictionary : catalog(context).dictionaries) {
            if (dictionary.file.exists()) names.add(dictionary.displayName());
        }
        return names.isEmpty() ? "Download the words of a language" : "On the phone: " + String.join(", ", names);
    }

    private static DictionaryCatalog catalog(Context context) {
        try {
            return DictionaryCatalog.get(context);
        } catch (IOException exception) {
            throw new IllegalStateException("The catalog is part of the app", exception);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // A download continues after a rotation.
        setRetainInstance(true);
        context = getActivity().getApplicationContext();
        catalog = catalog(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Context context = getActivity();
        TextView help = new TextView(context);
        help.setText("Select a language to download its dictionary from Google. You can also import a file that is on "
                + "the phone.");

        Button importButton = new Button(context, null, 0, android.R.style.Widget_DeviceDefault_Button_Colored);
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
                ((TextView) row.findViewById(android.R.id.text1)).setText(names.get(dictionary));
                ((TextView) row.findViewById(android.R.id.text2)).setText(
                        dictionary.languageTag + " · " + state(dictionary));
                return row;
            }
        };
        sort();
        refresh();

        ListView languages = new ListView(context);
        languages.setId(android.R.id.list);
        languages.setAdapter(list);
        languages.setOnItemClickListener((parent, row, position, id) -> download(list.getItem(position)));

        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        int margin = Math.round(24 * getResources().getDisplayMetrics().density);
        for (View view : new View[]{help, importButton, search}) {
            LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            layout.setMargins(margin, margin / 2, margin, 0);
            page.addView(view, layout);
        }
        page.addView(languages, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return page;
    }

    private String state(Dictionary dictionary) {
        if (dictionary.file.exists()) return "On the phone";
        if (downloads.contains(dictionary)) return "Downloading…";
        return Formatter.formatShortFileSize(context, dictionary.downloadSize);
    }

    /** The languages of the phone are first. The language of the names can change with each new view. */
    private void sort() {
        names.clear();
        sorted.clear();
        List<Dictionary> others = new ArrayList<>();
        Set<String> languagesOfPhone = languagesOfPhone();
        for (Dictionary dictionary : catalog.dictionaries) {
            names.put(dictionary, dictionary.displayName());
            String language = Locale.forLanguageTag(dictionary.languageTag).getLanguage();
            (languagesOfPhone.contains(language) ? sorted : others).add(dictionary);
        }
        Comparator<Dictionary> byName = Comparator.comparing(names::get, String.CASE_INSENSITIVE_ORDER);
        sorted.sort(byName);
        others.sort(byName);
        sorted.addAll(others);
    }

    private Set<String> languagesOfPhone() {
        Set<String> languages = new HashSet<>();
        LocaleList locales = getResources().getConfiguration().getLocales();
        for (int index = 0; index < locales.size(); index++) languages.add(locales.get(index).getLanguage());
        return languages;
    }

    private void refresh() {
        List<Dictionary> matches = new ArrayList<>();
        for (Dictionary dictionary : sorted) {
            String name = names.get(dictionary).toLowerCase(Locale.getDefault());
            String tag = dictionary.languageTag.toLowerCase(Locale.ROOT);
            if (name.contains(query) || tag.contains(query)) matches.add(dictionary);
        }

        list.setNotifyOnChange(false);
        list.clear();
        list.addAll(matches);
        list.notifyDataSetChanged();
    }

    private void download(Dictionary dictionary) {
        if (dictionary.file.exists() || !downloads.add(dictionary)) return;

        list.notifyDataSetChanged();
        new Thread(() -> {
            String result;
            try {
                catalog.download(dictionary);
                hasNew = true;
                result = dictionary.displayName() + " is ready";
            } catch (IOException exception) {
                Log.e(TAG, "Cannot download " + dictionary.url, exception);
                result = "The download failed";
            }
            finish(result, () -> downloads.remove(dictionary));
        }, TAG).start();
    }

    private void finish(String result, Runnable change) {
        MAIN.post(() -> {
            change.run();
            list.notifyDataSetChanged();
            toast(result);
            restartIfClosed();
        });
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

        isImporting = true;
        new Thread(() -> {
            for (int index = 0; index < files.size(); index++) {
                boolean isLast = index == files.size() - 1;
                finish(importFile(files.get(index)), () -> isImporting = !isLast);
            }
        }, TAG).start();
    }

    /** Returns what to tell about the file. */
    private String importFile(Uri uri) {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            Dictionary dictionary = catalog.add(input);
            if (dictionary == null) return "This is not a dictionary of this version, or the file is incomplete";
            hasNew = true;
            return dictionary.displayName() + " is ready";
        } catch (IOException | SecurityException exception) {
            Log.e(TAG, "Cannot import " + uri, exception);
            return "The file cannot be read";
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isClosed = true;
        restartIfClosed();
    }

    /** Gboard only looks for dictionaries when it starts, and Android starts the keyboard again by itself. */
    private void restartIfClosed() {
        if (isClosed && hasNew && downloads.isEmpty() && !isImporting) Process.killProcess(Process.myPid());
    }

    private void toast(String text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }
}
