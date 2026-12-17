package com.mrjackychung.tzwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class SimWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        Intent i = new Intent(ctx, SwitchActivity.class).putExtra("mode", "sim");
        PendingIntent pi = PendingIntent.getActivity(ctx, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_sim);
        views.setOnClickPendingIntent(R.id.sim_root, pi);
        mgr.updateAppWidget(ids, views);
    }
}
