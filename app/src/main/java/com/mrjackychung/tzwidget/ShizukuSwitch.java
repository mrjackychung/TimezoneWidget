package com.mrjackychung.tzwidget;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

import rikka.shizuku.Shizuku;

final class ShizukuSwitch {
    static final String TZ = "Pacific/Honolulu";
    static final String HOME = "Australia/Sydney";

    static void toast(Context c, String msg) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(c, msg, Toast.LENGTH_LONG).show());
    }

    /** Blocking. Call from a background thread. Returns false if Shizuku isn't ready. */
    static boolean toggle(Context c) {
        for (int i = 0; i < 30 && !Shizuku.pingBinder(); i++) {
            try { Thread.sleep(100); } catch (InterruptedException ignored) { }
        }
        if (!Shizuku.pingBinder()) {
            toast(c, "Shizuku 沒有在運行，請先開啟 Shizuku 並啟動");
            return false;
        }
        try {
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(100);
                toast(c, "請在 Shizuku 彈窗按「允許」，然後再點一次");
                return false;
            }
            String q = " >/dev/null 2>&1";
            String script =
                "cur=$(getprop persist.sys.timezone); "
              + "if [ \"$cur\" = \"" + TZ + "\" ]; then t=" + HOME + "; else t=" + TZ + "; fi; "
              + "settings put global auto_time_zone 0" + q + "; "
              + "cmd time_zone_detector set_auto_detection_enabled false" + q + "; "
              + "cmd time_zone_detector suggest_manual_time_zone --zone_id $t" + q + "; "
              + "cmd alarm set-timezone $t" + q + "; "
              + "echo $t";
            Method m = Shizuku.class.getDeclaredMethod("newProcess",
                    String[].class, String[].class, String.class);
            m.setAccessible(true);
            Process p = (Process) m.invoke(null,
                    new String[]{"sh", "-c", script}, null, null);
            String last = "";
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) if (!line.trim().isEmpty()) last = line.trim();
            }
            p.waitFor();
            toast(c, last.isEmpty() ? "已執行，但沒有結果" : "已切換到 " + last);
            return true;
        } catch (Throwable t) {
            toast(c, "切換失敗：" + t);
            return false;
        }
    }
}
