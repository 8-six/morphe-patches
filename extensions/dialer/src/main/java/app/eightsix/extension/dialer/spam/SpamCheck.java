package app.eightsix.extension.dialer.spam;

import android.util.Log;

import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Asks Google about one number. The request contains only the number and the country. */
@SuppressWarnings("unused")
public final class SpamCheck {
    private static final String TAG = "SpamCheck";

    /** Android lets the phone ring after 5 seconds without a decision. */
    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private static final int COUNTRY_FIELD = 1;
    private static final int NUMBER_FIELD = 3;

    // The answer starts with the field of the status. There is no such field when Google does not know the number.
    private static final int STATUS_TAG = 1 << 3;
    private static final int SPAM = 1;

    private SpamCheck() {
    }

    /** The patch "Google spam check" replaces the value. */
    public static boolean isAvailable() {
        return false;
    }

    /** Returns false if there is no answer in time. */
    static boolean isSpam(String international, String country) {
        // Short codes have no country code.
        if (!international.startsWith("+")) return false;

        FutureTask<byte[]> request = new FutureTask<>(() -> GoogleServer.send("GetCallerInfo", TIMEOUT,
                GoogleServer.field(COUNTRY_FIELD, country), GoogleServer.field(NUMBER_FIELD, international)));
        // Android does not permit the network on the thread that receives the call.
        new Thread(request, TAG).start();
        try {
            byte[] answer = request.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            return answer.length >= 2 && answer[0] == STATUS_TAG && answer[1] == SPAM;
        } catch (ExecutionException | TimeoutException exception) {
            Log.w(TAG, "No answer about the number", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        return false;
    }
}
