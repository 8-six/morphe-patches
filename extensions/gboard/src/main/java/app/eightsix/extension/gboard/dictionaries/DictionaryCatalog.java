package app.eightsix.extension.gboard.dictionaries;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** The dictionaries of Google for this version of Gboard, and which of them are imported. */
final class DictionaryCatalog {
    private static final String ASSET = "eightsix/dictionaries.json";

    private static DictionaryCatalog instance;

    final List<Dictionary> dictionaries;
    final File directory;

    private DictionaryCatalog(List<Dictionary> dictionaries, File directory) {
        this.dictionaries = dictionaries;
        this.directory = directory;
    }

    static synchronized DictionaryCatalog get(Context context) throws IOException {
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
        } catch (JSONException exception) {
            throw new IOException(ASSET, exception);
        }
        return new DictionaryCatalog(dictionaries, directory);
    }

    private static String readText(InputStream input) throws IOException {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        byte[] buffer = new byte[1 << 16];
        for (int count; (count = input.read(buffer)) != -1; ) text.write(buffer, 0, count);
        return text.toString("UTF-8");
    }

    static final class Dictionary {
        final String languageTag;
        final String url;
        final long downloadSize;
        final String sha256;
        /** What Gboard downloads before the dictionary itself. */
        final String manifest;
        /** Exists once the dictionary is imported. */
        final File file;

        private Dictionary(String languageTag, JSONObject manifest, File directory) throws JSONException {
            this.languageTag = languageTag;
            this.url = manifest.getString("url");
            this.downloadSize = manifest.getLong("downloadsize");
            this.sha256 = manifest.getString("downloadedsha256");
            this.manifest = manifest.toString();
            this.file = new File(directory, sha256);
        }
    }
}
