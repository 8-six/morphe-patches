package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.eightsix.patches.gboard.shared.redirectCalls
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/NetworkBlocker;"

@Suppress("unused") // Morphe finds patches by reflection.
val removeNetworkAccessPatch = patch(
    name = "Remove network access",
    description = "Removes the internet permission, so Gboard cannot open any connection. GIFs, translation and the " +
        "downloads of dictionaries stop working.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    // Mounted over the original, Gboard may keep the permissions Android read from the original manifest.
    execute {
        CONNECTING_CALLS.forEach { redirectCalls(EXTENSION_CLASS, it) }

        // Without these two, Cronet falls back to the connections of Java, which are redirected above.
        IsHttpEngineEnabledFingerprint.method.returnEarly(false)
        IsPlayServicesCronetEnabledFingerprint.method.returnEarly(false)
    }

    // Last, so that no other patch puts the permission back.
    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissions = manifest.elements().filter {
                it.tag.startsWith("uses-permission") && it.attribute("android:name") == "android.permission.INTERNET"
            }.toList()
            if (permissions.isEmpty()) throw PatchException("The manifest does not ask for the internet permission")

            permissions.forEach { it.remove() }
        }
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
