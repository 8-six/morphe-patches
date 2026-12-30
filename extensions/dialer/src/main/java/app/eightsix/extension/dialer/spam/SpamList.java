package app.eightsix.extension.dialer.spam;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.text.format.DateUtils;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

/** Downloads the list of spam numbers. The request contains the country, but no number, account or identifier. */
@SuppressWarnings("unused")
public final class SpamList {
    private static final String TAG = "SpamList";
    private static final String ADDRESS =
            "https://telephonyspamprotect-pa.googleapis.com/$rpc/scooby.SpamProtectionService/GetSpamNumbers";

    // The server refuses a request without the name and the certificate of the original app.
    private static final String PACKAGE = "com.google.android.dialer";
    private static final String CERTIFICATE_SHA1 = "203997BC46B8792DC9747ABD230569071F9A0439";

    /** A service of the original manifest, because a mounted app cannot add one. */
    private static final String JOB_SERVICE = "com.android.dialer.spam.inapp.SpamJobService";
    private static final int JOB_ID = 860303;

    private static final int COUNTRY_TAG = 1 << 3 | 2;
    private static final int TIMEOUT_MILLIS = (int) Duration.ofSeconds(30).toMillis();

    private SpamList() {
    }

    /** The patch "Google spam list" replaces the value. */
    public static boolean isAvailable() {
        return false;
    }

    /** The patch "Google spam list" replaces the value with the key of the original app. */
    public static String apiKey() {
        return "";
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
            long[] numbers = SpamListReader.read(download(settings.country()));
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

    private static byte[] download(String country) throws IOException, GeneralSecurityException {
        byte[] name = country.toUpperCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII);
        HttpsURLConnection connection = (HttpsURLConnection) new URL(ADDRESS).openConnection();
        try {
            connection.setSSLSocketFactory(platformTls());
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/x-protobuf");
            connection.setRequestProperty("X-Goog-Api-Key", apiKey());
            connection.setRequestProperty("X-Android-Package", PACKAGE);
            connection.setRequestProperty("X-Android-Cert", CERTIFICATE_SHA1);
            // The default value contains the model of the phone. The server compresses the list only for this word.
            connection.setRequestProperty("User-Agent", "gzip");
            connection.getOutputStream().write(new byte[]{COUNTRY_TAG, (byte) name.length});
            connection.getOutputStream().write(name);

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("The server answered " + code);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream answer = new ByteArrayOutputStream();
                byte[] buffer = new byte[1 << 16];
                for (int count; (count = input.read(buffer)) != -1; ) answer.write(buffer, 0, count);
                return answer.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    /** Phone replaces the default factory with one that fails without Play services. */
    private static SSLSocketFactory platformTls() throws GeneralSecurityException {
        SSLContext context = SSLContext.getInstance("TLS", "AndroidOpenSSL");
        context.init(null, null, null);
        return context.getSocketFactory();
    }
}
