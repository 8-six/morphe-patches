package app.eightsix.patches.dialer.recording

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object CanRecordCallFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("Call recording is disabled in the current country")),
)

internal object IsInCallRecordingAreaFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("withinCallRecordingGeoFence")),
)

/** Two classes choose the voice: the one that writes the audio file and the one that names it. */
internal object GetVoiceLocaleFingerprint : Fingerprint(
    returnType = "Ljava/util/Locale;",
    parameters = listOf(),
    filters = listOf(fieldAccess(definingClass = "Ljava/util/Locale;", name = "US")),
)

internal object SaveRecordingFingerprint : Fingerprint(
    filters = listOf(
        string("CallRecorder_startRecording_saveAudioFile"),
        methodCall(parameters = listOf(), returnType = "I"),
        methodCall(definingClass = "Ljava/util/concurrent/atomic/AtomicInteger;", name = "get"),
        string(".wav"),
        methodCall(definingClass = "Ljava/lang/StringBuilder;", name = "toString"),
        opcode(Opcode.MOVE_RESULT_OBJECT),
        string("no encoder found for the config"),
        methodCall(parameters = listOf("Ljava/lang/Throwable;"), opcode = Opcode.INVOKE_STATIC),
        methodCall(opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.CONST_CLASS),
    ),
)
