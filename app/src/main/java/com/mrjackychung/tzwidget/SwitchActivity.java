package com.mrjackychung.tzwidget;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import java.util.TimeZone;

/** Invisible activity launched by the widgets. Starts the service if needed, then the automation. */
public class SwitchActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private int tries;
    private boolean simMode;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        simMode = "sim".equals(getIntent().getStringExtra("mode"));
        if (TzService.instance != null) { go(); return; }
        if (checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED) {
            try {
                enableService();
                TzService.autoMode = true;   // service will switch itself off when finished
                waitForService();
                return;
            } catch (Exception ignored) { }
        }
        fallback();
    }

    private void enableService() {
        ContentResolver cr = getContentResolver();
        String comp = new ComponentName(this, TzService.class).flattenToString();
        String cur = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (cur == null || cur.isEmpty()) cur = comp;
        else if (!cur.contains(comp)) cur = cur + ":" + comp;
        Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, cur);
        Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1);
    }

    private void waitForService() {
        if (TzService.instance != null) { go(); return; }
        if (++tries > 40) { TzService.autoMode = false; fallback(); return; }
        h.postDelayed(this::waitForService, 150);
    }

    private void fallback() {
        Toast.makeText(this, "請先開啟「Honolulu Time」的無障礙服務", Toast.LENGTH_LONG).show();
        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        finish();
    }

    private void go() {
        TzService s = TzService.instance;
        if (simMode) {
            Toast.makeText(this, "切換 CMCC SIM…", Toast.LENGTH_SHORT).show();
            s.beginSim();
            startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            return;
        }
        TimeZone.setDefault(null);
        TimeZone cur = TimeZone.getDefault();
        boolean inSydney = cur.getID().equals(TzService.SYDNEY)
                || cur.hasSameRules(TimeZone.getTimeZone(TzService.SYDNEY));
        String t = inSydney ? TzService.HONOLULU : TzService.SYDNEY;
        Toast.makeText(this, TzService.HONOLULU.equals(t) ? "切換到 Honolulu…" : "切換回 Sydney…",
                Toast.LENGTH_SHORT).show();
        s.begin(t);
        startActivity(new Intent(Settings.ACTION_DATE_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
