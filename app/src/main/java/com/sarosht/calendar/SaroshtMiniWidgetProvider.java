package com.sarosht.calendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;

public class SaroshtMiniWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, SaroshtMiniWidgetProvider.class));
        for (int id : ids) {
            updateSingleWidget(context, manager, id);
        }
    }

    private static void updateSingleWidget(Context context, AppWidgetManager manager, int widgetId) {
        SharedPreferences prefs = context.getSharedPreferences(SaroshtWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE);
        String daysLeftNum = prefs.getString("daysLeftNum", "٢");
        String daysLeftUnit = prefs.getString("daysLeftUnit", "أيام نافذة\nللبطاقة");
        String activationText = prefs.getString("activationText", "تفعيل: افتح التطبيق");
        String renewalText = prefs.getString("renewalText", "تجديد: --");

        // Pick today's entry from the forecast saved by the app, so the number
        // keeps counting down every day even if the app is not opened.
        try {
            Calendar c = Calendar.getInstance();
            String key = String.format(java.util.Locale.US, "%04d-%02d-%02d",
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
            JSONArray arr = new JSONArray(prefs.getString("forecast", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (key.equals(o.optString("d"))) {
                    daysLeftNum = o.optString("num", daysLeftNum);
                    daysLeftUnit = o.optString("unit", daysLeftUnit);
                    activationText = o.optString("act", activationText);
                    renewalText = o.optString("renew", renewalText);
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_sarosht_mini);
        views.setTextViewText(R.id.widget_mini_title, "تقويم البطاقة البنزين");
        views.setTextViewText(R.id.widget_mini_days_left, daysLeftNum);
        views.setTextViewText(R.id.widget_mini_days_unit, daysLeftUnit);
        views.setTextViewText(R.id.widget_mini_activation, activationText);
        views.setTextViewText(R.id.widget_mini_renewal, renewalText);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                1,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_mini_root, pendingIntent);

        manager.updateAppWidget(widgetId, views);
    }
}
