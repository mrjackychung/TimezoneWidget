package com.mrjackychung.tzwidget;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(48, 48, 48, 48);
        status = new TextView(this);
        status.setTextSize(16);
        Button auth = new Button(this);
        auth.setText("授權 Shizuku");
        auth.setOnClickListener(v -> {
            try {
                if (Shizuku.pingBinder()) Shizuku.requestPermission(100);
            } catch (Throwable ignored) { }
            refresh();
        });
        Button test = new Button(this);
        test.setText("切換時區（測試）");
        test.setOnClickListener(v -> new Thread(() -> ShizukuSwitch.toggle(getApplicationContext())).start());
        root.addView(status);
        root.addView(auth);
        root.addView(test);
        setContentView(root);
    }

    @Override
    protected void onResume() { super.onResume(); refresh(); }

    void refresh() {
        String s;
        try {
            if (!Shizuku.pingBinder()) s = "Shizuku：未運行（請先開啟 Shizuku 並啟動）";
            else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED)
                s = "Shizuku：已授權 ✅\n回到桌面點 widget 即可切換 Honolulu ⇄ Sydney";
            else s = "Shizuku：運行中，但尚未授權，請按下方按鈕";
        } catch (Throwable t) { s = "Shizuku：" + t; }
        status.setText(s);
    }
}
