package io.github.rajbb429.ribwork;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

/** Two buttons that open the app and begin: a breath hold, or the last calming breath used. */
public class BreatheWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.breathe_widget);
        views.setOnClickPendingIntent(R.id.widget_hold, start(context, "hold"));
        views.setOnClickPendingIntent(R.id.widget_calm, start(context, "calm"));
        manager.updateAppWidget(ids, views);
    }

    // The page reads this link; see openLaunch() in breathe/index.html.
    private static PendingIntent start(Context context, String exercise) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("ribwork://start?ex=" + exercise))
            .setClass(context, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
