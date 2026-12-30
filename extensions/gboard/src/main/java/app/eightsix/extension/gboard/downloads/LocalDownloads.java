package app.eightsix.extension.gboard.downloads;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import app.eightsix.extension.gboard.dictionaries.DictionaryCatalog;
import app.eightsix.extension.gboard.themes.ImageThemes;

import java.io.IOException;
import java.net.HttpURLConnection;

/** Answers the downloads of Gboard with the files that the user downloaded before. */
@SuppressWarnings("unused") // Only the patched app calls the methods.
public final class LocalDownloads {
    private static final String TAG = "LocalDownloads";

    private static volatile Context context;

    private LocalDownloads() {
    }

    /** Called in place of the check for the internet permission, right before {@link #open}. */
    public static int checkPermission(Context context, String url) {
        LocalDownloads.context = context;
        try {
            return find(url) == null ? PackageManager.PERMISSION_DENIED : PackageManager.PERMISSION_GRANTED;
        } catch (IOException exception) {
            Log.e(TAG, "Cannot read the files on the phone", exception);
            return PackageManager.PERMISSION_DENIED;
        }
    }

    public static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = find(url);
        if (connection == null) throw new IOException("Not on the phone: " + url);
        return connection;
    }

    private static HttpURLConnection find(String url) throws IOException {
        HttpURLConnection theme = new ImageThemes(context).find(url);
        return theme == null ? DictionaryCatalog.get(context).find(url) : theme;
    }
}
