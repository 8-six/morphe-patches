package app.eightsix.extension.gboard.downloads;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** A connection whose answer is already on the phone. */
public final class LocalConnection extends HttpURLConnection {
    private final byte[] text;
    private final File file;
    private InputStream body;
    private long offset;

    public LocalConnection(String url, String text) throws IOException {
        super(new URL(url));
        this.text = text.getBytes(StandardCharsets.UTF_8);
        this.file = null;
    }

    public LocalConnection(String url, File file) throws IOException {
        super(new URL(url));
        this.text = null;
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
            throw new IllegalStateException("Cannot close " + url, exception);
        }
    }

    @Override
    public boolean usingProxy() {
        return false;
    }
}
