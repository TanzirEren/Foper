package com.foper.permission;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;

public class FoperPermission {

    private static final String PREFS_NAME = "foper_prefs";
    private static final String KEY_GRANTED = "photos_videos_granted";
    private static final int REQUEST_CODE = 1001;

    // Static permissions list for Photos & Videos
    private static String[] getPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            // Android 13+
            return new String[]{
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            };
        } else {
            // Android < 13
            return new String[]{
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
        }
    }

    /**
     * Check if Photos & Videos permissions are already granted
     */
    public static boolean isPermissionGranted(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_GRANTED, false)) {
            return true;
        }
        // Double check at runtime
        for (String perm : getPermissions()) {
            if (ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return false;
    }

    /**
     * Mark permission as permanently granted in prefs
     */
    private static void saveGranted(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_GRANTED, true).apply();
    }

    /**
     * Main entry point - call this from your target activity's onCreate
     * If permission already granted, does nothing.
     * If not granted, shows the custom dialog.
     */
    public static void checkAndRequest(final Activity activity) {
        if (isPermissionGranted(activity)) {
            // Already granted - do nothing
            return;
        }
        // Show custom dialog
        showPermissionDialog(activity);
    }

    /**
     * Show the custom permission dialog with Allow and Exit buttons
     */
    private static void showPermissionDialog(final Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Photos & Videos Permission");
        builder.setMessage("This app needs access to your Photos & Videos to work properly.\n\nPlease allow this permission to continue.");
        builder.setCancelable(false);

        // Allow button
        builder.setPositiveButton("Allow", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                requestPermissions(activity);
            }
        });

        // Exit button
        builder.setNegativeButton("Exit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                activity.finishAffinity();
                System.exit(0);
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Request the actual system permissions
     */
    private static void requestPermissions(Activity activity) {
        ActivityCompat.requestPermissions(activity, getPermissions(), REQUEST_CODE);
    }

    /**
     * Call this from your activity's onRequestPermissionsResult
     */
    public static void onRequestPermissionsResult(
            Activity activity,
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        if (requestCode == REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                saveGranted(activity);
                // Permission granted - app continues
            } else {
                // Permission denied - show dialog again or exit
                showPermissionDialog(activity);
            }
        }
    }
}
