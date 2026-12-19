package com.sarosht.calendar;

import android.annotation.SuppressLint;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private long lastBackTime = 0;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        webView.setBackgroundColor(Color.parseColor("#050a24"));
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new WidgetBridge(), "SaroshtBridge");

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setTextZoom(100);

        webView.loadUrl("file:///android_asset/www/index.html");

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // 1) if a sheet (settings / day entry) is open, close it
                // 2) otherwise require two back presses to exit
                webView.evaluateJavascript(
                        "(function(){return window.__saroshtBack ? window.__saroshtBack() : false;})()",
                        value -> {
                            if ("true".equals(value)) return;
                            long now = SystemClock.elapsedRealtime();
                            if (now - lastBackTime < 2000) {
                                finish();
                            } else {
                                lastBackTime = now;
                                Toast.makeText(MainActivity.this,
                                        "اضغط رجوع مرة ثانية للخروج",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }

    public class WidgetBridge {
        @JavascriptInterface
        public void syncWidget(String jsonPayload) {
            try {
                JSONObject obj = new JSONObject(jsonPayload);
                SharedPreferences prefs = getSharedPreferences(SaroshtWidgetProvider.PREFS_NAME, MODE_PRIVATE);
                prefs.edit()
                        .putString("dateText", obj.optString("dateText", ""))
                        .putString("cycleText", obj.optString("cycleText", ""))
                        .putString("countdownText", obj.optString("countdownText", ""))
                        .putString("spendText", obj.optString("spendText", ""))
                        .putString("refillsText", obj.optString("refillsText", ""))
                        .putString("dayNumber", obj.optString("dayNumber", "١"))
                        .putString("daysLeftNum", obj.optString("daysLeftNum", "٢"))
                        .putString("daysLeftUnit", obj.optString("daysLeftUnit", "يوم للتجديد"))
                        .putString("activationText", obj.optString("activationText", ""))
                        .putString("renewalText", obj.optString("renewalText", ""))
                        .putString("forecast", obj.optJSONArray("forecast") != null ? obj.optJSONArray("forecast").toString() : "[]")
                        .apply();
                runOnUiThread(() -> {
                    SaroshtWidgetProvider.refreshAll(MainActivity.this);
                    SaroshtMiniWidgetProvider.refreshAll(MainActivity.this);
                });
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public void pinMiniWidget() {
            requestPin(SaroshtMiniWidgetProvider.class, "تقويم البطاقة البنزين - أيام نافذة للبطاقة (2×2)");
        }

        @JavascriptInterface
        public void pinWidget() {
            requestPin(SaroshtWidgetProvider.class, "تقويم البطاقة البنزين - شاشة كاملة (4×2)");
        }

        private void requestPin(Class<?> providerClass, String fallbackMsg) {
            runOnUiThread(() -> {
                try {
                    AppWidgetManager manager = getSystemService(AppWidgetManager.class);
                    ComponentName provider = new ComponentName(MainActivity.this, providerClass);
                    if (manager != null && manager.isRequestPinAppWidgetSupported()) {
                        boolean ok = manager.requestPinAppWidget(provider, null, null);
                        if (ok) return;
                    }
                } catch (Exception ignored) {
                }
                Toast.makeText(
                        MainActivity.this,
                        "الشاشة الرئيسية ما تدعم الإضافة التلقائية. اضغط مطولاً على الشاشة الرئيسية ← الأدوات المصغرة ← " + fallbackMsg,
                        Toast.LENGTH_LONG
                ).show();
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
