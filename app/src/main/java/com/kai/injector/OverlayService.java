package com.kai.injector;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private View root;
    private WindowManager.LayoutParams params;
    private View crosshair;
    private WindowManager.LayoutParams chParams;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable fireLoop;

    public static volatile boolean HEADSHOT_ON = false;
    public static volatile boolean NPC_ON = false;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override
    public int onStartCommand(Intent i, int f, int s) {
        if (root == null) attach();
        return START_STICKY;
    }

    private void attach() {
        NotificationChannel ch = new NotificationChannel(
                "ff_overlay", "Overlay", NotificationManager.IMPORTANCE_LOW);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                .createNotificationChannel(ch);
        Notification n = new Notification.Builder(this, "ff_overlay")
                .setContentTitle("FF Injector")
                .setContentText("overlay running")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();
        startForeground(1, n);

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        // --- crosshair ---
        crosshair = new View(this) {
            @Override protected void onDraw(android.graphics.Canvas c) {
                super.onDraw(c);
                android.graphics.Paint p = new android.graphics.Paint();
                p.setColor(Color.YELLOW);
                p.setStrokeWidth(4f);
                int cx = getWidth()/2, cy = getHeight()/2;
                c.drawLine(cx-40, cy, cx+40, cy, p);
                c.drawLine(cx, cy-40, cx, cy+40, p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                c.drawCircle(cx, cy, 24, p);
            }
        };
        chParams = new WindowManager.LayoutParams(
                200, 200,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
        chParams.gravity = Gravity.CENTER;
        wm.addView(crosshair, chParams);

        // --- panel ---
        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 60; params.y = 160;

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.argb(220, 255, 215, 0));
        box.setPadding(28, 28, 28, 28);

        TextView title = new TextView(this);
        title.setText("FF NON-ROOT");
        title.setTextColor(Color.BLACK);
        box.addView(title);

        Switch hs = new Switch(this);
        hs.setText("HEADSHOT");
        hs.setTextColor(Color.BLACK);
        hs.setOnCheckedChangeListener((v, on) -> {
            HEADSHOT_ON = on;
            if (on) startFireLoop(); else stopFireLoop();
        });
        box.addView(hs);

        Switch npc = new Switch(this);
        npc.setText("NPC");
        npc.setTextColor(Color.BLACK);
        npc.setOnCheckedChangeListener((v, on) -> NPC_ON = on);
        box.addView(npc);

        Button close = new Button(this);
        close.setText("X");
        close.setOnClickListener(v -> stopSelf());
        box.addView(close);

        box.setOnTouchListener(new View.OnTouchListener() {
            int ix, iy; float tx, ty;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ix = params.x; iy = params.y;
                        tx = e.getRawX(); ty = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = ix + (int)(e.getRawX() - tx);
                        params.y = iy + (int)(e.getRawY() - ty);
                        wm.updateViewLayout(root, params);
                        return true;
                }
                return false;
            }
        });

        root = box;
        wm.addView(root, params);
    }

    private void startFireLoop() {
        stopFireLoop();
        fireLoop = new Runnable() {
            @Override public void run() {
                if (!HEADSHOT_ON) return;
                TapService ts = TapService.INSTANCE;
                if (ts != null) {
                    android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
                    ts.tapAt(dm.widthPixels / 2f, dm.heightPixels / 2f);
                }
                handler.postDelayed(this, 120);
            }
        };
        handler.post(fireLoop);
    }

    private void stopFireLoop() {
        if (fireLoop != null) handler.removeCallbacks(fireLoop);
        fireLoop = null;
    }

    @Override
    public void onDestroy() {
        stopFireLoop();
        if (crosshair != null && wm != null) wm.removeView(crosshair);
        if (root != null && wm != null) wm.removeView(root);
        crosshair = null; root = null;
        super.onDestroy();
    }
}
