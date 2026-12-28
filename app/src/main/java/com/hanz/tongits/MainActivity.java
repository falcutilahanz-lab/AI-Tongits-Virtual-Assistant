package com.hanz.tongits;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.*;
import java.util.Random;

public class MainActivity extends Activity {
  static Game game; // survives rotation, not process death
  private LinearLayout root;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    if (game == null) game = new Game(new Random());
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    ScrollView s = new ScrollView(this); s.setFitsSystemWindows(true); s.setBackgroundColor(0xFF0B1426);
    root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32, 32, 32, 32);
    s.addView(root); setContentView(s); render();
  }
  private void render() {
    root.removeAllViews();
    button("Start floating bubble", () -> {
      if (!Settings.canDrawOverlays(this)) {
        text("Allow “Display over other apps” so the bubble can appear, then tap again.");
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
      } else startForegroundService(new Intent(this, OverlayService.class));
    });
    button("New practice round", () -> { game = new Game(new Random()); render(); });
    int[] o = game.outs();
    text("Stock: " + game.deck.size() + "   Your deadwood: " + Game.deadwood(game.hands[0]));
    StringBuilder d = new StringBuilder("Discards:");
    for (int c : game.discards) d.append(' ').append(Game.name(c));
    text(d.toString());
    if (o[1] > 0) text("Estimate: " + o[0] + " of " + o[1] + " unseen cards help you (" + 100 * o[0] / o[1] + "%). Unseen includes the bots’ hands.");
    if (game.result != null) { text(game.result); return; }
    if (!game.drawn) {
      button("Draw from stock", () -> { game.draw(false); render(); });
      if (game.canTake()) button("Take last discard", () -> { game.draw(true); render(); });
    } else text("Tap a card to discard it.");
    for (int c = 0; c < 52; c++) if ((game.hands[0] >>> c & 1) == 1) {
      int card = c; button(Game.name(c), () -> { game.discard(card); render(); });
    }
  }
  private void text(String t) { TextView v = new TextView(this); v.setText(t); v.setTextSize(16); v.setTextColor(0xFFE6F1FF); root.addView(v); }
  private void button(String t, Runnable r) { Button v = new Button(this); v.setText(t); v.setAllCaps(false); v.setOnClickListener(x -> r.run()); root.addView(v); }
}
