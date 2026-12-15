package com.mrjackychung.tzwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class HonoluluWidget extends AppWidgetProvider {
    static final String ACTION_SWITCH = "com.mrjackychung.tzwidget.SWITCH";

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
        final Context app = ctx.getApplicationContext();
        final BroadcastReceiver.PendingResult pr = goAsync();
        new Thread(() -> {
            try { ShizukuSwitch.toggle(app); } finally { pr.finish(); }
        }).start();
    }
}
