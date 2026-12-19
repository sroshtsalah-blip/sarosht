package com.sarosht.calendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class SaroshtWidgetProvider extends AppWidgetProvider {
    public static final String PREFS_NAME = "sarosht_widget_prefs";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, SaroshtWidgetProvider.class));
        for (int id : ids) {
            updateSingleWidget(context, manager, id);
        }
    }

    private static void updateSingleWidget(Context context, AppWidgetManager manager, int widgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String dateText = prefs.getString("dateText", "افتح التطبيق للتحديث");
        String cycleText = prefs.getString("cycleText", "دور العمل الأول");
        String spendText = prefs.getString("spendText", "مصروف الشهر: 0 د.ع");
        String dayNumber = prefs.getString("dayNumber", "١");

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_sarosht);
        views.setTextViewText(R.id.widget_title, "تقويم البطاقة البنزين");
        views.setTextViewText(R.id.widget_date, dateText);
        views.setTextViewText(R.id.widget_cycle, cycleText);
        views.setTextViewText(R.id.widget_spend, spendText);
        views.setTextViewText(R.id.widget_day_num, dayNumber);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

        manager.updateAppWidget(widgetId, views);
    }
}
