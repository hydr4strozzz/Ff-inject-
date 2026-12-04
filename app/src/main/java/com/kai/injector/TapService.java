package com.kai.injector;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.PointF;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class TapService extends AccessibilityService {
    public static volatile TapService INSTANCE = null;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        INSTANCE = this;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}

    @Override
    public void onDestroy() {
        INSTANCE = null;
        super.onDestroy();
    }

    // fire a single tap at (x, y) inside any app
    public void tapAt(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(p, 0, 30);
        GestureDescription gd = new GestureDescription.Builder()
                .addStroke(stroke)
                .build();
        dispatchGesture(gd, null, new Handler(Looper.getMainLooper()));
    }
}
