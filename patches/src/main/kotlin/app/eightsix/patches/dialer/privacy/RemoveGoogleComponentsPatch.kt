package app.eightsix.patches.dialer.privacy

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

@Suppress("unused") // Morphe finds patches by reflection.
val removeGoogleComponentsPatch = patch(
    name = "Remove Google components",
    description = "Removes the push messages from Google, the services that other Google apps call, the access to " +
        "Google accounts and the backup to the cloud. A mounted app keeps them.",
) {
    compatibleWith(COMPATIBILITY_DIALER)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            // Throws when a name is gone, as happens when Google renames a class.
            (PERMISSIONS + COMPONENTS).forEach { manifest.elementByAttribute("android:name", it).remove() }

            manifest.elements("meta-data")
                .filter { data -> METADATA_PREFIXES.any { data.attribute("android:name")!!.startsWith(it) } }
                .toList()
                .forEach { it.remove() }

            manifest.elements("application").single().apply {
                setAttribute("android:allowBackup", "false")
                removeAttribute("android:backupAgent")
            }
        }
    }
}

private val PERMISSIONS = listOf(
    "android.permission.GET_ACCOUNTS",
    "android.permission.GET_ACCOUNTS_PRIVILEGED",
    "android.permission.MANAGE_ACCOUNTS",
    "android.permission.PERSONAL_CONTEXT_HOST_INSIGHT_SURFACE",
    "android.permission.PERSONAL_CONTEXT_PUBLISH_HINTS",
    "android.permission.PERSONAL_CONTEXT_RECEIVE_INSIGHTS",
    "com.google.android.apps.aicore.service.BIND_SERVICE",
    "com.google.android.apps.pixel.support.LAUNCH_SUPPORT",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val COMPONENTS = listOf(
    "com.google.android.build.data.PropertiesServiceHolder",
    "com.google.android.libraries.appdoctor.AppDoctorReceiver",
    "com.google.android.libraries.internal.growth.growthkit.internal.debug.TestingToolsBroadcastReceiver",
    "com.google.android.libraries.notifications.platform.entrypoints.accountchanged.AccountChangedReceiver",
    "com.google.android.libraries.notifications.platform.entrypoints.firebase.FirebaseMessagingServiceImpl",
    "com.google.android.libraries.notifications.platform.entrypoints.localechanged.LocaleChangedReceiver",
    "com.google.android.libraries.notifications.platform.entrypoints.push.PushReceiver",
    "com.google.android.libraries.notifications.platform.entrypoints.restart.RestartReceiver",
    "com.google.android.libraries.notifications.platform.entrypoints.timezonechanged.TimezoneChangedReceiver",
    "com.google.android.libraries.notifications.platform.entrypoints.update.UpdateReceiver",
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.libraries.phenotype.client.stable.AccountRemovedBroadcastReceiver",
    "com.google.android.libraries.phenotype.client.stable.PhenotypeUpdateBackgroundBroadcastReceiver",
    "com.google.android.libraries.phenotype.registration.PhenotypeMetadataHolderService",
    "com.google.apps.tiktok.account.data.device.DeviceAccountsChangedReceiver_Receiver",
    "com.google.apps.tiktok.experiments.phenotype.ConfigurationUpdatedReceiver_Receiver",
    "com.google.firebase.iid.FirebaseInstanceIdReceiver",
    "com.google.firebase.messaging.FirebaseMessagingService",
)

private val METADATA_PREFIXES = listOf(
    "com.google.android.backup.api_key",
    "com.google.android.gms.phenotype.",
    "com.google.android.partnersetup.",
    "google_analytics_adid_collection_enabled",
)
