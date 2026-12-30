package app.eightsix.extension.gboard.themes;

import android.content.Context;
import android.view.View;

import app.eightsix.extension.gboard.downloads.GoogleFiles;
import app.eightsix.extension.gboard.downloads.LocalConnection;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The themes with a photo or a gradient, which Gboard normally gets from Google one at a time. */
public final class ImageThemes {
    private static final String SERVER = "https://www.gstatic.com/android/keyboard/";
    /** The same address as in Gboard, which has no newer one since 2019. */
    private static final String LIST = SERVER + "modelpack/theme_indices/201903111437/superpacks_manifest.json";
    /** The files of a theme in the list, which is a protocol buffer: a small image and a package. */
    private static final Pattern FILES = Pattern.compile(
            Pattern.quote(SERVER) + "theme/\\w+/(?:img/\\w{40}\\.jpg|pkg/\\w{40}\\.zip)");

    private final File directory;

    public ImageThemes(Context context) {
        directory = new File(context.getFilesDir(), "image_themes");
    }

    interface Progress {
        void onFile(int number, int count);
    }

    /** Returns null if the file is not on the phone. */
    public HttpURLConnection find(String url) throws IOException {
        File file = file(url);
        return url.startsWith(SERVER) && file.exists() ? new LocalConnection(url, file) : null;
    }

    /** Called before Gboard shows the small image of a theme. */
    @SuppressWarnings("unused")
    public static String image(View view, String url) {
        File file = new ImageThemes(view.getContext()).file(url);
        return file.exists() ? file.getPath() : url;
    }

    /** The list is the last file of a download. */
    boolean isOnPhone() {
        return file(LIST).exists();
    }

    private File file(String url) {
        return new File(directory, url.substring(url.lastIndexOf('/') + 1));
    }

    void download(Progress progress) throws IOException {
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Cannot create " + directory);

        JSONObject names;
        try {
            names = forLanguage(new JSONObject(new String(read(LIST), StandardCharsets.UTF_8)));
            String url = names.getJSONArray("packs").getJSONObject(0).getJSONArray("download_urls").getString(0);
            byte[] index = read(url);
            Set<String> files = new LinkedHashSet<>();
            Matcher matcher = FILES.matcher(new String(index, StandardCharsets.ISO_8859_1));
            while (matcher.find()) files.add(matcher.group());
            if (files.isEmpty()) throw new IOException("The list has no themes: " + url);

            int number = 0;
            for (String file : files) {
                progress.onFile(++number, files.size());
                // A second try continues after the last file.
                if (!file(file).exists()) save(file, checked(file, read(file)));
            }
            save(url, index);
        } catch (JSONException exception) {
            throw new IOException(LIST, exception);
        }
        save(LIST, names.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Keeps only the names in the language of the phone. The empty language makes Gboard use them after a change of the
     * language too.
     */
    private static JSONObject forLanguage(JSONObject list) throws JSONException {
        JSONArray packs = list.getJSONArray("packs");
        Locale phone = Locale.getDefault();
        JSONObject best = null;
        int bestScore = -1;
        for (int i = 0; i < packs.length(); i++) {
            JSONObject pack = packs.getJSONObject(i);
            Locale locale = Locale.forLanguageTag(pack.getString("locale"));
            int score;
            if (locale.equals(phone) || locale.toLanguageTag().equals(phone.getLanguage() + "-" + phone.getCountry())) {
                score = 3;
            } else if (locale.getLanguage().equals(phone.getLanguage())) {
                score = locale.getCountry().isEmpty() ? 2 : 1;
            } else {
                score = locale.getLanguage().isEmpty() ? 0 : -1;
            }
            if (score > bestScore) {
                best = pack;
                bestScore = score;
            }
        }
        if (best == null) throw new JSONException("The list has no default language");
        return new JSONObject().put("packs", new JSONArray().put(best.put("locale", "")));
    }

    private static byte[] read(String url) throws IOException {
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        try (InputStream input = GoogleFiles.open(url)) {
            byte[] buffer = new byte[1 << 14];
            for (int count; (count = input.read(buffer)) != -1; ) content.write(buffer, 0, count);
        }
        return content.toByteArray();
    }

    /** The name of a package is the hash of its content. */
    private static byte[] checked(String url, byte[] content) throws IOException {
        if (!url.endsWith(".zip")) return content;
        StringBuilder hash = new StringBuilder();
        try {
            for (byte value : MessageDigest.getInstance("SHA-1").digest(content)) {
                hash.append(String.format(Locale.ROOT, "%02x", value));
            }
        } catch (NoSuchAlgorithmException exception) {
            throw new AssertionError("Every Android has SHA-1", exception);
        }
        if (!url.endsWith("/" + hash + ".zip")) throw new IOException("The file is damaged: " + url);
        return content;
    }

    private void save(String url, byte[] content) throws IOException {
        File copy = File.createTempFile("download", null, directory);
        try {
            try (OutputStream output = new FileOutputStream(copy)) {
                output.write(content);
            }
            if (!copy.renameTo(file(url))) throw new IOException("Cannot create " + file(url));
        } finally {
            // Nothing is left of it after the rename.
            copy.delete();
        }
    }
}
