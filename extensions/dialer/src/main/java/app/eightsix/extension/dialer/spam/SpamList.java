package app.eightsix.extension.dialer.spam;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.text.format.DateUtils;
import android.util.Log;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.Locale;

/** Downloads the list of spam numbers. The request contains the country, but no number, account or identifier. */
@SuppressWarnings("unused")
public final class SpamList {
    private static final String TAG = "SpamList";

    /** A service of the original manifest, because a mounted app cannot add one. */
    private static final String JOB_SERVICE = "com.android.dialer.spam.inapp.SpamJobService";
    private static final int JOB_ID = 860303;

    private static final int COUNTRY_FIELD = 1;
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private SpamList() {
    }

    /** The patch "Google spam list" replaces the value. */
    public static boolean isAvailable() {
        return false;
    }

    /** Called when a job of the service starts. Returns false if the job is not the one of this class. */
    public static boolean startJob(JobService service, JobParameters job) {
        if (job.getJobId() != JOB_ID) return false;
        new Thread(() -> service.jobFinished(job, !update(service)), TAG).start();
        return true;
    }

    /** Applies the settings. Android starts the first download as soon as the network permits it. */
    static void schedule(Context context) {
        SpamSettings settings = new SpamSettings(context);
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        if (!isAvailable() || !settings.isOn(SpamSettings.GOOGLE_LIST) || settings.intervalHours() == 0) {
            scheduler.cancel(JOB_ID);
            return;
        }
        scheduler.schedule(new JobInfo.Builder(JOB_ID, new ComponentName(context, JOB_SERVICE))
                .setPeriodic(Duration.ofHours(settings.intervalHours()).toMillis())
                .setRequiredNetworkType(settings.isOn(SpamSettings.WIFI_ONLY)
                        ? JobInfo.NETWORK_TYPE_UNMETERED
                        : JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .build());
    }

    /** Phone and Android can remove the job, for example when the user stops the app. */
    static void restoreSchedule(Context context) {
        if (context.getSystemService(JobScheduler.class).getPendingJob(JOB_ID) == null) schedule(context);
    }

    /** Returns false if the download failed. The old list stays then. */
    static boolean update(Context context) {
        SpamSettings settings = new SpamSettings(context);
        String status;
        boolean isUpdated = false;
        try {
            long[] numbers = SpamListReader.read(GoogleServer.send("GetSpamNumbers", TIMEOUT,
                    GoogleServer.field(COUNTRY_FIELD, settings.country())));
            if (numbers.length == 0) throw new IOException("There is no list for this country");
            SpamNumbers.of(context).replace(numbers);
            isUpdated = true;
            status = String.format(Locale.getDefault(), "%,d numbers, updated on %s", numbers.length,
                    DateUtils.formatDateTime(context, System.currentTimeMillis(),
                            DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME));
        } catch (IOException | GeneralSecurityException | RuntimeException exception) {
            Log.e(TAG, "Cannot update the list", exception);
            status = "The last update failed: " + exception.getMessage();
        }
        settings.preferences.edit().putString(SpamSettings.LIST_STATUS, status).apply();
        return isUpdated;
    }
}
