package app.eightsix.extension.dialer.spam;

import android.content.Context;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.LongBuffer;
import java.nio.channels.FileChannel;

/** The numbers of the downloaded list, in a file of sorted values of 64 bits. */
final class SpamNumbers {
    private final File file;

    private SpamNumbers(File file) {
        this.file = file;
    }

    static SpamNumbers of(Context context) {
        return new SpamNumbers(new File(context.getFilesDir(), "eightsix_spam_numbers"));
    }

    boolean contains(String international) {
        if (!international.startsWith("+") || !file.exists()) return false;
        long wanted = Long.parseLong(international.substring(1));

        try (FileInputStream input = new FileInputStream(file); FileChannel channel = input.getChannel()) {
            LongBuffer numbers = channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size()).asLongBuffer();
            int low = 0;
            int high = numbers.limit() - 1;
            while (low <= high) {
                int middle = (low + high) >>> 1;
                long number = numbers.get(middle);
                if (number == wanted) return true;
                if (number < wanted) {
                    low = middle + 1;
                } else {
                    high = middle - 1;
                }
            }
            return false;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    void replace(long[] sortedNumbers) throws IOException {
        // A call can come during the download, so the old file stays complete until the new one is.
        File next = new File(file.getPath() + ".new");
        try (DataOutputStream output = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(next)))) {
            for (long number : sortedNumbers) output.writeLong(number);
        }
        if (!next.renameTo(file)) throw new IOException("Cannot replace " + file);
    }
}
