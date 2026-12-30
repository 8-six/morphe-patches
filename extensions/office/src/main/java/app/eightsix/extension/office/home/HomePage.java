package app.eightsix.extension.office.home;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import app.eightsix.extension.office.groups.GroupsPage;
import app.eightsix.extension.office.home.RecentFiles.RecentFile;
import app.eightsix.extension.shared.PathIcon;
import app.eightsix.extension.shared.SettingsPage;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The first page of the app. The original one needs a Google account. */
@SuppressWarnings({"deprecation", "unused"}) // The apps have their own copy of AndroidX, under other names.
public final class HomePage extends PreferenceFragment {
    private static final String TAG = "HomePage";
    private static final String PAGE = "app.eightsix.HOME";
    private static final String EXTRA_NEW = "app.eightsix.NEW";

    private static final int OPEN = 1;
    private static final int CREATE = 2;

    private final FileKind kind = FileKind.ofApp();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private RecentFiles recentFiles;
    private PreferenceCategory list;

    /** Called when an activity that needs an account is created. */
    public static void open(Activity activity) {
        start(activity, false);
    }

    /** Called when an activity that makes a file in Google Drive is created. */
    public static void openNew(Activity activity) {
        start(activity, true);
    }

    private static void start(Activity activity, boolean isNew) {
        activity.startActivity(SettingsPage.intent(activity, PAGE)
                .putExtra(EXTRA_NEW, isNew)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        activity.finish();
    }

    /** Called when the activity is created. Returns false if it was not opened for this page. */
    public static boolean show(Activity activity) {
        return SettingsPage.show(activity, PAGE, FileKind.ofApp().title, HomePage::new);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recentFiles = new RecentFiles(getActivity().getContentResolver(), kind);
        setPreferenceScreen(getPreferenceManager().createPreferenceScreen(getActivity()));
        list = new PreferenceCategory(getActivity());
        list.setTitle("Recent");
        getPreferenceScreen().addPreference(list);
        if (hasConnectedGroups()) addSettings();
        if (savedInstanceState == null && getActivity().getIntent().getBooleanExtra(EXTRA_NEW, false)) create();
    }

    /** The patch "Connected groups" changes the result. */
    private static boolean hasConnectedGroups() {
        return false;
    }

    private void addSettings() {
        PreferenceCategory settings = new PreferenceCategory(getActivity());
        settings.setTitle("Settings");
        getPreferenceScreen().addPreference(settings);
        Preference groups = new Preference(getActivity());
        groups.setTitle("Connected groups");
        groups.setSummary("The format bar of the editor");
        groups.setIntent(GroupsPage.intent(getActivity()));
        settings.addPreference(groups);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (getActivity().getActionBar() != null) getActivity().getActionBar().hide();
        LinearLayout page = new LinearLayout(getActivity());
        page.setOrientation(LinearLayout.VERTICAL);
        // Newer versions draw the page behind the bars of the system.
        page.setFitsSystemWindows(true);

        TextView title = new TextView(getActivity(), null, 0, android.R.style.TextAppearance_DeviceDefault_Large);
        title.setText(kind.title);
        title.setTextSize(36);
        title.setPadding(dp(28), dp(48), dp(28), dp(16));
        title.setAccessibilityHeading(true);
        page.addView(title);

        View files = super.onCreateView(inflater, page, savedInstanceState);
        page.addView(files, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        page.addView(buttons());
        return page;
    }

    private View buttons() {
        LinearLayout buttons = new LinearLayout(getActivity());
        buttons.setPadding(dp(16), dp(8), dp(16), dp(24));
        View open = new ConnectedButton(getActivity(), "Open", true, false);
        open.setOnClickListener(view -> open());
        buttons.addView(open, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 2));
        View create = new ConnectedButton(getActivity(), "New", false, true);
        create.setOnClickListener(view -> create());
        LayoutParams createSize = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 3);
        createSize.setMarginStart(dp(2));
        buttons.addView(create, createSize);
        return buttons;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ListView files = view.findViewById(android.R.id.list);
        files.setOnItemLongClickListener((parent, row, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (!(item instanceof Preference) || ((Preference) item).getKey() == null) return false;
            askToRemove((Preference) item);
            return true;
        });
    }

    /** The user can come back from the editor, which changed a file. */
    @Override
    public void onStart() {
        super.onStart();
        worker.execute(() -> {
            List<RecentFile> files = recentFiles.load();
            Activity activity = getActivity();
            if (activity != null) activity.runOnUiThread(() -> showFiles(files));
        });
    }

    @Override
    public void onDestroy() {
        worker.shutdown();
        super.onDestroy();
    }

    private void showFiles(List<RecentFile> files) {
        if (getActivity() == null) return;
        list.removeAll();
        for (RecentFile file : files) {
            Preference entry = new Preference(getActivity());
            entry.setKey(file.uri.toString());
            entry.setPersistent(false);
            entry.setIcon(new PathIcon(getActivity(), kind.icon()));
            entry.setTitle(file.name);
            entry.setSummary(DateUtils.formatDateTime(getActivity(), file.modified,
                    DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH));
            entry.setOnPreferenceClickListener(preference -> {
                edit(file.uri);
                return true;
            });
            list.addPreference(entry);
        }
        if (files.isEmpty()) {
            Preference empty = new Preference(getActivity());
            empty.setTitle("No files yet");
            empty.setSummary("The files that you open or make here show in this list. They stay on the phone.");
            empty.setSelectable(false);
            list.addPreference(empty);
        }
    }

    private void askToRemove(Preference entry) {
        new AlertDialog.Builder(getActivity())
                .setTitle(entry.getTitle())
                .setMessage("Remove the file from this list? The file stays on the phone.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Remove", (dialog, button) -> {
                    recentFiles.remove(Uri.parse(entry.getKey()));
                    onStart();
                })
                .show();
    }

    private void open() {
        select(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, kind.types), OPEN);
    }

    private void create() {
        select(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .setType(kind.types[0])
                .putExtra(Intent.EXTRA_TITLE, kind.newFileName), CREATE);
    }

    private void select(Intent intent, int request) {
        try {
            startActivityForResult(intent.addCategory(Intent.CATEGORY_OPENABLE), request);
        } catch (ActivityNotFoundException exception) {
            Log.e(TAG, "There is no app for files", exception);
            Toast.makeText(getActivity(), "There is no app for files on this phone", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onActivityResult(int request, int result, Intent data) {
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri file = data.getData();
        if (request == CREATE) {
            // The mode empties the file, because the user can select one that exists.
            try (OutputStream output = getActivity().getContentResolver().openOutputStream(file, "wt")) {
                BlankFile.write(kind, output);
            } catch (IOException exception) {
                Log.e(TAG, "Cannot write the new file", exception);
                Toast.makeText(getActivity(), "The file cannot be made there", Toast.LENGTH_LONG).show();
                return;
            }
        }
        edit(file);
    }

    private void edit(Uri file) {
        recentFiles.add(file);
        startActivity(new Intent(Intent.ACTION_VIEW)
                .setDataAndType(file, getActivity().getContentResolver().getType(file))
                .setPackage(getActivity().getPackageName())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION));
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }
}
