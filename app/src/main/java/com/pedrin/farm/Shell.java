package com.pedrin.farm;

import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

class Shell {
  static boolean run(String... cmd) {
    try {
      Method m = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
      m.setAccessible(true);
      Process p = (Process) m.invoke(null, cmd, null, null);
      return p.waitFor() == 0;
    } catch (Exception e) { return false; }
  }
}
