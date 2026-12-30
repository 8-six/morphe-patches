package app.eightsix.patches.dialer.groups

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.eightsix.patches.dialer.shared.SettingsCategory
import app.eightsix.patches.dialer.shared.addSettingsEntry
import app.eightsix.patches.dialer.shared.extensionPatch
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val KEYPAD_CLASS = "$EXTENSION_PACKAGE/groups/ConnectedKeypad;"
private const val FILTERS_CLASS = "$EXTENSION_PACKAGE/groups/ConnectedFilters;"
private const val PAGE_CLASS = "$EXTENSION_PACKAGE/groups/GroupsPage;"
private const val OUTLINE_PROVIDER = "Landroid/view/ViewOutlineProvider;"
private const val CONTEXT = "Landroid/content/Context;"

/** The position of the shape in the parameters of the filter chip. */
private const val SHAPE_PARAMETER = 7

@Suppress("unused") // Morphe finds patches by reflection.
val connectedGroupsPatch = patch(
    name = "Connected groups",
    description = "Draws the keypad and the filters above the calls as connected groups. A page in the settings of " +
        "Phone changes each part.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(extensionPatch)

    execute {
        connectKeypad()
        connectFilters()
        addPage(PAGE_CLASS)
        addSettingsEntry(PAGE_CLASS, SettingsCategory.GENERAL, "Connected groups")
    }
}

private fun connectKeypad() {
    CreateKeyFingerprint.method.apply {
        val call = CreateKeyFingerprint.instructionMatches.single().index
        val (view, provider) = getInstruction<FiveRegisterInstruction>(call).let { it.registerC to it.registerD }

        addInstructions(
            call,
            """
                invoke-static { v$view, v$provider }, $KEYPAD_CLASS->shape(Landroid/view/View;$OUTLINE_PROVIDER)$OUTLINE_PROVIDER
                move-result-object v$provider
            """,
        )
    }

    ResizeKeypadFingerprint.method.apply {
        val round = ResizeKeypadFingerprint.instructionMatches.single().index
        val gap = getInstruction<TwoRegisterInstruction>(round).registerB

        addInstructions(
            round,
            """
                invoke-static { p0, v$gap }, $KEYPAD_CLASS->gap(Landroid/view/View;F)F
                move-result v$gap
            """,
        )
    }
}

private fun connectFilters() {
    val filterClass = FilterToStringFingerprint.classDef
    val name = filterClass.fields.single { it.type == "I" }
    val isSelected = filterClass.fields.single { it.type == "Z" }

    drawFilterAtFingerprint(filterClass.type).let { fingerprint ->
        val get = fingerprint.instructionMatches.first().index
        val call = fingerprint.method.getInstruction<FiveRegisterInstruction>(get)

        fingerprint.method.addInstructions(
            get,
            """
                invoke-interface { v${call.registerC}, v${call.registerD} }, Ljava/util/List;->get(I)Ljava/lang/Object;
                move-result-object t0
                check-cast t0, ${filterClass.type}
                iget t0, t0, $name
                invoke-interface { v${call.registerC} }, Ljava/util/List;->size()I
                move-result t1
                invoke-static { t0, v${call.registerD}, t1 }, $FILTERS_CLASS->place(III)V
            """,
        )
    }

    val shape = RoundedCornerShapeFingerprint.classDef.type
    val cornerSize = DpCornerSizeFingerprint.classDef.type
    val corner = DpCornerSizeFingerprint.classDef.interfaces.single()

    drawFilterFingerprint(filterClass.type).let { fingerprint ->
        val (readResources, _, spaceConstant, defaultsConstant, drawCall) =
            fingerprint.instructionMatches.map { it.index }

        fingerprint.method.apply {
            val resources = getInstruction(readResources).getReference<FieldReference>()!!
            val contextFingerprint = readContextFingerprint(resources.definingClass)
            val (readContext, readLocal) = contextFingerprint.instructionMatches.map { it.index }
            val contextLocal = contextFingerprint.method.getInstruction(readContext).getReference<FieldReference>()
            val read = contextFingerprint.method.getInstruction(readLocal).getReference<MethodReference>()!!

            val draw = getInstruction<RegisterRangeInstruction>(drawCall)
            val drawParameters = getInstruction(drawCall).getReference<MethodReference>()!!.parameterTypes
            val composer = draw.startRegister + drawParameters.indexOfFirst { it.toString() == read.definingClass }
            val filter = instructions.first { it.getReference<FieldReference>() == isSelected }
                .let { (it as TwoRegisterInstruction).registerB }
            val space = getInstruction<OneRegisterInstruction>(spaceConstant).registerA
            val defaults = getInstruction<OneRegisterInstruction>(defaultsConstant).registerA
            val context = """
                sget-object t0, $contextLocal
                invoke-interface { v$composer, t0 }, $read
                move-result-object t0
                check-cast t0, $CONTEXT
            """

            addInstructions(
                drawCall,
                "move-object/from16 v${draw.startRegister + SHAPE_PARAMETER}, v$space",
            )
            replaceInstruction(
                defaultsConstant,
                "const/16 v$defaults, ${FILTER_CHIP_DEFAULTS and (1 shl SHAPE_PARAMETER).inv()}",
            )
            // The register of the space is free here, and no parameter of the call uses it.
            addInstructions(
                defaultsConstant + 1,
                context + """
                    iget t1, v$filter, $name
                    iget-boolean t2, v$filter, $isSelected
                    invoke-static { t0, t1, t2 }, $FILTERS_CLASS->startCorner(${CONTEXT}IZ)F
                    move-result t3
                    invoke-static { t0, t1, t2 }, $FILTERS_CLASS->endCorner(${CONTEXT}IZ)F
                    move-result t4
                    new-instance t1, $cornerSize
                    invoke-direct { t1, t3 }, $cornerSize-><init>(F)V
                    new-instance t2, $cornerSize
                    invoke-direct { t2, t4 }, $cornerSize-><init>(F)V
                    new-instance t0, $shape
                    invoke-direct { t0, t1, t2, t2, t1 }, $shape-><init>($corner$corner$corner$corner)V
                    move-object/from16 v$space, t0
                """,
            )
            addInstructions(
                spaceConstant + 1,
                context + """
                    invoke-static { t0 }, $FILTERS_CLASS->gap($CONTEXT)F
                    move-result v$space
                """,
            )
        }
    }
}
