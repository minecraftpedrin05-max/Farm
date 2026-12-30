package com.pedrin.farm;

import android.app.*;
import android.content.Intent;
import android.content.pm.*;
import android.os.Bundle;
import android.widget.*;
import java.util.*;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    PackageManager pm = getPackageManager();
    List<ResolveInfo> apps = pm.queryIntentActivities(
        new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
    apps.sort(Comparator.comparing(a -> a.loadLabel(pm).toString().toLowerCase()));
    List<String> names = new ArrayList<>();
    for (ResolveInfo a : apps) names.add(a.loadLabel(pm).toString());

    ListView list = new ListView(this);
    list.setFitsSystemWindows(true);
    list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    list.setOnItemClickListener((p, v, pos, id) -> {
      if (!ready()) return;
      ActivityInfo info = apps.get(pos).activityInfo;
      menu(names.get(pos), info.packageName + "/" + info.name);
    });
    setContentView(list);
  }

  private boolean ready() {
    if (!Shizuku.pingBinder()) { toast("Abra o Shizuku e toque em Iniciar"); return false; }
    if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
      Shizuku.requestPermission(2);
      return false;
    }
    return true;
  }

  private void menu(String name, String app) {
    String[] options = {"Farmar escondido", "Voltar a jogar", "Parar"};
    new AlertDialog.Builder(this).setTitle(name).setItems(options, (d, which) -> {
      Intent service = new Intent(this, FarmService.class).putExtra("app", app);
      if (which == 0) startForegroundService(service);
      else new Thread(() -> {
        if (which == 1) Shell.run("am", "start", "--display", "0", "-n", app);
        else {
          Shell.run("am", "force-stop", app.split("/")[0]);
          stopService(service);
        }
      }).start();
    }).show();
  }

  private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }
}
