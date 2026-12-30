package app.eightsix.extension.dialer.spam;

import android.telecom.Call;
import android.telecom.CallScreeningService;
import android.util.Log;

@SuppressWarnings("unused")
public final class CallScreener {
    private static final String TAG = "CallScreener";

    private CallScreener() {
    }

    /** Called with every incoming call, before the phone rings. Returns false if Phone has to answer Android. */
    public static boolean screen(CallScreeningService service, Call.Details call) {
        if (call.getCallDirection() != Call.Details.DIRECTION_INCOMING) return false;

        SpamList.restoreSchedule(service);
        SpamSettings settings = new SpamSettings(service);
        String reason;
        try {
            reason = new CallRules(service, settings).reasonToBlock(call);
        } catch (RuntimeException exception) {
            // An error in a rule must not stop a call.
            Log.e(TAG, "Cannot check the call", exception);
            return false;
        }
        if (reason == null) return false;

        String action = settings.action();
        boolean isBlocked = !action.equals(SpamSettings.WARN);
        if (isBlocked) {
            service.respondToCall(call, new CallScreeningService.CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(action.equals(SpamSettings.REJECT))
                    .setSkipNotification(true)
                    .build());
        }
        SpamNotification.show(service, call, reason, isBlocked);
        return isBlocked;
    }
}
