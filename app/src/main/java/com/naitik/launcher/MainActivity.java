package com.naitik.launcher;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String FF_PKG = "com.dts.freefiremax";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#0D1117"));
        root.setPadding(60, 60, 60, 60);

        TextView title = new TextView(this);
        title.setText("NAITIK LAUNCHER\nFREE FIRE MAX");
        title.setTextColor(Color.parseColor("#00FFAA"));
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);

        ObjectAnimator pulse = ObjectAnimator.ofFloat(title, "alpha", 1f, 0.4f, 1f);
        pulse.setDuration(1800);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setInterpolator(new LinearInterpolator());
        pulse.start();

        Button overlayBtn = new Button(this);
        overlayBtn.setText("1. ENABLE FLOATING LAUNCHER");
        overlayBtn.setAllCaps(false);
        overlayBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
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
            }
        });

        Button ffBtn = new Button(this);
        ffBtn.setText("2. LAUNCH FREE FIRE MAX");
        ffBtn.setAllCaps(false);
        ffBtn.setOnClickListener(v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage(FF_PKG);
            if (i != null) startActivity(i);
        });

        root.addView(title);
        root.addView(overlayBtn);
        root.addView(ffBtn);
        setContentView(root);
    }
}
