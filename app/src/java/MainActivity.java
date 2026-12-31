package com.ios2027.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root;
    private GridLayout appGrid;
    private LinearLayout dock;
    private TextView clock;
    private final List<ResolveInfo> apps = new ArrayList<>();
    private float downX, downY;
    private int page = 0;
    private static final int COLUMNS = 4;
    private static final int PAGE_SIZE = 20;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.rgb(12, 19, 42));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        buildUi();
        loadApps();
        renderPage();
        updateClock();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(42), dp(18), dp(14));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(12, 27, 67), Color.rgb(42, 69, 125), Color.rgb(12, 17, 42)});
        root.setBackground(bg);

        clock = new TextView(this);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(42);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clock.setGravity(Gravity.CENTER);
        root.addView(clock, new LinearLayout.LayoutParams(-1, dp(58)));

        TextView date = new TextView(this);
        date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()));
        date.setTextColor(0xFFDCE7FF);
        date.setTextSize(14);
        date.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, dp(28));
        dateLp.bottomMargin = dp(22);
        root.addView(date, dateLp);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(COLUMNS);
        appGrid.setRowCount(5);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        root.addView(appGrid, gridLp);

        TextView pageDots = new TextView(this);
        pageDots.setText("●  ○  ○");
        pageDots.setTextColor(Color.WHITE);
        pageDots.setTextSize(12);
        pageDots.setGravity(Gravity.CENTER);
        pageDots.setPadding(0, dp(8), 0, dp(12));
        root.addView(pageDots);

        dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));
        dock.setBackground(rounded(0x55FFFFFF, dp(28)));
        root.addView(dock, new LinearLayout.LayoutParams(-1, dp(86)));

        setContentView(root);
        root.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = e.getX(); downY = e.getY(); return true;
            }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                float dx = e.getX() - downX;
                if (Math.abs(dx) > dp(55)) {
                    int max = Math.max(0, (apps.size() - 1) / PAGE_SIZE);
                    page = Math.max(0, Math.min(max, page + (dx < 0 ? 1 : -1)));
                    renderPage();
                }
                return true;
            }
            return true;
        });
    }

    private void updateClock() {
        clock.setText(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()));
        clock.postDelayed(this::updateClock, 30000);
    }

    private void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> found = pm.queryIntentActivities(intent, 0);
        Collections.sort(found, Comparator.comparing(
                r -> r.loadLabel(pm).toString().toLowerCase(Locale.ROOT)));
        apps.clear();
        for (ResolveInfo r : found) {
            if (!r.activityInfo.packageName.equals(getPackageName())) apps.add(r);
        }
    }

    private void renderPage() {
        appGrid.removeAllViews();
        int start = page * PAGE_SIZE;
        int end = Math.min(apps.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            appGrid.addView(appTile(apps.get(i)), new GridLayout.LayoutParams());
        }
        dock.removeAllViews();
        List<ResolveInfo> pinned = chooseDockApps();
        for (ResolveInfo r : pinned) {
            View tile = appTile(r);
            dock.addView(tile, new LinearLayout.LayoutParams(0, dp(68), 1f));
        }
    }

    private List<ResolveInfo> chooseDockApps() {
        List<ResolveInfo> result = new ArrayList<>();
        String[] preferred = {"com.android.dialer", "com.google.android.dialer",
                "com.google.android.apps.messaging", "com.android.messaging",
                "com.android.camera", "com.google.android.GoogleCamera",
                "com.android.chrome"};
        for (String p : preferred) {
            for (ResolveInfo r : apps) {
                if (r.activityInfo.packageName.equals(p) && !result.contains(r)) {
                    result.add(r); break;
                }
            }
            if (result.size() == 4) break;
        }
        for (ResolveInfo r : apps) {
            if (result.size() == 4) break;
            if (!result.contains(r)) result.add(r);
        }
        return result;
    }

    private View appTile(ResolveInfo info) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(2), dp(4), dp(2), dp(4));

        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(info.loadIcon(getPackageManager())); }
        catch (Exception ignored) {}
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        item.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView label = new TextView(this);
        label.setText(info.loadLabel(getPackageManager()));
        label.setTextColor(Color.WHITE);
        label.setTextSize(10);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        label.setShadowLayer(3, 1, 1, Color.BLACK);
        item.addView(label, new LinearLayout.LayoutParams(-1, dp(18)));

        item.setOnClickListener(v -> {
            try {
                Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
                if (launch != null) startActivity(launch);
            } catch (Exception ex) {
                Toast.makeText(this, "App could not be opened", Toast.LENGTH_SHORT).show();
            }
        });
        return item;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("IOS 2027")
                .setMessage("To leave the launcher, press the Home button and choose another Home app.")
                .setPositiveButton("OK", null).show();
    }
}
