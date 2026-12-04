package com.kai.injector;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);

        TextView info = new TextView(this);
        info.setText("1. Grant overlay\n2. Enable accessibility service\n3. Open FF, launch overlay");
        info.setTextSize(16f);
        root.addView(info);

        Button overlay = new Button(this);
        overlay.setText("Grant overlay");
        overlay.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            }
        });
        root.addView(overlay);

        Button a11y = new Button(this);
        a11y.setText("Enable accessibility");
        a11y.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(a11y);

        Button start = new Button(this);
        start.setText("Start overlay");
        start.setOnClickListener(v -> startForegroundService(new Intent(this, OverlayService.class)));
        root.addView(start);

        setContentView(root);
    }
}
