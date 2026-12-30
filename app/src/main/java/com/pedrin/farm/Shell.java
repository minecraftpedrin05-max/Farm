package com.pedrin.farm;

import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

class Shell {
  private static final java.util.concurrent.ExecutorService QUEUE = java.util.concurrent.Executors.newSingleThreadExecutor();

  static void run(String... cmd) { QUEUE.execute(() -> exec(cmd)); }

  private static boolean exec(String[] cmd) {
    try {
      Method m = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
      m.setAccessible(true);
      Process p = (Process) m.invoke(null, cmd, null, null);
      return p.waitFor() == 0;
    } catch (Exception e) { return false; }
  }
}
