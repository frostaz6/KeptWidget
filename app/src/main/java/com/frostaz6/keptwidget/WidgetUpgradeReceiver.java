package com.frostaz6.keptwidget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Rebuild all existing widgets after an APK upgrade.
 * This replaces stale pre-v0.4 PendingIntent templates without making users
 * remove and re-add their home screen widgets.
 */
public final class WidgetUpgradeReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if(intent != null && Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction()))
            CollectionWidgetProvider.refreshAll(context.getApplicationContext());
    }
}
