package com.pedrin.farm;

import android.app.*;
import android.content.Intent;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
  private String current;
  private float x, y;
  private long down;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    FarmService.size(this);
    PackageManager pm = getPackageManager();
    List<ResolveInfo> apps = pm.queryIntentActivities(
        new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
    apps.sort(Comparator.comparing(a -> a.loadLabel(pm).toString().toLowerCase()));

    LinearLayout root = column();
    root.setBackgroundColor(Color.rgb(14, 16, 24));
    root.setFitsSystemWindows(true);

    LinearLayout icons = new LinearLayout(this);
    for (ResolveInfo a : apps) {
      if (a.activityInfo.packageName.equals(getPackageName())) continue;
      LinearLayout card = column();
      card.setGravity(Gravity.CENTER);
      card.setPadding(dp(6), dp(6), dp(6), dp(6));
      card.setBackground(round(Color.rgb(30, 34, 48)));
      ImageView icon = new ImageView(this);
      icon.setImageDrawable(a.loadIcon(pm));
      card.addView(icon, dp(40), dp(40));
      TextView name = text(a.loadLabel(pm).toString());
      name.setSingleLine();
      card.addView(name, dp(64), -2);
      card.setOnClickListener(v -> open(a.activityInfo.packageName + "/" + a.activityInfo.name));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
      p.setMargins(dp(4), dp(4), dp(4), dp(4));
      icons.addView(card, p);
    }
    HorizontalScrollView scroll = new HorizontalScrollView(this);
    scroll.addView(icons);
    root.addView(scroll);

    SurfaceView game = new SurfaceView(this);
    game.getHolder().setFixedSize(FarmService.width, FarmService.height);
    game.getHolder().addCallback(new SurfaceHolder.Callback() {
      public void surfaceCreated(SurfaceHolder h) { FarmService.show(h.getSurface()); }
      public void surfaceChanged(SurfaceHolder h, int f, int w, int he) { FarmService.show(h.getSurface()); }
      public void surfaceDestroyed(SurfaceHolder h) { FarmService.show(null); }
    });
    game.setOnTouchListener((v, e) -> {
      float px = e.getX() * FarmService.width / v.getWidth();
      float py = e.getY() * FarmService.height / v.getHeight();
      if (e.getAction() == MotionEvent.ACTION_DOWN) { x = px; y = py; down = e.getEventTime(); }
      if (e.getAction() == MotionEvent.ACTION_UP && FarmService.display != null)
        Shell.run("input", "-d", FarmService.number(), "swipe", "" + (int) x, "" + (int) y,
            "" + (int) px, "" + (int) py, "" + Math.max(50, e.getEventTime() - down));
      return true;
    });
    // mantem a proporcao da tela do jogo
    FrameLayout frame = new FrameLayout(this);
    frame.addView(game, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
    frame.addOnLayoutChangeListener((v, l, t, r, bt, a1, a2, a3, a4) -> {
      float s = Math.min((float) (r - l) / FarmService.width, (float) (bt - t) / FarmService.height);
      int w = (int) (FarmService.width * s), h = (int) (FarmService.height * s);
      if (game.getLayoutParams().width != w || game.getLayoutParams().height != h)
        game.post(() -> game.setLayoutParams(new FrameLayout.LayoutParams(w, h, Gravity.CENTER)));
    });
    root.addView(frame, new LinearLayout.LayoutParams(-1, 0, 1));

    LinearLayout bar = new LinearLayout(this);
    bar.setGravity(Gravity.CENTER);
    bar.addView(button("Voltar", () -> {
      if (FarmService.display != null) Shell.run("input", "-d", FarmService.number(), "keyevent", "4");
    }));
    bar.addView(button("Tela cheia", () -> {
      if (current != null) Shell.run("am", "start", "--display", "0", "-n", current);
    }));
    bar.addView(button("Parar", () -> {
      if (current != null) Shell.run("am", "force-stop", current.split("/")[0]);
      stopService(new Intent(this, FarmService.class));
      current = null;
    }));
    root.addView(bar);
    setContentView(root);
  }

  private void open(String app) {
    if (!Shizuku.pingBinder()) {
      Toast.makeText(this, "Abra o Shizuku e toque em Iniciar", Toast.LENGTH_LONG).show();
    } else if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
      Shizuku.requestPermission(2);
    } else {
      current = app;
      startForegroundService(new Intent(this, FarmService.class).putExtra("app", app));
    }
  }

  private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

  private LinearLayout column() {
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(LinearLayout.VERTICAL);
    return l;
  }

  private GradientDrawable round(int color) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    g.setCornerRadius(dp(12));
    return g;
  }

  private TextView text(String s) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextColor(Color.WHITE);
    t.setTextSize(11);
    t.setGravity(Gravity.CENTER);
    return t;
  }

  private TextView button(String label, Runnable action) {
    TextView t = text(label);
    t.setPadding(dp(20), dp(8), dp(20), dp(8));
    t.setBackground(round(Color.rgb(90, 70, 220)));
    t.setOnClickListener(v -> action.run());
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
    p.setMargins(dp(6), dp(4), dp(6), dp(4));
    t.setLayoutParams(p);
    return t;
  }
}
