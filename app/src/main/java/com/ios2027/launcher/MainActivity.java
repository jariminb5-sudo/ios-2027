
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
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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

    private int page = 0;
    private static final int PAGE_SIZE = 20;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        try {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(
                Color.rgb(12, 19, 42)
            );

            buildUi();
            loadApps();
            renderPage();
            updateClock();

        } catch (Throwable error) {
            showError(error);
        }
    }

    private void showError(Throwable error) {
        String message = error.getClass().getSimpleName()
            + "\n" + String.valueOf(error.getMessage());

        TextView errorView = new TextView(this);
        errorView.setText(
            "IOS 2027 Startup Error\n\n" + message
        );
        errorView.setTextColor(Color.WHITE);
        errorView.setTextSize(16);
        errorView.setPadding(dp(24), dp(60), dp(24), dp(30));
        errorView.setBackgroundColor(Color.rgb(25, 25, 35));

        setContentView(errorView);
    }

    private int dp(int value) {
        return Math.round(
            value * getResources().getDisplayMetrics().density
        );
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private void buildUi() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        root.setPadding(
            dp(18), dp(45), dp(18), dp(14)
        );

        GradientDrawable background =
            new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                    Color.rgb(12, 27, 67),
                    Color.rgb(42, 69, 125),
                    Color.rgb(12, 17, 42)
                }
            );

        root.setBackground(background);

        clock = new TextView(this);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(46);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(
            Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )
        );

        root.addView(
            clock,
            new LinearLayout.LayoutParams(
                -1, dp(65)
            )
        );

        TextView date = new TextView(this);

        date.setText(
            new SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            ).format(new Date())
        );

        date.setTextColor(0xFFDCE7FF);
        date.setTextSize(14);
        date.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams dateParams =
            new LinearLayout.LayoutParams(-1, dp(35));

        dateParams.bottomMargin = dp(18);

        root.addView(date, dateParams);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);

        LinearLayout.LayoutParams gridParams =
            new LinearLayout.LayoutParams(
                -1, 0, 1f
            );

        root.addView(appGrid, gridParams);

        TextView dots = new TextView(this);
        dots.setText("●  ○  ○");
        dots.setTextColor(Color.WHITE);
        dots.setGravity(Gravity.CENTER);
        dots.setTextSize(12);

        root.addView(
            dots,
            new LinearLayout.LayoutParams(
                -1, dp(35)
            )
        );

        dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);

        dock.setPadding(
            dp(8), dp(8), dp(8), dp(8)
        );

        dock.setBackground(
            rounded(0x55FFFFFF, 28)
        );

        root.addView(
            dock,
            new LinearLayout.LayoutParams(
                -1, dp(85)
            )
        );

        setContentView(root);
    }

    private void loadApps() {

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> installedApps =
            pm.queryIntentActivities(intent, 0);

        Collections.sort(
            installedApps,
            new Comparator<ResolveInfo>() {
                @Override
                public int compare(
                    ResolveInfo a,
                    ResolveInfo b
                ) {
                    return a.loadLabel(pm).toString()
                        .compareToIgnoreCase(
                            b.loadLabel(pm).toString()
                        );
                }
            }
        );

        apps.clear();

        for (ResolveInfo info : installedApps) {
            if (!info.activityInfo.packageName.equals(
                getPackageName()
            )) {
                apps.add(info);
            }
        }
    }

    private void renderPage() {

        appGrid.removeAllViews();
        dock.removeAllViews();

        int start = page * PAGE_SIZE;
        int end = Math.min(
            apps.size(), start + PAGE_SIZE
        );

        for (int i = start; i < end; i++) {

            GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

            params.width = 0;
            params.height = dp(82);
            params.columnSpec =
                GridLayout.spec(
                    GridLayout.UNDEFINED, 1f
                );

            appGrid.addView(
                appTile(apps.get(i)), params
            );
        }

        List<ResolveInfo> dockApps = new ArrayList<>();

        for (int i = 0;
             i < Math.min(4, apps.size());
             i++) {

            dockApps.add(apps.get(i));
        }

        for (ResolveInfo info : dockApps) {

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                    0, dp(68), 1f
                );

            dock.addView(
                appTile(info), params
            );
        }
    }

    private View appTile(ResolveInfo info) {

        LinearLayout item = new LinearLayout(this);

        item.setOrientation(
            LinearLayout.VERTICAL
        );

        item.setGravity(Gravity.CENTER);

        item.setPadding(
            dp(2), dp(4), dp(2), dp(4)
        );

        ImageView icon = new ImageView(this);

        icon.setImageDrawable(
            info.loadIcon(getPackageManager())
        );

        icon.setScaleType(
            ImageView.ScaleType.FIT_CENTER
        );

        item.addView(
            icon,
            new LinearLayout.LayoutParams(
                dp(48), dp(48)
            )
        );

        TextView label = new TextView(this);

        label.setText(
            info.loadLabel(getPackageManager())
        );

        label.setTextColor(Color.WHITE);
        label.setTextSize(10);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);

        item.addView(
            label,
            new LinearLayout.LayoutParams(
                -1, dp(20)
            )
        );

        item.setOnClickListener(v -> {

            try {

                Intent launchIntent =
                    getPackageManager()
                    .getLaunchIntentForPackage(
                        info.activityInfo.packageName
                    );

                if (launchIntent != null) {
                    startActivity(launchIntent);
                }

            } catch (Exception error) {

                Toast.makeText(
                    this,
                    "Unable to open application",
                    Toast.LENGTH_SHORT
                ).show();
            }
        });

        return item;
    }

    private void updateClock() {

        if (clock == null) return;

        clock.setText(
            new SimpleDateFormat(
                "h:mm",
                Locale.getDefault()
            ).format(new Date())
        );

        clock.postDelayed(
            this::updateClock,
            30000
        );
    }

    @Override
    public void onBackPressed() {

        new AlertDialog.Builder(this)
            .setTitle("IOS 2027")
            .setMessage(
                "Press the Home button to return to your launcher."
            )
            .setPositiveButton("OK", null)
            .show();
    }
}
