package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private object IsHttpEngineEnabledFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/net/impl/HttpEngineNativeProvider;",
    name = "isEnabled",
)

private object IsPlayServicesCronetEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/net/PlayServicesCronetProvider;",
    name = "isEnabled",
)

/** Makes each of [calls], which open a connection, fail. Needs [sharedExtensionPatch]. */
internal fun blockConnections(calls: List<String>) {
    calls.forEach { redirectCalls("$SHARED_EXTENSION_PACKAGE/NetworkBlocker;", it) }

    // Without these two, Cronet falls back to the connections of Java, which are redirected above.
    IsHttpEngineEnabledFingerprint.method.returnEarly(false)
    IsPlayServicesCronetEnabledFingerprint.method.returnEarly(false)
}

/** Call it from `finalize`, so that no other patch puts the permission back. */
internal fun removeInternetPermission() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val permissions = manifest.elements().filter {
            it.tag.startsWith("uses-permission") && it.attribute("android:name") == "android.permission.INTERNET"
        }.toList()
        if (permissions.isEmpty()) throw PatchException("The manifest does not ask for the internet permission")

        permissions.forEach { it.remove() }
    }
}
