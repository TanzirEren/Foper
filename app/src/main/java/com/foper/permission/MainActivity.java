package com.foper.permission;

import android.app.Activity;
import android.os.Bundle;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Check and request Photos & Videos permission
        FoperPermission.checkAndRequest(this);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        FoperPermission.onRequestPermissionsResult(this, requestCode, permissions, grantResults);
    }
}
