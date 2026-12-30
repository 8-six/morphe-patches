package app.eightsix.extension.gboard.downloads;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Downloads public files, without an account or an identifier of the phone. */
public final class GoogleFiles {
    private static final int TIMEOUT_MILLISECONDS = 20_000;

    private GoogleFiles() {
    }

    public static InputStream open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(TIMEOUT_MILLISECONDS);
        connection.setInstanceFollowRedirects(false);
        // The default value contains the model of the phone.
        connection.setRequestProperty("User-Agent", "Android");

        int code = connection.getResponseCode();
        if (code == HttpURLConnection.HTTP_OK) return connection.getInputStream();
        connection.disconnect();
        throw new IOException("The server answered " + code + ": " + url);
    }
}
