package com.mostafa.worldclock;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    static final String[] ID = {"Africa/Cairo", "Asia/Riyadh", "Asia/Dubai", "Europe/Istanbul", "Europe/London", "Europe/Paris",
        "Europe/Moscow", "America/New_York", "America/Los_Angeles", "Asia/Shanghai", "Asia/Tokyo", "Australia/Sydney"};
    static final String[] EN = {"Cairo", "Riyadh", "Dubai", "Istanbul", "London", "Paris", "Moscow", "New York", "Los Angeles", "Beijing", "Tokyo", "Sydney"};
    static final String[] AR = {"القاهرة", "الرياض", "دبي", "إسطنبول", "لندن", "باريس", "موسكو", "نيويورك", "لوس أنجلوس", "بكين", "طوكيو", "سيدني"};
    final Handler h = new Handler();
    final TextView[] time = new TextView[12];
    final TextView[] sub = new TextView[12];
    boolean is24 = true;
    Button toggle;

    final Runnable tick = new Runnable() {
        public void run() { update(); h.postDelayed(this, 1000); }
    };

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("World Clock", "ساعة العالم"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        toggle = new Button(this);
        toggle.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { is24 = !is24; update(); } });
        root.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
        for (int i = 0; i < 12; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, dp(10), 0, dp(10));
            TextView name = new TextView(this);
            name.setText(ar ? AR[i] : EN[i]);
            name.setTextSize(16);
            row.addView(name, new LinearLayout.LayoutParams(-1, -2));
            time[i] = new TextView(this);
            time[i].setTextSize(28);
            row.addView(time[i], new LinearLayout.LayoutParams(-1, -2));
            sub[i] = new TextView(this);
            sub[i].setTextSize(14);
            row.addView(sub[i], new LinearLayout.LayoutParams(-1, -2));
            root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        setContentView(sv);
    }

    @Override
    protected void onResume() { super.onResume(); h.post(tick); }

    @Override
    protected void onPause() { super.onPause(); h.removeCallbacks(tick); }

    void update() {
        toggle.setText(is24 ? t("24-hour (tap for 12-hour)", "24 ساعة (اضغط لـ 12 ساعة)") : t("12-hour (tap for 24-hour)", "12 ساعة (اضغط لـ 24 ساعة)"));
        Date now = new Date();
        Calendar local = Calendar.getInstance();
        int localDay = local.get(Calendar.YEAR) * 1000 + local.get(Calendar.DAY_OF_YEAR);
        for (int i = 0; i < 12; i++) {
            TimeZone tz = TimeZone.getTimeZone(ID[i]);
            SimpleDateFormat tf = new SimpleDateFormat(is24 ? "HH:mm:ss" : "hh:mm:ss a", Locale.getDefault());
            tf.setTimeZone(tz);
            SimpleDateFormat df = new SimpleDateFormat("EEE d MMM", Locale.getDefault());
            df.setTimeZone(tz);
            Calendar c = Calendar.getInstance(tz);
            c.setTime(now);
            int day = c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR);
            String rel = day == localDay ? t("today", "النهارده") : (day > localDay ? t("next day", "اليوم اللي بعده") : t("previous day", "اليوم اللي قبله"));
            if (c.get(Calendar.YEAR) != local.get(Calendar.YEAR) && Math.abs(c.get(Calendar.YEAR) - local.get(Calendar.YEAR)) == 1) {
                rel = c.get(Calendar.YEAR) > local.get(Calendar.YEAR) ? t("next day", "اليوم اللي بعده") : t("previous day", "اليوم اللي قبله");
            }
            time[i].setText(tf.format(now));
            sub[i].setText(df.format(now) + "  (" + rel + ")");
        }
    }
}
