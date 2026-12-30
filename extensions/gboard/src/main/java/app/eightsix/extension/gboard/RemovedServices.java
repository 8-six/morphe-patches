package app.eightsix.extension.gboard;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;

/** Called in place of the methods of the same name that start a removed service. */
@SuppressWarnings("unused")
public final class RemovedServices {
    private RemovedServices() {
    }

    /** Android throws when the service of a job is not in the manifest. */
    public static int schedule(JobScheduler scheduler, JobInfo job) {
        boolean isRemoved = job.getService().getClassName().startsWith("com.google.android.gms.learning.");
        return isRemoved ? JobScheduler.RESULT_FAILURE : scheduler.schedule(job);
    }
}
