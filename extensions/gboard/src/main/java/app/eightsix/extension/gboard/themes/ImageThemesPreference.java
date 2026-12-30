package app.eightsix.extension.gboard.themes;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.util.Log;

import java.io.IOException;

/** Downloads the image themes when the user selects it. */
@SuppressWarnings("deprecation") // Gboard has its own copy of AndroidX, under other names.
public final class ImageThemesPreference extends Preference {
    private static final String TAG = "ImageThemes";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** A download continues after a rotation, which makes a new preference. */
    private static ImageThemesPreference visible;
    private static String progress;

    private final ImageThemes themes;

    public ImageThemesPreference(Context context) {
        super(context);
        themes = new ImageThemes(context.getApplicationContext());
        visible = this;
        setTitle("Image themes");
        refresh(themes.isOnPhone()
                ? "On the phone. The theme page of Gboard shows them."
                : "Download the landscapes and gradients of the theme page (5 MB)");
    }

    private void refresh(String summary) {
        setSelectable(progress == null && !themes.isOnPhone());
        setSummary(progress == null ? summary : progress);
    }

    @Override
    protected void onClick() {
        show("Downloading…", null);
        new Thread(() -> {
            String result;
            try {
                themes.download((number, count) ->
                        MAIN.post(() -> show("Downloading " + number + " of " + count, null)));
                result = "On the phone. The theme page of Gboard shows them.";
            } catch (IOException exception) {
                Log.e(TAG, "Cannot download the themes", exception);
                result = "The download failed. Select to continue.";
            }
            String summary = result;
            MAIN.post(() -> show(null, summary));
        }, TAG).start();
    }

    private static void show(String newProgress, String summary) {
        progress = newProgress;
        visible.refresh(summary);
    }
}
