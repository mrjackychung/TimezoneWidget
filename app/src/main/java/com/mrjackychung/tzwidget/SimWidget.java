package com.mrjackychung.tzwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.widget.RemoteViews;

public class SimWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        Intent i = new Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS);
        if (i.resolveActivity(ctx.getPackageManager()) == null) {
            i = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(ctx, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_sim);
        views.setOnClickPendingIntent(R.id.sim_root, pi);
        mgr.updateAppWidget(ids, views);
    }
}
