package app.eightsix.patches.office.privacy

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

@Suppress("unused") // Morphe finds patches by reflection.
val removeGoogleComponentsPatch = patch(
    name = "Remove Google components",
    description = "Removes the push messages from Google, the synchronization with Google Drive, the access to Google " +
        "accounts, Gmail and contacts, and the backup to the cloud. A mounted app keeps them.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)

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
    "android.permission.MANAGE_ACCOUNTS",
    "android.permission.READ_CONTACTS",
    "android.permission.USE_CREDENTIALS",
    "com.google.android.gm.permission.READ_GMAIL",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.ALL_SERVICES",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.OTHER_SERVICES",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.wise",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val COMPONENTS = listOf(
    "com.google.android.apps.docs.common.sync.syncadapter.DocsSyncAdapterService",
    "com.google.android.build.data.PropertiesServiceHolder",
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
    "com.google.firebase.iid.FirebaseInstanceIdReceiver",
    "com.google.firebase.messaging.FirebaseMessagingService",
)

private val METADATA_PREFIXES = listOf(
    "com.google.android.backup.api_key",
    "com.google.android.gms.phenotype.",
    "com.google.android.partnersetup.",
)
