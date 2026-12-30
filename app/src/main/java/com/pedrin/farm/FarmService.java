package com.pedrin.farm;

import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.hardware.display.*;
import android.media.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;

public class FarmService extends Service {
  static VirtualDisplay display;
  static Surface screen; // tela dentro do app, null quando voce sai
  static int width, height;
  private static ImageReader reader;

  static void size(android.content.Context c) {
    DisplayMetrics dm = new DisplayMetrics();
    c.getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(dm);
    width = Math.max(dm.widthPixels, dm.heightPixels);
    height = Math.min(dm.widthPixels, dm.heightPixels);
  }

  static void show(Surface s) {
    screen = s;
    if (display != null) display.setSurface(s != null ? s : reader.getSurface());
  }

  @Override public IBinder onBind(Intent i) { return null; }

  @Override public int onStartCommand(Intent intent, int flags, int id) {
    if (intent == null) { stopSelf(); return START_NOT_STICKY; }
    getSystemService(NotificationManager.class).createNotificationChannel(
        new NotificationChannel("farm", "Farm", NotificationManager.IMPORTANCE_LOW));
    PendingIntent open = PendingIntent.getActivity(this, 0,
        new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    startForeground(1, new Notification.Builder(this, "farm")
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("Jogo farmando").setContentIntent(open).build());

    if (display == null) {
      size(this);
      reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
      reader.setOnImageAvailableListener(r -> {
        Image img = r.acquireLatestImage();
        if (img != null) img.close();
      }, new Handler(Looper.getMainLooper()));
      display = getSystemService(DisplayManager.class).createVirtualDisplay("farm", width, height,
          getResources().getDisplayMetrics().densityDpi, screen != null ? screen : reader.getSurface(),
          DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC
          | DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION
          | DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY);
    }
    // sem force-stop: move o jogo aberto em vez de reiniciar
    Shell.run("am", "start", "--display", number(), "-n", intent.getStringExtra("app"));
    return START_NOT_STICKY;
  }

  static String number() { return String.valueOf(display.getDisplay().getDisplayId()); }

  @Override public void onDestroy() {
    if (display != null) display.release();
    if (reader != null) reader.close();
    display = null;
  }
}
