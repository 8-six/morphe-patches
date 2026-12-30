package app.eightsix.extension.dialer.spam;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.telecom.Call;
import android.telephony.PhoneNumberUtils;

import app.eightsix.extension.shared.SettingsPage;

import java.util.Locale;

/** Tells about a spam call without a sound and without a window over the screen. */
final class SpamNotification {
    private static final String CHANNEL = "eightsix_spam";
    private static final int ID = 1;

    private SpamNotification() {
    }

    static void show(Context context, Call.Details call, String reason, boolean isBlocked) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(
                new NotificationChannel(CHANNEL, "Spam calls", NotificationManager.IMPORTANCE_LOW));

        Uri handle = call.getHandle();
        String number = handle == null ? "" : handle.getSchemeSpecificPart();
        String country = new SpamSettings(context).country().toUpperCase(Locale.ROOT);
        String formatted = PhoneNumberUtils.formatNumber(number, country);
        String caller = formatted == null ? number : formatted;
        String title = isBlocked ? "Spam call blocked" : "Possible spam call";

        Notification.Builder notification = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_notify_missed_call)
                .setContentTitle(title)
                .setContentText(caller.isEmpty() ? reason : caller + " · " + reason)
                .setAutoCancel(true)
                .setContentIntent(open(context, context.getPackageManager()
                        .getLaunchIntentForPackage(context.getPackageName()), number));
        if (!number.isEmpty()) {
            Intent allow = SettingsPage.intent(context, SpamSection.ALLOW).setData(handle);
            notification.addAction(new Notification.Action.Builder(null, "Allow number", open(context, allow, number))
                    .build());
        }
        // One notification for each number, so that many calls do not fill the list.
        manager.notify(number, ID, notification.build());
    }

    static void cancel(Context context, String number) {
        context.getSystemService(NotificationManager.class).cancel(number, ID);
    }

    private static PendingIntent open(Context context, Intent intent, String number) {
        int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
        return PendingIntent.getActivity(context, number.hashCode(), intent, flags);
    }
}
