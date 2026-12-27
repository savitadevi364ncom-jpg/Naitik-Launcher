package com.naitik.launcher;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String FF_PKG = "com.dts.freefiremax";
    private static final String SHIZUKU_PKG = "moe.shizuku.privileged.api";
    private TextView statusText;
    private TextView shizukuText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#070B10"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(40, 50, 40, 50);

        TextView title = new TextView(this);
        title.setText("NAITIK LAUNCHER v3.0");
        title.setTextColor(Color.parseColor("#00FFAA"));
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        ObjectAnimator pulse = ObjectAnimator.ofFloat(title, "alpha", 1f, 0.35f, 1f);
        pulse.setDuration(1600);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setInterpolator(new LinearInterpolator());
        pulse.start();

        TextView subtitle = new TextView(this);
        subtitle.setText("FREE FIRE MAX • LEGAL GAME ASSISTANT");
        subtitle.setTextColor(Color.parseColor("#8899AA"));
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 6, 0, 24);

        // Shizuku Status Box
        shizukuText = new TextView(this);
        shizukuText.setTextSize(13);
        shizukuText.setGravity(Gravity.CENTER);
        shizukuText.setPadding(16, 12, 16, 12);
        updateShizukuStatus();

        Button overlayBtn = makeBigButton("⚡ 1. ENABLE FLOATING MENU ICON", "#00FFAA");
        overlayBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                statusText.setText("👉 Allow 'Display over other apps' permission, then come back.");
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else {
                Intent svc = new Intent(this, FloatingService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(svc);
                } else {
                    startService(svc);
                }
                statusText.setText("✅ Floating FF icon is ON. Tap it inside Free Fire Max to open/close menu.");
            }
        });

        Button ffBtn = makeBigButton("🔥 2. LAUNCH FREE FIRE MAX", "#FF4655");
        ffBtn.setOnClickListener(v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage(FF_PKG);
            if (i != null) startActivity(i);
            else statusText.setText("❌ Free Fire Max not installed on this phone.");
        });

        Button stopBtn = makeBigButton("🛑 3. TURN OFF FLOATING ICON", "#FF1744");
        stopBtn.setOnClickListener(v -> {
            stopService(new Intent(this, FloatingService.class));
            statusText.setText("🛑 Floating icon turned OFF.");
        });

        Button shizukuBtn = makeBigButton("⚙ CHECK / OPEN SHIZUKU", "#39C6FF");
        shizukuBtn.setOnClickListener(v -> {
            updateShizukuStatus();
            Intent i = getPackageManager().getLaunchIntentForPackage(SHIZUKU_PKG);
            if (i != null) startActivity(i);
            else statusText.setText("Shizuku is not installed.");
        });

        statusText = new TextView(this);
        statusText.setText("Ready. Tap button 1 to start floating menu.");
        statusText.setTextColor(Color.parseColor("#FFD54F"));
        statusText.setTextSize(14);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(16, 16, 16, 16);

        root.addView(title);
        root.addView(subtitle);
        root.addView(shizukuText);
        root.addView(overlayBtn);
        root.addView(ffBtn);
        root.addView(stopBtn);
        root.addView(shizukuBtn);
        root.addView(statusText);

        scroll.addView(root);
        setContentView(scroll);
    }

    private void updateShizukuStatus() {
        boolean installed = false;
        try {
            getPackageManager().getPackageInfo(SHIZUKU_PKG, 0);
            installed = true;
        } catch (PackageManager.NameNotFoundException ignored) {}

        if (installed) {
            shizukuText.setText("⚙ Shizuku: INSTALLED (open Shizuku app to start wireless ADB service)");
            shizukuText.setTextColor(Color.parseColor("#39C6FF"));
        } else {
            shizukuText.setText("⚙ Shizuku: NOT INSTALLED");
            shizukuText.setTextColor(Color.parseColor("#FF7043"));
        }
    }

    private Button makeBigButton(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(Color.parseColor(colorHex));
        b.setBackgroundColor(Color.parseColor("#141A22"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        lp.setMargins(0, 14, 0, 14);
        b.setLayoutParams(lp);
        return b;
    }
}
