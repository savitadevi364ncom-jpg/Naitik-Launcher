package com.naitik.launcher;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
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
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#070B10"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(40, 60, 40, 60);

        // Animated title
        TextView title = new TextView(this);
        title.setText("NAITIK LAUNCHER");
        title.setTextColor(Color.parseColor("#00FFAA"));
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        ObjectAnimator pulse = ObjectAnimator.ofFloat(title, "alpha", 1f, 0.35f, 1f);
        pulse.setDuration(1600);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setInterpolator(new LinearInterpolator());
        pulse.start();

        TextView subtitle = new TextView(this);
        subtitle.setText("FREE FIRE MAX • PRO GAMER MODE");
        subtitle.setTextColor(Color.parseColor("#8899AA"));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 30);

        // Big Card 1
        Button overlayBtn = makeBigButton("⚡ 1. ENABLE FLOATING CIRCLE", "#00FFAA");
        overlayBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                statusText.setText("👉 Allow 'Display over other apps' then come back.");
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
                statusText.setText("✅ Floating FF circle is ON over your games!");
            }
        });

        // Big Card 2
        Button ffBtn = makeBigButton("🔥 2. LAUNCH FREE FIRE MAX", "#FF4655");
        ffBtn.setOnClickListener(v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage(FF_PKG);
            if (i != null) startActivity(i);
            else statusText.setText("❌ Free Fire Max not installed on this phone.");
        });

        // Big Card 3 - Stop Overlay
        Button stopBtn = makeBigButton("🛑 3. STOP FLOATING CIRCLE", "#333A44");
        stopBtn.setOnClickListener(v -> {
            stopService(new Intent(this, FloatingService.class));
            statusText.setText("Floating circle stopped.");
        });

        // Feature info panel
        TextView features = new TextView(this);
        features.setText(
                "\n🎮 GAME TURBO & VISUAL SETTINGS\n" +
                "• Floating circular FF button\n" +
                "• Draggable over Free Fire Max\n" +
                "• Tap circle to toggle red crosshair\n" +
                "• Mistouch edge lock ready\n" +
                "• Smooth pulse animation\n" +
                "• Built for Free Fire Max only\n");
        features.setTextColor(Color.parseColor("#B0BEC5"));
        features.setTextSize(15);
        features.setPadding(30, 40, 30, 30);

        statusText = new TextView(this);
        statusText.setText("Ready. Tap button 1 to start.");
        statusText.setTextColor(Color.parseColor("#FFD54F"));
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(20, 20, 20, 20);

        root.addView(title);
        root.addView(subtitle);
        root.addView(overlayBtn);
        root.addView(ffBtn);
        root.addView(stopBtn);
        root.addView(statusText);
        root.addView(features);

        scroll.addView(root);
        setContentView(scroll);
    }

    private Button makeBigButton(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(18);
        b.setTextColor(Color.parseColor(colorHex));
        b.setBackgroundColor(Color.parseColor("#141A22"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 150);
        lp.setMargins(0, 20, 0, 20);
        b.setLayoutParams(lp);
        return b;
    }
}
