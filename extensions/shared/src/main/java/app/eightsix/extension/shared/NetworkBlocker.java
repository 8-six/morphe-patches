package app.eightsix.extension.shared;

import android.net.Network;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;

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

    /** The apps also open files through URLs. */
    private static void requireLocal(URL url) throws IOException {
        String protocol = url.getProtocol();
        if (!protocol.equals("file") && !protocol.equals("jar")) throw blocked(url);
    }

    private static IOException blocked(Object target) {
        return new IOException("Network access is removed: " + target);
    }
}
