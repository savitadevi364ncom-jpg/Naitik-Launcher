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
                .setContentText("Floating FF button is running")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
    }

    private void showFloatingCircle() {
        FrameLayout circleRoot = new FrameLayout(this);
        circleRoot.setBackgroundResource(R.drawable.circle_bg);

        Button icon = new Button(this);
        icon.setText("FF");
        icon.setTextColor(Color.parseColor("#00FFAA"));
        icon.setTextSize(18);
        icon.setBackgroundColor(Color.TRANSPARENT);
        circleRoot.addView(icon);

        int size = 200;
        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 100;
        params.y = 300;

        circleRoot.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float touchX, touchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - touchX);
                        params.y = initialY + (int) (event.getRawY() - touchY);
                        wm.updateViewLayout(circleRoot, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        return false;
                }
                return false;
            }
        });

        icon.setOnClickListener(v -> toggleCrosshair());
        wm.addView(circleRoot, params);
    }

    private void toggleCrosshair() {
        if (crosshairOn) {
            if (crosshairView != null) wm.removeView(crosshairView);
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
    public IBinder onBind(Intent intent) { return null; }
}
