package app.eightsix.extension.office.home;

import android.content.ContentResolver;
import android.content.Intent;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract.Document;
import android.util.Log;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The files that the user opened. Android keeps the list, because it is the list of the files that the app can read. */
final class RecentFiles {
    private static final String TAG = "RecentFiles";
    private static final int MAX_FILES = 50;
    private static final int READ_AND_WRITE =
            Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    private final ContentResolver resolver;
    private final FileKind kind;

    RecentFiles(ContentResolver resolver, FileKind kind) {
        this.resolver = resolver;
        this.kind = kind;
    }

    /** Puts the file at the start of the list. */
    void add(Uri file) {
        try {
            resolver.takePersistableUriPermission(file, READ_AND_WRITE);
        } catch (SecurityException exception) {
            // Some apps give a file only once, or only to read.
            Log.i(TAG, "The file does not stay in the list", exception);
        }
    }

    void remove(Uri file) {
        resolver.releasePersistableUriPermission(file, READ_AND_WRITE);
    }

    /** Asks the apps that have the files, which can take some time. */
    List<RecentFile> load() {
        List<UriPermission> permissions = new ArrayList<>(resolver.getPersistedUriPermissions());
        permissions.sort(Comparator.comparingLong(UriPermission::getPersistedTime).reversed());
        List<RecentFile> files = new ArrayList<>();
        for (UriPermission permission : permissions) {
            RecentFile file = read(permission.getUri());
            if (file != null) files.add(file);
            if (files.size() == MAX_FILES) break;
        }
        return files;
    }

    /** Returns null if the file is gone, or if the editor uses it for a different purpose, such as an image. */
    private RecentFile read(Uri uri) {
        String[] columns = {
                Document.COLUMN_MIME_TYPE, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_LAST_MODIFIED,
        };
        try (Cursor file = resolver.query(uri, columns, null, null, null)) {
            if (file == null || !file.moveToFirst() || !kind.accepts(file.getString(0))) return null;
            return new RecentFile(uri, file.getString(1), file.getLong(2));
        } catch (RuntimeException exception) {
            Log.i(TAG, "Cannot read " + uri, exception);
            return null;
        }
    }

    static final class RecentFile {
        final Uri uri;
        final String name;
        final long modified;

        private RecentFile(Uri uri, String name, long modified) {
            this.uri = uri;
            this.name = name;
            this.modified = modified;
        }
    }
}
