package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSIONS_PACKAGE = "Lapp/eightsix/extension/"

/**
 * Makes every call of the framework method [smali] call the static method of the same name in [extensionClass] instead,
 * which takes the object the method was called on as its first parameter, unless the method is static itself.
 *
 * A call through a subclass counts too, because an app calls `startActivity` on its own activity.
 */
internal fun redirectCalls(extensionClass: String, smali: String) {
    val (owner, name, parameters, returnType) = METHOD.matchEntire(smali)?.destructured
        ?: throw PatchException("Not a method: $smali")
    val fingerprint = Fingerprint(
        filters = listOf(
            methodCall(
                name = name,
                parameters = TYPE.findAll(parameters).map { it.value }.toList(),
                returnType = returnType,
                opcodes = listOf(
                    Opcode.INVOKE_STATIC,
                    Opcode.INVOKE_STATIC_RANGE,
                    Opcode.INVOKE_VIRTUAL,
                    Opcode.INVOKE_VIRTUAL_RANGE,
                ),
            ),
        ),
        // The extension calls the real method.
        custom = { _, classDef -> !classDef.type.startsWith(EXTENSIONS_PACKAGE) },
    )
    var redirected = 0

    fingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
        val call = getInstruction<ReferenceInstruction>(index)
        if (!isSubclass((call.reference as MethodReference).definingClass, owner)) return@matchAllMethodIndicesForEach

        val isStatic = call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE
        val receiver = if (isStatic) "" else owner
        val opcode = if (call is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
        replaceInstruction(
            index,
            "$opcode { ${call.registerList()} }, $extensionClass->$name($receiver$parameters)$returnType",
        )
        redirected++
    }

    if (redirected == 0) throw PatchException("No call of $smali")
}

private fun isSubclass(type: String, superclass: String): Boolean {
    var current: String? = type
    while (current != null) {
        if (current == superclass) return true
        // The classes of the framework are not in the APK, so their hierarchy is not known here.
        current = classDefByOrNull(current)?.superclass ?: return current in FRAMEWORK_SUBCLASSES[superclass].orEmpty()
    }
    return false
}

private fun Instruction.registerList() = when (this) {
    is RegisterRangeInstruction -> "v$startRegister .. v${startRegister + registerCount - 1}"
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).joinToString { "v$it" }
    else -> throw PatchException("$opcode is not a method call")
}

private val METHOD = Regex("""(L[^;]+;)->(\w+)\((.*)\)(\S+)""")
private val TYPE = Regex("""\[*(?:L[^;]+;|[ZBCSIJFD])""")

private val FRAMEWORK_ACTIVITIES = setOf("Landroid/app/Activity;")
private val FRAMEWORK_SUBCLASSES = mapOf(
    "Landroid/app/Activity;" to FRAMEWORK_ACTIVITIES,
    "Landroid/content/Context;" to FRAMEWORK_ACTIVITIES + setOf(
        "Landroid/app/Application;",
        "Landroid/app/Service;",
        "Landroid/app/backup/BackupAgentHelper;",
        "Landroid/app/job/JobService;",
        "Landroid/content/ContextWrapper;",
        "Landroid/inputmethodservice/InputMethodService;",
        "Landroid/service/textservice/SpellCheckerService;",
        "Landroid/view/ContextThemeWrapper;",
    ),
)
