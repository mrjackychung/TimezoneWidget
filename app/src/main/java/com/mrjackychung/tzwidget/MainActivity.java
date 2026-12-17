package com.mrjackychung.tzwidget;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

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
        TextView tip = new TextView(this);
        tip.setTextSize(13);
        tip.setPadding(0, 24, 0, 24);
        tip.setText("第一次使用：\n1. 若無法開啟無障礙，先到 設定 → 應用 → Honolulu Time → 右上角 ⋮ → 允許受限制的設定\n2. 按下方按鈕，在「已下載的應用」裡找到 Honolulu Time 並開啟\n3. 回桌面點 widget 即可切換 Honolulu ⇄ Sydney");
        Button info = new Button(this);
        info.setText("① 打開應用資訊（右上角 ⋮ → 允許受限制的設定）");
        info.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))));
        Button a11y = new Button(this);
        a11y.setText("② 開啟無障礙設定");
        a11y.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        Button test = new Button(this);
        test.setText("切換時區（測試）");
        test.setOnClickListener(v -> startActivity(new Intent(this, SwitchActivity.class)));
        root.addView(status);
        root.addView(tip);
        root.addView(info);
        root.addView(a11y);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            Button q = new Button(this);
            q.setText("③ 加到快速設定");
            q.setOnClickListener(v -> {
                android.app.StatusBarManager sbm = getSystemService(android.app.StatusBarManager.class);
                sbm.requestAddTileService(new android.content.ComponentName(this, TzTile.class),
                        "時區切換",
                        android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_tile),
                        getMainExecutor(), r -> { });
            });
            root.addView(q);
            Button q2 = new Button(this);
            q2.setText("④ 加 CMCC SIM 到快速設定");
            q2.setOnClickListener(v -> {
                android.app.StatusBarManager sbm = getSystemService(android.app.StatusBarManager.class);
                sbm.requestAddTileService(new android.content.ComponentName(this, TzSimTile.class),
                        "CMCC SIM",
                        android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_tile),
                        getMainExecutor(), r -> { });
            });
            root.addView(q2);
        }
        root.addView(test);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean auto = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                == android.content.pm.PackageManager.PERMISSION_GRANTED;
        status.setText((TzService.instance != null ? "無障礙服務：目前開啟\n" : "無障礙服務：目前關閉\n")
                + (auto ? "自動開關：已授權 ✅（點 widget 時才自動開啟，切完自動關閉）"
                        : "自動開關：未授權（需電腦用 adb 授權一次，見說明）"));
    }
}
