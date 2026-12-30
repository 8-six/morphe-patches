package app.eightsix.extension.shared;

import android.app.DownloadManager;
import android.net.Network;
import android.webkit.WebView;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;
import java.util.Map;

import javax.net.SocketFactory;

/** Called in place of the methods of the same name that open a connection. */
@SuppressWarnings("unused")
public final class NetworkBlocker {
    private NetworkBlocker() {
    }

    public static URLConnection openConnection(Network network, URL url) throws IOException {
        throw blocked(url);
    }

    public static URLConnection openConnection(URL url) throws IOException {
        requireLocal(url);
        return url.openConnection();
    }

    public static URLConnection openConnection(URL url, Proxy proxy) throws IOException {
        requireLocal(url);
        return url.openConnection(proxy);
    }

    public static InputStream openStream(URL url) throws IOException {
        requireLocal(url);
        return url.openStream();
    }

    public static InetAddress[] getAllByName(Network network, String host) throws UnknownHostException {
        throw new UnknownHostException("Network access is removed: " + host);
    }

    public static InetAddress[] getAllByName(String host) throws UnknownHostException {
        throw new UnknownHostException("Network access is removed: " + host);
    }

    public static InetAddress getByName(String host) throws UnknownHostException {
        throw new UnknownHostException("Network access is removed: " + host);
    }

    public static void connect(Socket socket, SocketAddress address, int timeout) throws IOException {
        throw blocked(address);
    }

    public static Socket createSocket(SocketFactory factory, String host, int port) throws IOException {
        throw blocked(host);
    }

    public static Socket createSocket(SocketFactory factory, String host, int port, InetAddress localAddress,
                                      int localPort) throws IOException {
        throw blocked(host);
    }

    public static Socket createSocket(SocketFactory factory, InetAddress address, int port) throws IOException {
        throw blocked(address);
    }

    public static Socket createSocket(SocketFactory factory, InetAddress address, int port, InetAddress localAddress,
                                      int localPort) throws IOException {
        throw blocked(address);
    }

    public static long enqueue(DownloadManager manager, DownloadManager.Request request) {
        throw new SecurityException("Network access is removed");
    }

    public static void loadUrl(WebView view, String url) {
        if (isLocal(url)) view.loadUrl(url);
    }

    public static void loadUrl(WebView view, String url, Map<String, String> headers) {
        if (isLocal(url)) view.loadUrl(url, headers);
    }

    private static boolean isLocal(String url) {
        return url == null || !url.regionMatches(true, 0, "http", 0, 4);
    }

    /** The apps also open files through URLs. */
    private static void requireLocal(URL url) throws IOException {
        String protocol = url.getProtocol();
        if (!protocol.equals("file") && !protocol.equals("jar")) throw blocked(url);
    }

    private static IOException blocked(Object target) {
        return new IOException("Network access is removed: " + target);
    }
}
