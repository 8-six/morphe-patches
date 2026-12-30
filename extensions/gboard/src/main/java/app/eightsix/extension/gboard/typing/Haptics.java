package app.eightsix.extension.gboard.typing;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;

/** Vibrates on a different thread. Android answers only after it starts the vibration, and a key must not wait. */
@SuppressWarnings("unused")
public final class Haptics {
    private static final String TAG = "Haptics";
    private static final Handler WORKER;

    static {
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        WORKER = new Handler(thread.getLooper());
    }

    private Haptics() {
    }

    public static boolean performHapticFeedback(View view, int feedback) {
        run(() -> view.performHapticFeedback(feedback));
        return true;
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect effect) {
        run(() -> vibrator.vibrate(effect));
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect effect, VibrationAttributes attributes) {
        run(() -> vibrator.vibrate(effect, attributes));
    }

    private static void run(Runnable vibration) {
        // A vibration that did not start yet is too late for its key.
        WORKER.removeCallbacksAndMessages(null);
        WORKER.post(() -> {
            try {
                vibration.run();
            } catch (RuntimeException exception) {
                Log.w(TAG, "Cannot vibrate", exception);
            }
        });
    }
}
