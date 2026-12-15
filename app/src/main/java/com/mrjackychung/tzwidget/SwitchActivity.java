package com.mrjackychung.tzwidget;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import java.util.TimeZone;

/** Invisible activity launched by the widgets: decides the target zone and starts the automation. */
public class SwitchActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        TzService s = TzService.instance;
        if (s == null) {
            Toast.makeText(this, "請先開啟「Honolulu Time」的無障礙服務", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            finish();
            return;
        }
        TimeZone.setDefault(null);
        String cur = TimeZone.getDefault().getID();
        // Sydney -> Honolulu; anything else (Honolulu, or a half-finished switch) -> back to Sydney
        long now = System.currentTimeMillis();
        boolean inSydney = TimeZone.getTimeZone(TzService.SYDNEY).getOffset(now)
                == TimeZone.getDefault().getOffset(now);
        String t = inSydney ? TzService.HONOLULU : TzService.SYDNEY;
        Toast.makeText(this, TzService.HONOLULU.equals(t) ? "切換到 Honolulu…" : "切換回 Sydney…",
                Toast.LENGTH_SHORT).show();
        s.begin(t);
        startActivity(new Intent(Settings.ACTION_DATE_SETTINGS));
        finish();
    }
}
