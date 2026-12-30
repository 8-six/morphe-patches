package app.eightsix.patches.dialer.privacy

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.shared.blockConnections
import app.eightsix.patches.shared.removeInternetPermission
import app.eightsix.patches.shared.sharedExtensionPatch
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val removeNetworkAccessPatch = patch(
    name = "Remove network access",
    description = "Removes the internet permission, so Phone cannot open any connection. Calls over Wi-Fi do not " +
        "use it. The patches \"Google spam list\" and \"Google spam check\" keep one connection to Google.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(sharedExtensionPatch)

    execute {
        // Mounted over the original, Phone may keep the permissions Android read from the original manifest.
        blockConnections(CONNECTING_CALLS)

        // Not in `finalize`, where the patches for the spam server put the permission back.
        removeInternetPermission()
    }
}

private val CONNECTING_CALLS = listOf(
    "Landroid/net/Network;->getAllByName(Ljava/lang/String;)[Ljava/net/InetAddress;",
    "Landroid/net/Network;->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;",
    // The name of a server leaves the phone too, when it is looked up.
    "Ljava/net/InetAddress;->getAllByName(Ljava/lang/String;)[Ljava/net/InetAddress;",
    "Ljava/net/InetAddress;->getByName(Ljava/lang/String;)Ljava/net/InetAddress;",
    "Ljava/net/Socket;->connect(Ljava/net/SocketAddress;I)V",
    "Ljava/net/URL;->openConnection()Ljava/net/URLConnection;",
    "Ljava/net/URL;->openConnection(Ljava/net/Proxy;)Ljava/net/URLConnection;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/lang/String;I)Ljava/net/Socket;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/net/InetAddress;I)Ljava/net/Socket;",
)
