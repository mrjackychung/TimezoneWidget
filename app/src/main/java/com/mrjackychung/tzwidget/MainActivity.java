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
        root.addView(test);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        status.setText(TzService.instance != null ? "無障礙服務：已開啟 ✅" : "無障礙服務：未開啟");
    }
}
