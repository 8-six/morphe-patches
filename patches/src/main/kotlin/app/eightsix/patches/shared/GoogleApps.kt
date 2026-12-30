package app.eightsix.patches.shared

/** Makes each of [calls], which reach another app, answer as if no Google app was installed. Needs [sharedExtensionPatch]. */
internal fun blockGoogleApps(calls: List<String>) {
    calls.forEach { redirectCalls("$SHARED_EXTENSION_PACKAGE/GoogleAppsBlocker;", it) }
}
