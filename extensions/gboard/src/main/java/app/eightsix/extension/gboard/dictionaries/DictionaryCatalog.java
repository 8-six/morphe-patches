package app.eightsix.extension.gboard.dictionaries;

import android.content.Context;

import app.eightsix.extension.gboard.downloads.GoogleFiles;
import app.eightsix.extension.gboard.downloads.LocalConnection;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/** The dictionaries of Google for this version of Gboard, and which of them are on the phone. */
public final class DictionaryCatalog {
    private static final String ASSET = "eightsix/dictionaries.json";

    private static DictionaryCatalog instance;

    final List<Dictionary> dictionaries;
    final File directory;

    private DictionaryCatalog(List<Dictionary> dictionaries, File directory) {
        this.dictionaries = dictionaries;
        this.directory = directory;
    }

    public static synchronized DictionaryCatalog get(Context context) throws IOException {
        if (instance == null) instance = read(context);
        return instance;
    }

    private static DictionaryCatalog read(Context context) throws IOException {
        File directory = new File(context.getFilesDir(), "imported_dictionaries");
        List<Dictionary> dictionaries = new ArrayList<>();
        try (InputStream input = context.getAssets().open(ASSET)) {
            JSONObject manifests = new JSONObject(readText(input));
            for (Iterator<String> tags = manifests.keys(); tags.hasNext(); ) {
                String tag = tags.next();
                dictionaries.add(new Dictionary(tag, manifests.getJSONObject(tag), directory));
            }
        } catch (FileNotFoundException exception) {
            // The patch "Download dictionaries" adds the file.
        } catch (JSONException exception) {
            throw new IOException(ASSET, exception);
        }
        return new DictionaryCatalog(dictionaries, directory);
    }

    /** Returns null if the file is not on the phone. */
    public HttpURLConnection find(String url) throws IOException {
        for (Dictionary dictionary : dictionaries) {
            boolean isManifest = url.contains("-perlang/" + dictionary.languageTag + ".json");
            if (!isManifest && !url.equals(dictionary.url) || !dictionary.file.exists()) continue;
            return isManifest
                    ? new LocalConnection(url, dictionary.manifest)
                    : new LocalConnection(url, dictionary.file);
        }
        return null;
    }

    void download(Dictionary dictionary) throws IOException {
        try (InputStream input = GoogleFiles.open(dictionary.url)) {
            if (add(input) != dictionary) throw new IOException("The file is not the one of the catalog");
        }
    }

    private static String readText(InputStream input) throws IOException {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        byte[] buffer = new byte[1 << 16];
        for (int count; (count = input.read(buffer)) != -1; ) text.write(buffer, 0, count);
        return text.toString("UTF-8");
    }

    /** Keeps the file, and returns its dictionary. Returns null if the file is not a dictionary of this version. */
    Dictionary add(InputStream input) throws IOException {
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Cannot create " + directory);

        File copy = File.createTempFile("import", null, directory);
        try {
            String sha256 = copyAndHash(input, copy);
            for (Dictionary dictionary : dictionaries) {
                // The name of a file can be different, so only its content tells the language.
                if (!dictionary.sha256.equals(sha256)) continue;
                if (!copy.renameTo(dictionary.file)) throw new IOException("Cannot create " + dictionary.file);
                return dictionary;
            }
            return null;
        } finally {
            // Nothing is left of it after the rename.
            copy.delete();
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

    static final class Dictionary {
        final String languageTag;
        final String url;
        final long downloadSize;
        final String sha256;
        /** What Gboard downloads before the dictionary itself. */
        final String manifest;
        /** Exists once the dictionary is on the phone. */
        final File file;

        private Dictionary(String languageTag, JSONObject manifest, File directory) throws JSONException {
            this.languageTag = languageTag;
            this.url = manifest.getString("url");
            this.downloadSize = manifest.getLong("downloadsize");
            this.sha256 = manifest.getString("downloadedsha256");
            this.manifest = manifest.toString();
            this.file = new File(directory, sha256);
        }

        String displayName() {
            return Locale.forLanguageTag(languageTag).getDisplayName();
        }
    }
}
