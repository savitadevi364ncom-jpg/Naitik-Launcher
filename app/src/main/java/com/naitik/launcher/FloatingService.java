package com.naitik.launcher;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

public class FloatingService extends Service {

    private WindowManager wm;
    private WindowManager.LayoutParams circleParams;
    private WindowManager.LayoutParams menuParams;
    private FrameLayout circleRoot;
    private LinearLayout menuView;
    private boolean menuOpen = false;
    private boolean crosshairOn = false;
    private View crosshairView;
    private static final String CHANNEL_ID = "naitik_overlay";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, buildNotification());
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        showFloatingCircle();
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
                .setContentText("Tap floating FF icon to open menu")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
    }

    private void showFloatingCircle() {
        circleRoot = new FrameLayout(this);
        circleRoot.setBackgroundResource(R.drawable.circle_bg);

        Button icon = new Button(this);
        icon.setText("FF");
        icon.setTextColor(Color.parseColor("#00FFAA"));
        icon.setTextSize(18);
        icon.setBackgroundColor(Color.TRANSPARENT);
        circleRoot.addView(icon);

        int size = 200;
        circleParams = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        circleParams.gravity = Gravity.TOP | Gravity.START;
        circleParams.x = 80;
        circleParams.y = 300;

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
                        if (menuOpen) updateMenuPosition();
                        return true;
                    case MotionEvent.ACTION_UP:
                        return false;
                }
                return false;
            }
        });

        icon.setOnClickListener(v -> {
            if (!moved[0]) toggleMenu();
        });

        wm.addView(circleRoot, circleParams);
    }

    private void toggleMenu() {
        if (menuOpen) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    private void openMenu() {
        menuView = new LinearLayout(this);
        menuView.setOrientation(LinearLayout.VERTICAL);
        menuView.setBackgroundColor(Color.parseColor("#E60D1117"));
        menuView.setPadding(24, 24, 24, 24);

        menuView.addView(makeMenuButton("🎯 Toggle Crosshair", Color.parseColor("#00FFAA"), v -> toggleCrosshair()));
        menuView.addView(makeMenuButton("🔥 Launch Free Fire Max", Color.parseColor("#FF4655"), v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.dts.freefiremax");
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }
        }));
        menuView.addView(makeMenuButton("💡 Turbo / FPS Info", Color.parseColor("#FFD54F"), v -> {
            closeMenu();
        }));
        menuView.addView(makeMenuButton("🛑 Stop Floating Icon", Color.parseColor("#FF5252"), v -> {
            stopSelf();
        }));
        menuView.addView(makeMenuButton("✖ Close Menu", Color.parseColor("#8899AA"), v -> closeMenu()));

        menuParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        menuParams.gravity = Gravity.TOP | Gravity.START;
        updateMenuPosition();

        wm.addView(menuView, menuParams);
        menuOpen = true;
    }

    private void updateMenuPosition() {
        if (menuParams == null) return;
        menuParams.x = Math.max(20, circleParams.x - 420);
        menuParams.y = circleParams.y;
        if (menuView != null) wm.updateViewLayout(menuView, menuParams);
    }

    private void closeMenu() {
        if (menuView != null) {
            wm.removeView(menuView);
            menuView = null;
        }
        menuOpen = false;
    }

    private Button makeMenuButton(String text, int textColor, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(textColor);
        b.setBackgroundColor(Color.parseColor("#1E2630"));
        b.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(460, 110);
        lp.setMargins(0, 6, 0, 6);
        b.setLayoutParams(lp);
        return b;
    }

    private void toggleCrosshair() {
        closeMenu();
        if (crosshairOn) {
            if (crosshairView != null) wm.removeView(crosshairView);
            crosshairView = null;
            crosshairOn = false;
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);

        View h = new View(this);
        h.setBackgroundColor(Color.parseColor("#FF0000"));
        LinearLayout.LayoutParams hParams = new LinearLayout.LayoutParams(140, 6);

        View v = new View(this);
        v.setBackgroundColor(Color.parseColor("#FF0000"));
        LinearLayout.LayoutParams vParams = new LinearLayout.LayoutParams(6, 140);

        root.addView(h, hParams);
        root.addView(v, vParams);

        WindowManager.LayoutParams crosshairParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
        );
        crosshairParams.gravity = Gravity.CENTER;

        crosshairView = root;
        wm.addView(crosshairView, crosshairParams);
        crosshairOn = true;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (circleRoot != null) wm.removeView(circleRoot);
        closeMenu();
        if (crosshairView != null) wm.removeView(crosshairView);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
