package com.foper.permission;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/** Demo launcher so the Foper APK itself can be installed and tested. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("Foper test screen");
        tv.setPadding(48, 96, 48, 48);
        setContentView(tv);
        FoperPermission.check(this);
    }
}
