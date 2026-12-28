package com.hanz.tongits;
import android.app.*;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

/** Floating bubble and panel. Shows study notes only; it never reads the screen. */
public class OverlayService extends Service {
  private WindowManager wm;
  private LinearLayout box, panel;
  private WindowManager.LayoutParams lp;

  @Override public IBinder onBind(Intent i) { return null; }
  @Override public int onStartCommand(Intent i, int flags, int id) {
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("o", "Bubble", NotificationManager.IMPORTANCE_LOW));
    Notification n = new Notification.Builder(this, "o").setSmallIcon(android.R.drawable.ic_menu_info_details).setContentTitle("Tong-its bubble is on").build();
    if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
    else startForeground(1, n);
    if (!Settings.canDrawOverlays(this)) stopSelf(); else if (box == null) show();
    return START_NOT_STICKY;
  }
  private void show() {
    wm = getSystemService(WindowManager.class);
    box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
    TextView bubble = new TextView(this);
    bubble.setText("♠"); bubble.setTextSize(28); bubble.setGravity(Gravity.CENTER); bubble.setTextColor(0xFF0B1426);
    GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(0xFF22D3EE); bubble.setBackground(g);
    int size = (int) (56 * getResources().getDisplayMetrics().density);
    box.addView(bubble, size, size);
    panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setBackgroundColor(0xEE0B1426); panel.setVisibility(View.GONE);
    TextView info = new TextView(this); info.setTextColor(0xFFE6F1FF); info.setPadding(24, 24, 24, 24);
    button("Rules", () -> info.setText("Set: 3–4 cards na parehong rank.\nRun: 3+ sunod-sunod na parehong suit (A is low).\nDeadwood: cards na walang grupo. A=1, J/Q/K=10.\nTongits: lahat ng cards mo ay nasa set o run."));
    button("Probability lesson", () -> info.setText("Chance = helpful cards ÷ unseen cards. Example: 4 helpful out of 26 unseen is about 15%. It is never a guarantee."));
    button("Open simulator", () -> startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
    button("Stop bubble", this::stopSelf);
    panel.addView(info); box.addView(panel, size * 5, -2);
    android.content.SharedPreferences sp = getSharedPreferences("pos", 0);
    lp = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.START; lp.x = sp.getInt("x", 0); lp.y = sp.getInt("y", 200);
    bubble.setOnTouchListener(new View.OnTouchListener() {
      float dx, dy; int x, y; boolean moved;
      public boolean onTouch(View v, MotionEvent e) {
        float mx = e.getRawX() - dx, my = e.getRawY() - dy;
        if (e.getAction() == MotionEvent.ACTION_DOWN) { dx = e.getRawX(); dy = e.getRawY(); x = lp.x; y = lp.y; moved = false; }
        else if (e.getAction() == MotionEvent.ACTION_MOVE && (moved || Math.hypot(mx, my) > 16)) { moved = true; lp.x = x + (int) mx; lp.y = y + (int) my; wm.updateViewLayout(box, lp); }
        else if (e.getAction() == MotionEvent.ACTION_UP) {
          if (moved) sp.edit().putInt("x", lp.x).putInt("y", lp.y).apply();
          else panel.setVisibility(panel.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
        }
        return true;
      }
    });
    wm.addView(box, lp);
  }
  private void button(String t, Runnable r) { Button b = new Button(this); b.setText(t); b.setOnClickListener(v -> r.run()); panel.addView(b); }
  @Override public void onDestroy() { if (box != null) wm.removeView(box); box = null; super.onDestroy(); }
}
