package com.mrjackychung.tzwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class HonoluluWidgetSmall extends AppWidgetProvider {
    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_small);
        Intent i = new Intent(ctx, HonoluluWidget.class).setAction(HonoluluWidget.ACTION_SWITCH);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.small_root, pi);
        mgr.updateAppWidget(ids, views);
    }
}
