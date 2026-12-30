package app.eightsix.patches.gboard.dictionaries

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/** Every file that Gboard downloads by itself goes through this connection. The parameters are an id and the URL. */
internal object OpenDownloadConnectionFingerprint : Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("android.permission.INTERNET"),
        methodCall(parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"), returnType = "I"),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "Ljava/net/HttpURLConnection;"),
        string("Missing INTERNET permission, can't start download"),
    ),
)

internal object GoogleApiActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/api/GoogleApiActivity;",
    name = "onCreate",
    filters = listOf(methodCall(definingClass = "Landroid/app/Activity;", name = "onCreate")),
)
