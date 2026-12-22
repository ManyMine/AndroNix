package com.oreo.ultimate;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.text.Editable;
import android.text.TextWatcher;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root, appGrid;
    private TextView clock, date;
    private final int bg = Color.rgb(16,19,35);
    private final int panel = Color.rgb(28,33,57);
    private final int accent = Color.rgb(139,124,255);
    private final int white = Color.rgb(245,246,255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildUi();
    }

    private String query = "";
    private final BroadcastReceiver tick = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { updateClock(); }
    };

    @Override protected void onResume() {
        super.onResume();
        IntentFilter f = new IntentFilter(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_TIME_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        registerReceiver(tick, f);
        updateClock();
        loadApps(); // inclui apps instalados desde a última vez
    }

    @Override protected void onPause() {
        unregisterReceiver(tick);
        super.onPause();
    }

    @Override public void onBackPressed() {} // é a tela inicial

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(18), dp(22), dp(14));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(34,42,77), bg, Color.rgb(43,27,69)}));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("OREO  /  ULTIMATE", 13, accent, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(text("●  SYSTEM READY", 10, Color.rgb(121,220,180), true));
        root.addView(top);

        Space gap = new Space(this);
        root.addView(gap, new LinearLayout.LayoutParams(1, dp(28)));

        clock = text("", 52, white, true);
        date = text("", 14, Color.rgb(184,190,215), false);
        root.addView(clock); root.addView(date);
        updateClock();

        TextView heading = text("Seu espaço. Seu Android.", 19, white, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(28); hp.bottomMargin = dp(12);
        root.addView(heading, hp);

        EditText search = new EditText(this);
        search.setHint("⌕  Pesquisar aplicativos");
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(white);
        search.setHintTextColor(Color.rgb(180,185,208));
        search.setPadding(dp(15), dp(12), dp(15), dp(12));
        search.setBackground(shape(panel, dp(18)));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) {
                query = c.toString().trim().toLowerCase();
                loadApps();
            }
            public void afterTextChanged(Editable e) {}
        });
        root.addView(search);

        TextView appsTitle = text("APLICATIVOS", 11, Color.rgb(170,177,205), true);
        LinearLayout.LayoutParams atp = new LinearLayout.LayoutParams(-1, -2);
        atp.topMargin = dp(22); atp.bottomMargin = dp(10);
        root.addView(appsTitle, atp);

        ScrollView scroll = new ScrollView(this);
        appGrid = new LinearLayout(this);
        appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(9), dp(8), dp(9));
        dock.setBackground(shape(Color.argb(220,28,33,57), dp(22)));
        TextView all = text("◉   Todos os aplicativos", 14, white, true);
        all.setGravity(Gravity.CENTER);
        dock.addView(all, new LinearLayout.LayoutParams(-1, dp(42)));
        all.setOnClickListener(v -> search.setText(""));
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.topMargin = dp(12);
        root.addView(dock, dp);
    }

    private void updateClock() {
        String now = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        String today = new SimpleDateFormat("EEEE, dd 'de' MMMM", new Locale("pt","BR")).format(new Date());
        clock.setText(now);
        date.setText(today);
    }

    private void loadApps() {
        appGrid.removeAllViews();
        Intent main = new Intent(Intent.ACTION_MAIN, null);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = pm.queryIntentActivities(main, 0);
        Collections.sort(apps, (a,b) -> String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm))));
        apps.removeIf(r -> !String.valueOf(r.loadLabel(pm)).toLowerCase().contains(query));
        if (apps.isEmpty()) {
            TextView empty = text("Nenhum aplicativo encontrado.", 14, white, false);
            appGrid.addView(empty); return;
        }
        int columns = 3;
        for (int i=0; i<apps.size(); i+=columns) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.TOP);
            for (int j=i; j<Math.min(i+columns, apps.size()); j++) {
                ResolveInfo info = apps.get(j);
                LinearLayout item = new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER);
                item.setPadding(dp(4), dp(12), dp(4), dp(12));
                ImageView icon = new ImageView(this);
                try { icon.setImageDrawable(info.loadIcon(pm)); } catch (Exception ignored) {}
                item.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
                TextView label = text(String.valueOf(info.loadLabel(pm)), 11, white, false);
                label.setGravity(Gravity.CENTER);
                label.setMaxLines(2);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = dp(6);
                item.addView(label, lp);
                item.setOnClickListener(v -> {
                    Intent launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName);
                    if (launch != null) startActivity(launch);
                });
                row.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
            }
            appGrid.addView(row);
        }
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
}
