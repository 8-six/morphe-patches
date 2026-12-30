package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.shared.blockConnections
import app.eightsix.patches.shared.removeInternetPermission
import app.eightsix.patches.shared.sharedExtensionPatch
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val removeNetworkAccessPatch = patch(
    name = "Remove network access",
    description = "Removes the internet permission, so Gboard cannot open any connection. GIFs and translation stop " +
        "working. The patches \"Download dictionaries\" and \"Download image themes\" each keep one connection to Google.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(sharedExtensionPatch)

    execute {
        // Mounted over the original, Gboard may keep the permissions Android read from the original manifest.
        blockConnections(CONNECTING_CALLS)

        // Not in `finalize`, where the patches for downloads put the permission back.
        removeInternetPermission()
    }
}

private val CONNECTING_CALLS = listOf(
    "Landroid/net/Network;->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;",
    // The name of a server leaves the phone too, when it is looked up.
    "Ljava/net/InetAddress;->getAllByName(Ljava/lang/String;)[Ljava/net/InetAddress;",
    "Ljava/net/InetAddress;->getByName(Ljava/lang/String;)Ljava/net/InetAddress;",
    "Ljava/net/Socket;->connect(Ljava/net/SocketAddress;I)V",
    "Ljava/net/URL;->openConnection()Ljava/net/URLConnection;",
    "Ljava/net/URL;->openConnection(Ljava/net/Proxy;)Ljava/net/URLConnection;",
    "Ljava/net/URL;->openStream()Ljava/io/InputStream;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/lang/String;I)Ljava/net/Socket;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/lang/String;ILjava/net/InetAddress;I)Ljava/net/Socket;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/net/InetAddress;I)Ljava/net/Socket;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/net/InetAddress;ILjava/net/InetAddress;I)Ljava/net/Socket;",
)
