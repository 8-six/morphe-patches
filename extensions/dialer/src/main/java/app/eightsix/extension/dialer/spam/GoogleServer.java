package app.eightsix.extension.dialer.spam;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

/** Sends requests to the spam server of Google, without an account or an identifier of the phone. */
@SuppressWarnings("unused")
public final class GoogleServer {
    private static final String SERVICE =
            "https://telephonyspamprotect-pa.googleapis.com/$rpc/scooby.SpamProtectionService/";

    // The server refuses a request without the name and the certificate of the original app.
    private static final String PACKAGE = "com.google.android.dialer";
    private static final String CERTIFICATE_SHA1 = "203997BC46B8792DC9747ABD230569071F9A0439";

    private GoogleServer() {
    }

    /** The patches that use the server replace the value with the key of the original app. */
    public static String apiKey() {
        return "";
    }

    /** Returns a text field of a protocol buffer. */
    static byte[] field(int number, String text) {
        byte[] value = text.getBytes(StandardCharsets.US_ASCII);
        byte[] field = new byte[value.length + 2];
        field[0] = (byte) (number << 3 | 2);
        field[1] = (byte) value.length;
        System.arraycopy(value, 0, field, 2, value.length);
        return field;
    }

    static byte[] send(String method, Duration timeout, byte[]... fields)
            throws IOException, GeneralSecurityException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(SERVICE + method).openConnection();
        try {
            connection.setSSLSocketFactory(platformTls());
            connection.setConnectTimeout((int) timeout.toMillis());
            connection.setReadTimeout((int) timeout.toMillis());
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/x-protobuf");
            connection.setRequestProperty("X-Goog-Api-Key", apiKey());
            connection.setRequestProperty("X-Android-Package", PACKAGE);
            connection.setRequestProperty("X-Android-Cert", CERTIFICATE_SHA1);
            // The default value contains the model of the phone. The server compresses the list only for this word.
            connection.setRequestProperty("User-Agent", "gzip");
            for (byte[] field : fields) connection.getOutputStream().write(field);

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("The server answered " + code);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream answer = new ByteArrayOutputStream();
                byte[] buffer = new byte[1 << 16];
                for (int count; (count = input.read(buffer)) != -1; ) answer.write(buffer, 0, count);
                return answer.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    /** Phone replaces the default factory with one that fails without Play services. */
    private static SSLSocketFactory platformTls() throws GeneralSecurityException {
        SSLContext context = SSLContext.getInstance("TLS", "AndroidOpenSSL");
        context.init(null, null, null);
        return context.getSocketFactory();
    }
}
