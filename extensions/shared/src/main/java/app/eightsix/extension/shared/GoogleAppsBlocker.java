package app.eightsix.extension.shared;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.ContentProviderClient;
import android.content.ContentProviderOperation;
import android.content.ContentProviderResult;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.OperationApplicationException;
import android.content.ServiceConnection;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.ResolveInfo;
import android.content.res.AssetFileDescriptor;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import android.view.textclassifier.TextClassificationManager;
import android.view.textclassifier.TextClassifier;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * Called in place of the methods of the same name that reach another app. A call to a Google app gets the answer it
 * would get if that app was not installed.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class GoogleAppsBlocker {
    private static final String TAG = "GoogleAppsBlocker";

    /** The authorities of these apps do not start with the name of the package. */
    private static final Map<String, String> OWN_AUTHORITIES = Map.of(
            "com.google.android.apps.docs.editors.docs", "com.google.android.apps.docs.editors.kix",
            "com.google.android.apps.docs.editors.sheets", "com.google.android.apps.docs.editors.trix");

    private GoogleAppsBlocker() {
    }

    public static Account[] getAccounts(AccountManager manager) {
        return new Account[0];
    }

    public static Account[] getAccountsByType(AccountManager manager, String type) {
        return "com.google".equals(type) ? new Account[0] : manager.getAccountsByType(type);
    }

    /** On phones from Google, the text classifier of the system is a Google app. */
    public static TextClassifier getTextClassifier(TextClassificationManager manager) {
        return TextClassifier.NO_OP;
    }

    public static Context createPackageContext(Context context, String packageName, int flags)
            throws NameNotFoundException {
        if (isGoogleApp(packageName, context.getPackageName())) throw new NameNotFoundException(packageName);
        return context.createPackageContext(packageName, flags);
    }

    public static void startActivity(Context context, Intent intent) {
        if (!blocksActivity(context, intent)) context.startActivity(intent);
    }

    public static void startActivity(Context context, Intent intent, Bundle options) {
        if (!blocksActivity(context, intent)) context.startActivity(intent, options);
    }

    public static void startActivities(Context context, Intent[] intents, Bundle options) {
        if (!blocksAnyActivity(context, intents)) context.startActivities(intents, options);
    }

    public static void startActivityForResult(Activity activity, Intent intent, int requestCode) {
        if (!blocksActivity(activity, intent)) activity.startActivityForResult(intent, requestCode);
    }

    public static void startActivityForResult(Activity activity, Intent intent, int requestCode, Bundle options) {
        if (!blocksActivity(activity, intent)) activity.startActivityForResult(intent, requestCode, options);
    }

    public static boolean bindService(Context context, Intent intent, ServiceConnection connection, int flags) {
        return !blocksService(context, intent) && context.bindService(intent, connection, flags);
    }

    @SuppressLint("NewApi") // The app makes the same call.
    public static boolean bindService(Context context, Intent intent, int flags, Executor executor,
                                      ServiceConnection connection) {
        return !blocksService(context, intent) && context.bindService(intent, flags, executor, connection);
    }

    @SuppressLint({"NewApi", "MissingPermission"}) // The app makes the same call.
    public static boolean bindServiceAsUser(Context context, Intent intent, ServiceConnection connection, int flags,
                                            UserHandle user) {
        return !blocksService(context, intent) && context.bindServiceAsUser(intent, connection, flags, user);
    }

    public static ComponentName startService(Context context, Intent intent) {
        return blocksService(context, intent) ? null : context.startService(intent);
    }

    public static ComponentName startForegroundService(Context context, Intent intent) {
        return blocksService(context, intent) ? null : context.startForegroundService(intent);
    }

    public static void sendBroadcast(Context context, Intent intent) {
        if (!namesGoogleApp(context, intent)) context.sendBroadcast(intent);
    }

    public static Cursor query(ContentResolver resolver, Uri uri, String[] projection, String selection,
                               String[] selectionArguments, String sortOrder) {
        return blocksProvider(uri) ? null
                : resolver.query(uri, projection, selection, selectionArguments, sortOrder);
    }

    public static Uri insert(ContentResolver resolver, Uri uri, ContentValues values) {
        return blocksProvider(uri) ? null : resolver.insert(uri, values);
    }

    public static int update(ContentResolver resolver, Uri uri, ContentValues values, String selection,
                             String[] selectionArguments) {
        return blocksProvider(uri) ? 0 : resolver.update(uri, values, selection, selectionArguments);
    }

    public static int delete(ContentResolver resolver, Uri uri, String selection, String[] selectionArguments) {
        return blocksProvider(uri) ? 0 : resolver.delete(uri, selection, selectionArguments);
    }

    public static ContentProviderResult[] applyBatch(ContentResolver resolver, String authority,
                                                     ArrayList<ContentProviderOperation> operations)
            throws OperationApplicationException, RemoteException {
        return blocksAuthority(authority) ? new ContentProviderResult[0] : resolver.applyBatch(authority, operations);
    }

    public static String getType(ContentResolver resolver, Uri uri) {
        return blocksProvider(uri) ? null : resolver.getType(uri);
    }

    public static InputStream openInputStream(ContentResolver resolver, Uri uri) throws FileNotFoundException {
        requireAllowed(uri);
        return resolver.openInputStream(uri);
    }

    public static ParcelFileDescriptor openFileDescriptor(ContentResolver resolver, Uri uri, String mode)
            throws FileNotFoundException {
        requireAllowed(uri);
        return resolver.openFileDescriptor(uri, mode);
    }

    public static ParcelFileDescriptor openFileDescriptor(ContentResolver resolver, Uri uri, String mode,
                                                          CancellationSignal signal) throws FileNotFoundException {
        requireAllowed(uri);
        return resolver.openFileDescriptor(uri, mode, signal);
    }

    public static AssetFileDescriptor openAssetFileDescriptor(ContentResolver resolver, Uri uri, String mode)
            throws FileNotFoundException {
        requireAllowed(uri);
        return resolver.openAssetFileDescriptor(uri, mode);
    }

    public static void registerContentObserver(ContentResolver resolver, Uri uri, boolean notifyForDescendants,
                                               ContentObserver observer) {
        if (!blocksProvider(uri)) resolver.registerContentObserver(uri, notifyForDescendants, observer);
    }

    public static ContentProviderClient acquireUnstableContentProviderClient(ContentResolver resolver, Uri uri) {
        return blocksProvider(uri) ? null : resolver.acquireUnstableContentProviderClient(uri);
    }

    public static ContentProviderClient acquireUnstableContentProviderClient(ContentResolver resolver, String name) {
        return blocksAuthority(name) ? null : resolver.acquireUnstableContentProviderClient(name);
    }

    private static boolean blocksAnyActivity(Context context, Intent[] intents) {
        for (Intent intent : intents) {
            if (blocksActivity(context, intent)) return true;
        }
        return false;
    }

    private static boolean blocksActivity(Context context, Intent intent) {
        if (namesGoogleApp(context, intent)) return true;
        // The browser that opens a link is the choice of the user, even when it is Chrome.
        String scheme = intent.getScheme();
        if (namesApp(intent) || "https".equals(scheme) || "http".equals(scheme)) return false;

        ResolveInfo app = context.getPackageManager().resolveActivity(intent, 0);
        return app != null && blocks(app.activityInfo.packageName, context.getPackageName());
    }

    private static boolean blocksService(Context context, Intent intent) {
        if (namesGoogleApp(context, intent)) return true;
        if (namesApp(intent)) return false;

        for (ResolveInfo service : context.getPackageManager().queryIntentServices(intent, 0)) {
            if (blocks(service.serviceInfo.packageName, context.getPackageName())) return true;
        }
        return false;
    }

    private static boolean namesApp(Intent intent) {
        return intent.getPackage() != null || intent.getComponent() != null;
    }

    private static boolean namesGoogleApp(Context context, Intent intent) {
        String ownPackage = context.getPackageName();
        ComponentName component = intent.getComponent();
        return blocks(intent.getPackage(), ownPackage)
                || component != null && blocks(component.getPackageName(), ownPackage);
    }

    private static void requireAllowed(Uri uri) throws FileNotFoundException {
        if (blocksProvider(uri)) throw new FileNotFoundException(uri.toString());
    }

    private static boolean blocksProvider(Uri uri) {
        return ContentResolver.SCHEME_CONTENT.equals(uri.getScheme()) && blocksAuthority(uri.getAuthority());
    }

    private static boolean blocksAuthority(String authority) {
        // The authority of another user's provider is "10@com.example".
        String name = authority.substring(authority.indexOf('@') + 1);
        String ownPackage = Application.getProcessName().split(":")[0];
        String ownAuthority = OWN_AUTHORITIES.get(ownPackage);
        if (ownAuthority != null && (name + ".").startsWith(ownAuthority + ".")) return false;
        return blocks(name, ownPackage);
    }

    private static boolean blocks(String name, String ownPackage) {
        if (!isGoogleApp(name, ownPackage)) return false;
        Log.i(TAG, "Blocked " + name);
        return true;
    }

    private static boolean isGoogleApp(String name, String ownPackage) {
        return name != null
                && !name.equals(ownPackage)
                && !name.startsWith(ownPackage + ".")
                && (name.startsWith("com.google.") || name.startsWith("com.android.vending"));
    }
}
