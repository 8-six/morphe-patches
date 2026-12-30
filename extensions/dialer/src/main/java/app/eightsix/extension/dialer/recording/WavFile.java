package app.eightsix.extension.dialer.recording;

import android.os.FileUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/** Writes the audio of a call, which has one channel and samples of 16 bits. */
@SuppressWarnings("unused")
public final class WavFile {
    private static final int HEADER_BYTES = 44;
    private static final int CHUNK_START_BYTES = 8;
    private static final int PCM_FORMAT_BYTES = 16;
    private static final short PCM = 1;
    private static final short CHANNELS = 1;
    private static final short BYTES_PER_SAMPLE = 2;

    private WavFile() {
    }

    public static File write(String path, InputStream audio, int audioBytes, int sampleRate) throws IOException {
        File file = new File(path);
        try (InputStream input = audio; OutputStream output = new FileOutputStream(file)) {
            output.write(header(audioBytes, sampleRate));
            FileUtils.copy(input, output);
            return file;
        } catch (IOException e) {
            // A partial file would stay on the phone, because the call history does not show it.
            file.delete();
            throw e;
        }
    }

    private static byte[] header(int audioBytes, int sampleRate) {
        int bytesPerFrame = CHANNELS * BYTES_PER_SAMPLE;
        return ByteBuffer.allocate(HEADER_BYTES)
                .order(ByteOrder.LITTLE_ENDIAN)
                .put(ascii("RIFF"))
                .putInt(HEADER_BYTES - CHUNK_START_BYTES + audioBytes)
                .put(ascii("WAVE"))
                .put(ascii("fmt "))
                .putInt(PCM_FORMAT_BYTES)
                .putShort(PCM)
                .putShort(CHANNELS)
                .putInt(sampleRate)
                .putInt(sampleRate * bytesPerFrame)
                .putShort((short) bytesPerFrame)
                .putShort((short) (BYTES_PER_SAMPLE * Byte.SIZE))
                .put(ascii("data"))
                .putInt(audioBytes)
                .array();
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }
}
