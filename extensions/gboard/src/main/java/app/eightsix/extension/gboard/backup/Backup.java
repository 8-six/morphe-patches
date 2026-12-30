package app.eightsix.extension.gboard.backup;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import app.eightsix.extension.gboard.groups.GroupSettings;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/** Reads and writes the settings, the clipboard, the words that the user added and the themes that the user made. */
final class Backup {
    private static final int FORMAT = 1;
    private static final String DESCRIPTION = "backup.json";
    private static final String SETTINGS = "settings.json";
    private static final String PATCH_SETTINGS = "patch_settings.json";
    private static final String DATABASES = "databases/";
    private static final String FILES = "files/";
    private static final String CLIPBOARD_IMAGES = "clipboard_image/";
    /** An entry with a different name must not replace a file of Gboard. */
    private static final Pattern FILE = Pattern.compile(FILES + "(" + CLIPBOARD_IMAGES + "|user_theme_)[\\w.-]*\\w");
    private static final String CLIPBOARD = "gboard_clipboard.db";
    private static final String[] DATABASE_NAMES = {CLIPBOARD, "PersonalDictionary.db"};
    /** The changes that are not in the database file yet. */
    private static final String[] DATABASE_PARTS = {"", "-wal", "-journal"};

    private final Context context;

    Backup(Context context) {
        this.context = context.getApplicationContext();
    }

    private SharedPreferences settings() {
        return context.createDeviceProtectedStorageContext()
                .getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private SharedPreferences patchSettings() {
        return context.getSharedPreferences(GroupSettings.FILE, Context.MODE_PRIVATE);
    }

    byte[] create() throws IOException {
        ByteArrayOutputStream file = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(file)) {
            JSONObject versions = new JSONObject();
            for (String name : DATABASE_NAMES) {
                File database = context.getDatabasePath(name);
                if (database.exists()) versions.put(name, addDatabase(zip, database));
            }
            add(zip, DESCRIPTION, json(new JSONObject()
                    .put("format", FORMAT)
                    .put("package", context.getPackageName())
                    .put("databases", versions)));
            add(zip, SETTINGS, json(SavedPreferences.read(settings())));
            add(zip, PATCH_SETTINGS, json(SavedPreferences.read(patchSettings())));
            addFiles(zip, "");
            addFiles(zip, CLIPBOARD_IMAGES);
        } catch (JSONException exception) {
            throw new IOException(exception);
        }
        return file.toByteArray();
    }

    private void addFiles(ZipOutputStream zip, String directory) throws IOException {
        File[] files = new File(context.getFilesDir(), directory).listFiles(File::isFile);
        if (files == null) return;
        for (File file : files) {
            String name = FILES + directory + file.getName();
            if (FILE.matcher(name).matches()) add(zip, name, Files.readAllBytes(file.toPath()));
        }
    }

    /** Returns the version of the tables. The transaction stops Gboard from writing during the copy. */
    private static int addDatabase(ZipOutputStream zip, File file) throws IOException {
        try (SQLiteDatabase database = open(file)) {
            database.beginTransactionNonExclusive();
            try {
                for (String part : DATABASE_PARTS) {
                    File partFile = new File(file.getPath() + part);
                    if (partFile.length() > 0) {
                        add(zip, DATABASES + partFile.getName(), Files.readAllBytes(partFile.toPath()));
                    }
                }
                return database.getVersion();
            } finally {
                database.endTransaction();
            }
        } catch (SQLiteException exception) {
            throw new IOException(exception);
        }
    }

    private static SQLiteDatabase open(File file) {
        return SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READWRITE);
    }

    /** Changes nothing if the file is not a backup. The process must end after it, because it has the old data. */
    void restore(byte[] file) throws IOException {
        Map<String, byte[]> entries = entries(file);
        try {
            JSONObject description = parse(entries, DESCRIPTION);
            if (description.getInt("format") > FORMAT) throw new IOException("The backup is from a newer patch");
            JSONObject settings = parse(entries, SETTINGS);
            JSONObject patchSettings = parse(entries, PATCH_SETTINGS);

            File directory = Files.createTempDirectory(context.getNoBackupFilesDir().toPath(), "restore").toFile();
            try {
                prepareDatabases(entries, description, directory);
                SavedPreferences.write(settings, settings());
                SavedPreferences.write(patchSettings, patchSettings());
                replaceDatabases(directory);
                replaceFiles(entries);
            } finally {
                File[] rest = directory.listFiles();
                if (rest != null) for (File part : rest) part.delete();
                directory.delete();
            }
        } catch (JSONException | NumberFormatException exception) {
            throw new IOException(exception);
        }
    }

    private void prepareDatabases(Map<String, byte[]> entries, JSONObject description, File directory)
            throws IOException, JSONException {
        for (String name : DATABASE_NAMES) {
            if (!entries.containsKey(DATABASES + name)) continue;
            for (String part : DATABASE_PARTS) {
                byte[] content = entries.get(DATABASES + name + part);
                if (content != null) Files.write(new File(directory, name + part).toPath(), content);
            }
            File current = context.getDatabasePath(name);
            try (SQLiteDatabase database = open(new File(directory, name))) {
                if (current.exists()) {
                    try (SQLiteDatabase installed = open(current)) {
                        // An older Gboard cannot read newer tables.
                        if (database.getVersion() > installed.getVersion()) {
                            throw new IOException("The backup is from a newer Gboard");
                        }
                    }
                }
                String oldPackage = description.getString("package");
                if (name.equals(CLIPBOARD) && !oldPackage.equals(context.getPackageName())) {
                    database.execSQL("UPDATE clips SET uri = replace(uri, ?, ?) WHERE uri IS NOT NULL",
                            new Object[]{"//" + oldPackage + ".", "//" + context.getPackageName() + "."});
                }
            } catch (SQLiteException exception) {
                throw new IOException(exception);
            }
        }
    }

    private void replaceDatabases(File directory) throws IOException {
        for (String name : DATABASE_NAMES) {
            if (!new File(directory, name).exists()) continue;
            File target = context.getDatabasePath(name);
            target.getParentFile().mkdirs();
            for (String part : new String[]{"-wal", "-shm", "-journal", ""}) {
                File current = new File(target.getPath() + part);
                File restored = new File(directory, name + part);
                current.delete();
                if (restored.exists()) {
                    Files.move(restored.toPath(), current.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private void replaceFiles(Map<String, byte[]> entries) throws IOException {
        new File(context.getFilesDir(), CLIPBOARD_IMAGES).mkdirs();
        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            if (!FILE.matcher(entry.getKey()).matches()) continue;
            String name = entry.getKey().substring(FILES.length());
            Files.write(new File(context.getFilesDir(), name).toPath(), entry.getValue());
        }
    }

    private static Map<String, byte[]> entries(byte[] file) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(file))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) entries.put(entry.getName(), read(zip));
        }
        return entries;
    }

    static byte[] read(InputStream input) throws IOException {
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        byte[] buffer = new byte[1 << 16];
        for (int count; (count = input.read(buffer)) != -1; ) content.write(buffer, 0, count);
        return content.toByteArray();
    }

    private static JSONObject parse(Map<String, byte[]> entries, String name) throws IOException, JSONException {
        byte[] content = entries.get(name);
        if (content == null) throw new IOException("This is not a backup of Gboard");
        return new JSONObject(new String(content, StandardCharsets.UTF_8));
    }

    private static byte[] json(JSONObject object) throws JSONException {
        return object.toString(2).getBytes(StandardCharsets.UTF_8);
    }

    private static void add(ZipOutputStream zip, String name, byte[] content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content);
        zip.closeEntry();
    }
}
