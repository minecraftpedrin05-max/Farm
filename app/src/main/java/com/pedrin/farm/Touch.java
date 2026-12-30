package com.pedrin.farm;

import android.graphics.Matrix;
import android.os.IBinder;
import android.view.InputEvent;
import android.view.MotionEvent;
import java.lang.reflect.Method;
import org.lsposed.hiddenapibypass.HiddenApiBypass;
import rikka.shizuku.ShizukuBinderWrapper;
import rikka.shizuku.SystemServiceHelper;

/** Envia o toque na hora, direto pro sistema (com varios dedos). */
class Touch {
  private static Object manager;
  private static Method inject, setDisplay;

  static void send(MotionEvent e, float sx, float sy, int display) {
    MotionEvent copy = MotionEvent.obtain(e);
    try {
      if (manager == null) {
        HiddenApiBypass.addHiddenApiExemptions("");
        IBinder binder = new ShizukuBinderWrapper(SystemServiceHelper.getSystemService("input"));
        Object m = Class.forName("android.hardware.input.IInputManager$Stub")
            .getMethod("asInterface", IBinder.class).invoke(null, binder);
        inject = m.getClass().getMethod("injectInputEvent", InputEvent.class, int.class);
        setDisplay = MotionEvent.class.getMethod("setDisplayId", int.class);
        manager = m;
      }
      Matrix scale = new Matrix();
      scale.setScale(sx, sy);
      copy.transform(scale);
      setDisplay.invoke(copy, display);
      inject.invoke(manager, copy, 0); // 0 = sem esperar resposta
    } catch (Exception ex) {
      android.util.Log.e("ModoFarm", "toque falhou", ex);
    } finally {
      copy.recycle();
    }
  }
}
