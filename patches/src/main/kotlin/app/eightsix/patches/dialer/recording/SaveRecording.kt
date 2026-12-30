package app.eightsix.patches.dialer.recording

import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WAV_FILE_CLASS = "$EXTENSION_PACKAGE/recording/WavFile;"

/** Google removed the class that writes the audio file from the app that the Play Store gives to other phones. */
internal fun saveRecordings() {
    val matches = SaveRecordingFingerprint.instructionMatches
    val (sizeCall, sampleRateCall) = matches.slice(1..2).map { it.index }
    val pathResult = matches[5].index
    val failedFutureCall = matches[7].index
    val futureChainCall = matches[8].index
    val savedHandler = matches[9].index

    SaveRecordingFingerprint.method.apply {
        fun method(index: Int) = getInstruction(index).getReference<MethodReference>()!!

        val audioSize = method(sizeCall)
        val audioContents = classDefBy(audioSize.definingClass).methods.single {
            it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.name != "toString"
        }
        val openContents = classDefBy(audioContents.returnType).methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/io/InputStream;"
        }
        val failedFuture = method(failedFutureCall)
        val completedFuture = classDefBy(failedFuture.definingClass).methods.single {
            it.parameterTypes == listOf("Ljava/lang/Object;") && it.returnType == failedFuture.returnType
        }

        val audio = getInstruction<FiveRegisterInstruction>(sizeCall).registerC
        val sampleRate = getInstruction<FiveRegisterInstruction>(sampleRateCall).registerC
        val path = getInstruction<OneRegisterInstruction>(pathResult).registerA
        val future = getInstruction<OneRegisterInstruction>(savedHandler - 1).registerA

        addInstructions(
            pathResult + 1,
            """
                invoke-virtual { v$audio }, $audioSize
                move-result t0
                invoke-virtual { v$audio }, $audioContents
                move-result-object t1
                invoke-virtual { t1 }, $openContents
                move-result-object t1
                invoke-virtual { v$sampleRate }, Ljava/util/concurrent/atomic/AtomicInteger;->get()I
                move-result t2
                invoke-static { v$path, t1, t0, t2 }, $WAV_FILE_CLASS->write(Ljava/lang/String;Ljava/io/InputStream;II)Ljava/io/File;
                move-result-object v$path
                invoke-static { v$path }, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;
                move-result-object v$path
                invoke-static { v$path }, $completedFuture
                move-result-object v$path
                invoke-static { v$path }, ${method(futureChainCall)}
                move-result-object v$future
                goto/16 :saved
            """,
            ExternalLabel("saved", getInstruction(savedHandler)),
        )
    }
}
