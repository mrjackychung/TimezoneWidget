package com.mrjackychung.tzwidget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.widget.RemoteViews;
import android.widget.Toast;

public class HonoluluWidget extends AppWidgetProvider {
    static final String ACTION_SWITCH = "com.mrjackychung.tzwidget.SWITCH";
    static final String TZ = "Pacific/Honolulu";
    static final String HOME_TZ = "Australia/Sydney";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget);
        Intent i = new Intent(ctx, HonoluluWidget.class).setAction(ACTION_SWITCH);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.root, pi);
        mgr.updateAppWidget(ids, views);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        if (!ACTION_SWITCH.equals(intent.getAction())) return;
        try {
            // Turn off automatic time zone first (needs WRITE_SECURE_SETTINGS if granted)
            try {
                Settings.Global.putInt(ctx.getContentResolver(), "auto_time_zone", 0);
            } catch (Exception ignored) { }
            // Re-read the real system zone (the cached default can be stale)
            java.util.TimeZone.setDefault(null);
            boolean inHonolulu = TZ.equals(java.util.TimeZone.getDefault().getID());
            String target = inHonolulu ? HOME_TZ : TZ;
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            am.setTimeZone(target);
            Toast.makeText(ctx, inHonolulu ? "已切回 Sydney 時區" : "已切換到 Honolulu 時區",
                    Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            Toast.makeText(ctx, "沒有權限，請先用 adb 授權（見 README），或手動選擇時區", Toast.LENGTH_LONG).show();
            Intent s = new Intent(Settings.ACTION_DATE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(s);
        }
    }
}
