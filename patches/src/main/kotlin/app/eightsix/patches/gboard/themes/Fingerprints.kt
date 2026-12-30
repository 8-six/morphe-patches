package app.eightsix.patches.gboard.themes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private object DownloadableThemeFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("title;imageUrl;packageUrl;id")),
)

/** The field is the address of the image. */
internal object ShowThemeImageFingerprint : Fingerprint(
    classFingerprint = DownloadableThemeFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "L"),
    filters = listOf(
        fieldAccess(type = "Ljava/lang/String;"),
        methodCall(parameters = listOf("Ljava/lang/String;")),
    ),
)
