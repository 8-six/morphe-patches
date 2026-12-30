package app.eightsix.extension.gboard.dictionaries;

import app.eightsix.extension.gboard.dictionaries.DictionaryCatalog.Dictionary;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Downloads the dictionaries, without an account or an identifier of the phone. */
final class DictionaryServer {
    private static final int TIMEOUT_MILLISECONDS = 20_000;

    private DictionaryServer() {
    }

    static void download(DictionaryCatalog catalog, Dictionary dictionary) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(dictionary.url).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MILLISECONDS);
            connection.setReadTimeout(TIMEOUT_MILLISECONDS);
            connection.setInstanceFollowRedirects(false);
            // The default value contains the model of the phone.
            connection.setRequestProperty("User-Agent", "Android");

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("The server answered " + code);
            try (InputStream input = connection.getInputStream()) {
                if (catalog.add(input) != dictionary) throw new IOException("The file is not the one of the catalog");
            }
        } finally {
            connection.disconnect();
        }
    }
}
