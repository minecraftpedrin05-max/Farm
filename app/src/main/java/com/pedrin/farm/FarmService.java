package com.pedrin.farm;

import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.hardware.display.*;
import android.media.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.Display;

public class FarmService extends Service {
  private VirtualDisplay display;
  private ImageReader reader;

  @Override public IBinder onBind(Intent i) { return null; }

  @Override public int onStartCommand(Intent intent, int flags, int id) {
    if (intent == null) { stopSelf(); return START_NOT_STICKY; }
    String app = intent.getStringExtra("app");
    getSystemService(NotificationManager.class).createNotificationChannel(
        new NotificationChannel("farm", "Farm", NotificationManager.IMPORTANCE_LOW));
    PendingIntent open = PendingIntent.getActivity(this, 0,
        new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    startForeground(1, new Notification.Builder(this, "farm")
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("Jogo farmando").setContentIntent(open).build());

    if (display == null) {
      DisplayMetrics dm = new DisplayMetrics();
      DisplayManager manager = getSystemService(DisplayManager.class);
      manager.getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(dm);
      int w = Math.max(dm.widthPixels, dm.heightPixels);
      int h = Math.min(dm.widthPixels, dm.heightPixels);
      reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2);
      // descarta os quadros para o jogo nao travar
      reader.setOnImageAvailableListener(r -> {
        Image img = r.acquireLatestImage();
        if (img != null) img.close();
      }, new Handler(Looper.getMainLooper()));
      display = manager.createVirtualDisplay("farm", w, h, dm.densityDpi, reader.getSurface(),
          DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC
          | DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION
          | DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY);
    }
    String number = String.valueOf(display.getDisplay().getDisplayId());
    new Thread(() -> {
      Shell.run("am", "force-stop", app.split("/")[0]);
      Shell.run("am", "start", "--display", number, "-n", app);
    }).start();
    return START_NOT_STICKY;
  }

  @Override public void onDestroy() {
    if (display != null) display.release();
    if (reader != null) reader.close();
  }
}
