package app.eightsix.patches.office.privacy

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.eightsix.patches.shared.blockConnections
import app.eightsix.patches.shared.removeInternetPermission
import app.eightsix.patches.shared.sharedExtensionPatch
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val removeNetworkAccessPatch = patch(
    name = "Remove network access",
    description = "Removes the internet permission, so the app cannot open any connection. Files stay on the phone.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)
    dependsOn(sharedExtensionPatch)

    // Mounted over the original, the app may keep the permissions Android read from the original manifest.
    execute { blockConnections(CONNECTING_CALLS) }

    // Last, so that no other patch puts the permission back.
    finalize { removeInternetPermission() }
}

private val CONNECTING_CALLS = listOf(
    "Landroid/app/DownloadManager;->enqueue(Landroid/app/DownloadManager\$Request;)J",
    "Landroid/net/Network;->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;",
    "Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V",
    "Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;Ljava/util/Map;)V",
    // The name of a server leaves the phone too, when it is looked up.
    "Ljava/net/InetAddress;->getAllByName(Ljava/lang/String;)[Ljava/net/InetAddress;",
    "Ljava/net/InetAddress;->getByName(Ljava/lang/String;)Ljava/net/InetAddress;",
    "Ljava/net/Socket;->connect(Ljava/net/SocketAddress;I)V",
    "Ljava/net/URL;->openConnection()Ljava/net/URLConnection;",
    "Ljava/net/URL;->openConnection(Ljava/net/Proxy;)Ljava/net/URLConnection;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/lang/String;I)Ljava/net/Socket;",
    "Ljavax/net/SocketFactory;->createSocket(Ljava/net/InetAddress;I)Ljava/net/Socket;",
)
