package com.nyrose.neuroshade;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;

public class OverlayShaderService extends Service {
    public static boolean isRunning = false;
    public static float contrastBoost = 0.35f;
    public static float neuralWarmth = 0.25f;

    private WindowManager windowManager;
    private View overlayView;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {
            if (overlayView != null && isRunning) {
                int alpha = (int) (Math.min(0.22f, (contrastBoost * 0.12f) + (neuralWarmth * 0.10f)) * 255);
                int red = (int) (255 * neuralWarmth);
                int green = (int) (210 * neuralWarmth);
                int blue = (int) (180 * (1f - neuralWarmth * 0.5f));
                overlayView.setBackgroundColor(Color.argb(alpha, red, green, blue));
                handler.postDelayed(this, 60);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        isRunning = true;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlayView = new View(this);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        windowManager.addView(overlayView, params);
        handler.post(updateRunnable);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        handler.removeCallbacks(updateRunnable);
        if (overlayView != null && windowManager != null) {
            windowManager.removeView(overlayView);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
