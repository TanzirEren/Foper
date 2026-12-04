package com.foper.permission;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

/**
 * Foper - universal "Photos & Videos" permission gate.
 *
 * Pure Java, framework APIs only (no AndroidX), so it works inside any target app.
 * Entry point for the smali hook:
 *   invoke-static {p0}, Lcom/foper/permission/FoperPermission;->check(Landroid/app/Activity;)V
 *
 * Logic:
 *  - Permission already granted  -> nothing is shown.
 *  - Otherwise show a dialog with [Allow] and [Exit].
 *      Allow -> system permission dialog. Granted -> done. Denied -> dialog again
 *               (if permanently denied, the app settings page is opened).
 *      Exit  -> app closes.
 */
public final class FoperPermission {

    private static final int REQUEST_CODE = 7391;
    private static Watcher sWatcher;

    private FoperPermission() {}

    /** Call this from the target activity's onCreate. */
    public static void check(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 23) {
            return; // below Android 6 permissions are granted at install time
        }
        if (isGranted(activity)) {
            return;
        }
        if (sWatcher != null) {
            sWatcher.detach();
        }
        sWatcher = new Watcher(activity);
        sWatcher.attach();
        sWatcher.showDialog();
    }

    private static String[] permissions() {
        if (Build.VERSION.SDK_INT >= 34) {
            return new String[] {
                "android.permission.READ_MEDIA_IMAGES",
                "android.permission.READ_MEDIA_VIDEO",
                "android.permission.READ_MEDIA_VISUAL_USER_SELECTED"
            };
        } else if (Build.VERSION.SDK_INT >= 33) {
            return new String[] {
                "android.permission.READ_MEDIA_IMAGES",
                "android.permission.READ_MEDIA_VIDEO"
            };
        }
        return new String[] { "android.permission.READ_EXTERNAL_STORAGE" };
    }

    private static boolean has(Activity a, String perm) {
        return a.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean isGranted(Activity a) {
        if (Build.VERSION.SDK_INT >= 33) {
            if (has(a, "android.permission.READ_MEDIA_IMAGES")
                    && has(a, "android.permission.READ_MEDIA_VIDEO")) {
                return true;
            }
            // Android 14+: user chose "Select photos and videos" (partial access)
            return Build.VERSION.SDK_INT >= 34
                    && has(a, "android.permission.READ_MEDIA_VISUAL_USER_SELECTED");
        }
        return has(a, "android.permission.READ_EXTERNAL_STORAGE");
    }

    private static boolean canAskAgain(Activity a) {
        for (String p : permissions()) {
            if (a.shouldShowRequestPermissionRationale(p)) {
                return true;
            }
        }
        return false;
    }

    /** Watches the target activity so we can re-check after the system dialog closes. */
    private static final class Watcher implements Application.ActivityLifecycleCallbacks {
        private final Activity target;
        private AlertDialog dialog;
        private boolean requested;

        Watcher(Activity target) {
            this.target = target;
        }

        void attach() {
            target.getApplication().registerActivityLifecycleCallbacks(this);
        }

        void detach() {
            try {
                target.getApplication().unregisterActivityLifecycleCallbacks(this);
            } catch (Throwable ignored) {
            }
            dismiss();
            if (sWatcher == this) {
                sWatcher = null;
            }
        }

        private void dismiss() {
            try {
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {
            }
            dialog = null;
        }

        void showDialog() {
            if (target.isFinishing() || (dialog != null && dialog.isShowing())) {
                return;
            }
            try {
                AlertDialog.Builder b = new AlertDialog.Builder(target);
                b.setTitle("Photos & Videos Permission");
                b.setMessage("This app needs access to your Photos & Videos to work properly.");
                b.setCancelable(false);
                b.setPositiveButton("Allow", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        dialog = null;
                        requested = true;
                        target.requestPermissions(permissions(), REQUEST_CODE);
                    }
                });
                b.setNegativeButton("Exit", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        dialog = null;
                        target.finishAffinity();
                        System.exit(0);
                    }
                });
                dialog = b.create();
                dialog.show();
            } catch (Throwable ignored) {
                dialog = null;
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (activity != target) {
                return;
            }
            if (isGranted(target)) {
                detach(); // permission allowed -> never show the dialog again
                return;
            }
            if (requested) {
                requested = false;
                if (!canAskAgain(target)) {
                    // Permanently denied: the only way left is the app settings page
                    openSettings();
                    return;
                }
            }
            showDialog();
        }

        private void openSettings() {
            try {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(Uri.fromParts("package", target.getPackageName(), null));
                target.startActivity(i);
            } catch (Throwable ignored) {
                showDialog();
            }
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (activity == target) {
                detach();
            }
        }

        @Override public void onActivityCreated(Activity a, Bundle s) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityPaused(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle s) {}
    }
}
