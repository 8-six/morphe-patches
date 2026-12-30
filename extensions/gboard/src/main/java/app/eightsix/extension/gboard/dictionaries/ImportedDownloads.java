package app.eightsix.extension.gboard.dictionaries;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import app.eightsix.extension.gboard.dictionaries.DictionaryCatalog.Dictionary;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Answers the downloads of Gboard with the files that were imported. */
@SuppressWarnings("unused")
public final class ImportedDownloads {
    private static final String TAG = "ImportedDownloads";

    private static volatile DictionaryCatalog catalog;

    private ImportedDownloads() {
    }

    /** Called in place of the check for the internet permission, right before {@link #open}. */
    public static int checkPermission(Context context, String url) {
        try {
            catalog = DictionaryCatalog.get(context);
        } catch (IOException exception) {
            Log.e(TAG, "The catalog cannot be read", exception);
            return PackageManager.PERMISSION_DENIED;
        }
        return find(url) == null ? PackageManager.PERMISSION_DENIED : PackageManager.PERMISSION_GRANTED;
    }

    public static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = find(url);
        if (connection == null) throw new IOException("Not imported: " + url);
        return connection;
    }

    private static LocalConnection find(String url) {
        for (Dictionary dictionary : catalog.dictionaries) {
            boolean isManifest = url.contains("-perlang/" + dictionary.languageTag + ".json");
            if (!isManifest && !url.equals(dictionary.url) || !dictionary.file.exists()) continue;

            try {
                return new LocalConnection(new URL(url), isManifest ? dictionary.manifest : null, dictionary.file);
            } catch (IOException exception) {
                throw new IllegalArgumentException(url, exception);
            }
        }
        return null;
    }

    /** A connection whose answer is {@code text}, or the content of {@code file} if there is no text. */
    private static final class LocalConnection extends HttpURLConnection {
        private final byte[] text;
        private final File file;
        private InputStream body;
        private long offset;

        LocalConnection(URL url, String text, File file) {
            super(url);
            this.text = text == null ? null : text.getBytes(StandardCharsets.UTF_8);
            this.file = file;
        }

        @Override
        public void connect() throws IOException {
            if (connected) return;
            offset = requestedOffset();
            body = text == null ? new FileInputStream(file) : new ByteArrayInputStream(text);
            if (body.skip(offset) != offset) throw new IOException("Cannot resume at " + offset + ": " + url);
            responseCode = offset == 0 ? HTTP_OK : HTTP_PARTIAL;
            responseMessage = offset == 0 ? "OK" : "Partial Content";
            connected = true;
        }

        /** Gboard resumes a download with the header "Range: bytes=offset-". */
        private long requestedOffset() {
            String range = getRequestProperty("Range");
            return range == null ? 0 : Long.parseLong(range.substring("bytes=".length(), range.indexOf('-')));
        }

        @Override
        public int getResponseCode() throws IOException {
            connect();
            return responseCode;
        }

        @Override
        public String getHeaderField(String name) {
            if (!connected || !"Content-Length".equalsIgnoreCase(name)) return null;
            return String.valueOf((text == null ? file.length() : text.length) - offset);
        }

        @Override
        public InputStream getInputStream() throws IOException {
            connect();
            return body;
        }

        @Override
        public void disconnect() {
            try {
                if (body != null) body.close();
            } catch (IOException exception) {
                Log.w(TAG, "Cannot close " + url, exception);
            }
        }

        @Override
        public boolean usingProxy() {
            return false;
        }
    }
}
