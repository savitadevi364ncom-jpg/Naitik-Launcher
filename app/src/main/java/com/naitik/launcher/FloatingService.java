package com.naitik.launcher;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingService extends Service {

    private WindowManager wm;
    private FrameLayout circleRoot;
    private WindowManager.LayoutParams circleParams;
    private LinearLayout panelView;
    private WindowManager.LayoutParams panelParams;
    private boolean panelOpen = false;

    private boolean crosshairOn = false;
    private View crosshairView;

    private boolean nightFilterOn = false;
    private View filterView;

    private boolean edgeLockOn = false;
    private View edgeLockLeft, edgeLockRight;

    private TextView statsView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable statsRunnable = new Runnable() {
        @Override
        public void run() {
            if (statsView != null) {
                statsView.setText(getStatsText());
            }
            handler.postDelayed(this, 1000);
        }
    };

    private static final String CHANNEL_ID = "naitik_overlay";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, buildNotification());
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        showFloatingCircle();
        handler.post(statsRunnable);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Naitik Overlay", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification() {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b = new Notification.Builder(this, CHANNEL_ID);
        } else {
            b = new Notification.Builder(this);
        }
        return b.setContentTitle("Naitik Launcher Active")
                .setContentText("Tap floating FF icon to open/close panel")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
    }

    private String getStatsText() {
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = registerReceiver(null, ifilter);
        int level = 0;
        int tempTenths = 0;
        if (batteryStatus != null) {
            level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            tempTenths = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
        }
        float tempC = tempTenths / 10.0f;
        boolean shizukuInstalled = false;
        try {
            getPackageManager().getPackageInfo("moe.shizuku.privileged.api", 0);
            shizukuInstalled = true;
        } catch (Exception ignored) {}
        return "🔋 Battery: " + level + "%  |  🌡 Temp: " + tempC + "°C\n"
                + "⚙ Shizuku: " + (shizukuInstalled ? "Installed" : "Not Installed")
                + "  |  ⚡ FF Max Overlay Active";
    }

    private void showFloatingCircle() {
        circleRoot = new FrameLayout(this);
        circleRoot.setBackgroundResource(R.drawable.circle_bg);

        TextView icon = new TextView(this);
        icon.setText("FF");
        icon.setTextColor(Color.parseColor("#00FFAA"));
        icon.setTextSize(18);
        icon.setTypeface(Typeface.DEFAULT_BOLD);
        icon.setGravity(Gravity.CENTER);
        circleRoot.addView(icon);

        int size = 190;
        circleParams = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        circleParams.gravity = Gravity.TOP | Gravity.START;
        circleParams.x = 60;
        circleParams.y = 260;

        final boolean[] moved = {false};

        circleRoot.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float touchX, touchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = circleParams.x;
                        initialY = circleParams.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        moved[0] = false;
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - touchX);
                        int dy = (int) (event.getRawY() - touchY);
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) moved[0] = true;
                        circleParams.x = initialX + dx;
                        circleParams.y = initialY + dy;
                        wm.updateViewLayout(circleRoot, circleParams);
                        if (panelOpen) updatePanelPosition();
                        return true;
                    case MotionEvent.ACTION_UP:
                        return false;
                }
                return false;
            }
        });

        circleRoot.setOnClickListener(v -> {
            if (!moved[0]) togglePanel();
        });

        wm.addView(circleRoot, circleParams);
    }

    private void togglePanel() {
        if (panelOpen) closePanel();
        else openPanel();
    }

    private void openPanel() {
        panelView = new LinearLayout(this);
        panelView.setOrientation(LinearLayout.VERTICAL);
        panelView.setBackgroundResource(R.drawable.panel_bg);
        panelView.setPadding(26, 22, 26, 22);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("NAITIK PANEL • FF MAX");
        title.setTextColor(Color.parseColor("#39C6FF"));
        title.setTextSize(14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleLp);

        TextView close = new TextView(this);
        close.setText("✕");
        close.setTextColor(Color.WHITE);
        close.setTextSize(18);
        close.setPadding(20, 0, 0, 0);
        close.setOnClickListener(v -> closePanel());

        header.addView(title);
        header.addView(close);
        panelView.addView(header);

        statsView = new TextView(this);
        statsView.setText(getStatsText());
        statsView.setTextColor(Color.parseColor("#B0BEC5"));
        statsView.setTextSize(11);
        statsView.setBackgroundResource(R.drawable.row_bg);
        statsView.setPadding(14, 10, 14, 10);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sLp.setMargins(0, 8, 0, 10);
        statsView.setLayoutParams(sLp);
        panelView.addView(statsView);

        panelView.addView(makeRow("🎯 Crosshair Overlay", crosshairOn, v -> toggleCrosshair()));
        panelView.addView(makeRow("👁 Eagle Eye / Night Filter", nightFilterOn, v -> toggleNightFilter()));
        panelView.addView(makeRow("🛡 Mistouch Edge Lock", edgeLockOn, v -> toggleEdgeLock()));

        panelView.addView(makeActionRow("🔥 Launch Free Fire Max", "#FF5252", v -> {
            closePanel();
            Intent i = getPackageManager().getLaunchIntentForPackage("com.dts.freefiremax");
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }
        }));

        panelView.addView(makeActionRow("🛑 Stop Floating Icon", "#FF1744", v -> stopSelf()));

        panelParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.width = dp(330);
        updatePanelPosition();

        wm.addView(panelView, panelParams);
        panelOpen = true;
    }

    private void updatePanelPosition() {
        if (panelParams == null || panelView == null) return;
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int x = circleParams.x + 200;
        if (x + dp(340) > screenW) x = Math.max(10, circleParams.x - dp(350));
        panelParams.x = x;
        panelParams.y = Math.max(20, circleParams.y);
        wm.updateViewLayout(panelView, panelParams);
    }

    private LinearLayout makeRow(String label, boolean isOn, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.row_bg);
        row.setPadding(16, 14, 16, 14);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, 6, 0, 6);
        row.setLayoutParams(rowLp);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(13);
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tv.setLayoutParams(tvLp);

        TextView toggle = new TextView(this);
        toggle.setText(isOn ? "ON" : "OFF");
        toggle.setTextColor(Color.parseColor(isOn ? "#00FFAA" : "#7A8DA6"));
        toggle.setTextSize(12);
        toggle.setTypeface(Typeface.DEFAULT_BOLD);

        row.addView(tv);
        row.addView(toggle);
        row.setOnClickListener(click);
        return row;
    }

    private TextView makeActionRow(String label, String colorHex, View.OnClickListener click) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.parseColor(colorHex));
        tv.setTextSize(13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setBackgroundResource(R.drawable.row_bg);
        tv.setPadding(16, 14, 16, 14);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 6, 0, 6);
        tv.setLayoutParams(lp);
        tv.setOnClickListener(click);
        return tv;
    }

    private void closePanel() {
        if (panelView != null) {
            wm.removeView(panelView);
            panelView = null;
            statsView = null;
        }
        panelOpen = false;
    }

    private void toggleCrosshair() {
        crosshairOn = !crosshairOn;
        if (crosshairOn) {
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setGravity(Gravity.CENTER);

            View h = new View(this);
            h.setBackgroundColor(Color.parseColor("#FF1744"));
            LinearLayout.LayoutParams hParams = new LinearLayout.LayoutParams(120, 5);

            View v = new View(this);
            v.setBackgroundColor(Color.parseColor("#FF1744"));
            LinearLayout.LayoutParams vParams = new LinearLayout.LayoutParams(5, 120);

            root.addView(h, hParams);
            root.addView(v, vParams);

            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT
            );
            p.gravity = Gravity.CENTER;
            crosshairView = root;
            wm.addView(crosshairView, p);
        } else if (crosshairView != null) {
            wm.removeView(crosshairView);
            crosshairView = null;
        }
        refreshPanel();
    }

    private void toggleNightFilter() {
        nightFilterOn = !nightFilterOn;
        if (nightFilterOn) {
            View overlay = new View(this);
            overlay.setBackgroundColor(Color.parseColor("#2214FF6E"));
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT
            );
            filterView = overlay;
            wm.addView(filterView, p);
        } else if (filterView != null) {
            wm.removeView(filterView);
            filterView = null;
        }
        refreshPanel();
    }

    private void toggleEdgeLock() {
        edgeLockOn = !edgeLockOn;
        if (edgeLockOn) {
            edgeLockLeft = makeEdgeBlock();
            edgeLockRight = makeEdgeBlock();
            wm.addView(edgeLockLeft, makeEdgeParams(Gravity.START | Gravity.FILL_VERTICAL));
            wm.addView(edgeLockRight, makeEdgeParams(Gravity.END | Gravity.FILL_VERTICAL));
        } else {
            if (edgeLockLeft != null) wm.removeView(edgeLockLeft);
            if (edgeLockRight != null) wm.removeView(edgeLockRight);
            edgeLockLeft = null;
            edgeLockRight = null;
        }
        refreshPanel();
    }

    private View makeEdgeBlock() {
        View v = new View(this);
        v.setBackgroundColor(Color.parseColor("#55000000"));
        return v;
    }

    private WindowManager.LayoutParams makeEdgeParams(int gravity) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                dp(24),
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        p.gravity = gravity;
        return p;
    }

    private void refreshPanel() {
        if (panelOpen) {
            closePanel();
            openPanel();
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(statsRunnable);
        if (circleRoot != null) wm.removeView(circleRoot);
        closePanel();
        if (crosshairView != null) wm.removeView(crosshairView);
        if (filterView != null) wm.removeView(filterView);
        if (edgeLockLeft != null) wm.removeView(edgeLockLeft);
        if (edgeLockRight != null) wm.removeView(edgeLockRight);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
