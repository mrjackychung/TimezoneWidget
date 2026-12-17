package com.mrjackychung.tzwidget;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import java.util.TimeZone;

/** Quick Settings tile: same action as the widgets. */
public class TzTile extends TileService {
    @Override
    public void onStartListening() { refresh(); }

    @Override
    public void onClick() {
        if (isLocked()) unlockAndRun(this::launch);
        else launch();
    }

    private void launch() {
        Intent i = new Intent(this, SwitchActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pi = PendingIntent.getActivity(this, 3, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pi);
        } else {
            startActivityAndCollapse(i);
        }
    }

    private void refresh() {
        Tile t = getQsTile();
        if (t == null) return;
        TimeZone.setDefault(null);
        TimeZone cur = TimeZone.getDefault();
        boolean inH = cur.getID().equals(TzService.HONOLULU)
                || cur.hasSameRules(TimeZone.getTimeZone(TzService.HONOLULU));
        String id = cur.getID();
        String city = id.contains("/") ? id.substring(id.indexOf('/') + 1).replace('_', ' ') : id;
        t.setIcon(Icon.createWithResource(this, R.drawable.ic_tile));
        t.setLabel("時區切換");
        if (Build.VERSION.SDK_INT >= 29) t.setSubtitle(inH ? "目前：Honolulu" : "目前：" + city);
        t.setState(inH ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
