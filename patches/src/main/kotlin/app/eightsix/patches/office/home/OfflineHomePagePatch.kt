package app.eightsix.patches.office.home

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.eightsix.patches.office.shared.EXTENSION_PACKAGE
import app.eightsix.patches.office.shared.extensionPatch
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch

private const val PAGE_CLASS = "$EXTENSION_PACKAGE/home/HomePage;"
private const val EDITORS_PACKAGE = "Lcom/google/android/apps/docs/editors"

@Suppress("unused") // Morphe finds patches by reflection.
val offlineHomePagePatch = patch(
    name = "Offline home page",
    description = "Replaces the first page, which needs a Google account. The new page makes, opens and lists files " +
        "on the phone.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)
    dependsOn(extensionPatch)

    execute {
        addPage(PAGE_CLASS)

        openPageInstead("$EDITORS_PACKAGE/homescreen/ProxyLaunchActivity;", "open")
        openPageInstead("$EDITORS_PACKAGE/homescreen/HomescreenActivity;", "open")
        openPageInstead("$EDITORS_PACKAGE/shared/templates/TemplatePickerActivity;", "open")

        // The shortcuts and the widget make a file with activities that have the same superclass.
        val shortcut = "$EDITORS_PACKAGE/shared/documentcreation/ShortcutDocumentCreatorActivity;"
        openPageInstead(classDefBy(shortcut).superclass!!, "openNew")
        finishAfterSuper(shortcut)
    }
}

/** Makes the activity open the page and close itself. */
private fun openPageInstead(activity: String, open: String) = replaceOnCreate(
    activity,
    "invoke-static/range { p0 .. p0 }, $PAGE_CLASS->$open(Landroid/app/Activity;)V",
)

private fun finishAfterSuper(activity: String) = replaceOnCreate(activity, "")

private fun replaceOnCreate(activity: String, code: String) {
    // Android stops an activity that does not call the method of its superclass.
    val superclass = classDefBy(activity).superclass

    Fingerprint(definingClass = activity, name = "onCreate").method.addInstructions(
        0,
        """
            invoke-super/range { p0 .. p1 }, $superclass->onCreate(Landroid/os/Bundle;)V
            $code
            return-void
        """,
    )
}
