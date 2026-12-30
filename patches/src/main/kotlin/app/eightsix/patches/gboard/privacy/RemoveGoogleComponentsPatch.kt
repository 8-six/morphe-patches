package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.eightsix.patches.gboard.shared.redirectCalls
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

@Suppress("unused") // Morphe finds patches by reflection.
val removeGoogleComponentsPatch = patch(
    name = "Remove Google components",
    description = "Removes federated learning, the services that other Google apps call, the access to Google accounts " +
        "and the backup to the cloud.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        redirectCalls(
            "$EXTENSION_PACKAGE/RemovedServices;",
            "Landroid/app/job/JobScheduler;->schedule(Landroid/app/job/JobInfo;)I",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Throws when a name is gone, as happens when Google renames a class.
            (PERMISSIONS + COMPONENTS).forEach { manifest.elementByAttribute("android:name", it).remove() }

            manifest.elements("queries").single().children("package")
                .filter { it.attribute("android:name")!!.startsWith("com.google.") }
                .filter { it.attribute("android:name") != TALKBACK }
                .forEach { it.remove() }

            manifest.elements("application").single().apply {
                children("meta-data")
                    .filter { data -> METADATA_PREFIXES.any { data.attribute("android:name")!!.startsWith(it) } }
                    .forEach { it.remove() }

                setAttribute("android:allowBackup", "false")
                removeAttribute("android:backupAgent")
            }
        }
    }
}

/** The screen reader, which Gboard has to find to talk to it. */
private const val TALKBACK = "com.google.android.marvin.talkback"

private val PERMISSIONS = listOf(
    "android.permission.GET_ACCOUNTS",
    "android.permission.PERSONAL_CONTEXT_HOST_INSIGHT_SURFACE",
    "android.permission.PERSONAL_CONTEXT_PUBLISH_HINTS",
    "android.permission.PERSONAL_CONTEXT_RECEIVE_INSIGHTS",
    "com.google.android.apps.aicore.service.BIND_SERVICE",
    "com.google.android.apps.miphone.astrea.permission.RECEIVE_CONVERSATION_ID",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.android.setupwizard.READ_DEVICE_ORIGIN_FIRST_PARTY",
)

private val COMPONENTS = listOf(
    "com.google.android.apps.inputmethod.libs.trainingcache.examplestoreservice.ExampleStoreServiceMultiplexer",
    "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.precomputedfeature.speech.examplestoreservice.SpeechPrecomputedFeatureExampleStoreService",
    "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.sanitycheckeval.nwpp13n.examplestoreservice.NwpSanityCheckEvalExampleStoreService",
    "com.google.android.build.data.PropertiesServiceHolder",
    "com.google.android.gms.learning.internal.training.InAppJobService",
    "com.google.android.gms.learning.internal.training.InAppTrainingService",
    "com.google.android.libraries.appdoctor.AppDoctorReceiver",
    "com.google.android.libraries.inputmethod.accounts.checker.AccountsCapabilitiesChangedReceiver",
    "com.google.android.libraries.inputmethod.pixelbundle.PixelBundleBroadcastReceiver",
    "com.google.android.libraries.inputmethod.trainingcache.localcomputation.LocalComputationResultHandlingService",
    "com.google.android.libraries.inputmethod.trainingcache.trainer.dynamictrainer.FederatedResultHandlingService",
    "com.google.android.libraries.inputmethod.webdebugbridge.WebDebugBridgeContentProvider",
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.libraries.phenotype.client.stable.AccountRemovedBroadcastReceiver",
    "com.google.android.libraries.phenotype.client.stable.PhenotypeUpdateBackgroundBroadcastReceiver",
    "com.google.android.libraries.phenotype.registration.PhenotypeMetadataHolderService",
)

private val METADATA_PREFIXES = listOf(
    "com.google.android.backup.api_key",
    "com.google.android.gms.phenotype.",
    "com.google.android.partnersetup.",
)
