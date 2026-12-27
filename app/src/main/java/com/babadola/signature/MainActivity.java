package com.babadola.signature;
import android.app.Activity; import android.content.SharedPreferences;
import android.os.Bundle; import android.view.Gravity;
import android.widget.*;
import java.io.File;
public class MainActivity extends Activity {
    protected void onCreate(Bundle b){ super.onCreate(b);
        SharedPreferences p = getSharedPreferences("baba", MODE_PRIVATE);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(60,80,60,60);
        TextView title = new TextView(this); title.setText("بابا دولا");
        title.setTextSize(32); title.setGravity(Gravity.CENTER); l.addView(title);
        EditText name = new EditText(this);
        name.setText(p.getString("name","بابا دولا")); name.setHint("الاسم اللي يظهر فوق");
        l.addView(name);
        Switch photo = new Switch(this); photo.setText("إظهار الصورة");
        photo.setChecked(p.getBoolean("photo",true)); l.addView(photo);
        Switch on = new Switch(this); on.setText("تشغيل التوقيع");
        on.setChecked(p.getBoolean("on",true)); l.addView(on);
        Button save = new Button(this); save.setText("حفظ");
        save.setOnClickListener(v -> {
            p.edit().putString("name",name.getText().toString().trim())
             .putBoolean("photo",photo.isChecked())
             .putBoolean("on",on.isChecked()).commit();
            try {
                File dir = new File(getApplicationInfo().dataDir,"shared_prefs");
                dir.setExecutable(true,false); dir.setReadable(true,false);
                File f = new File(dir,"baba.xml");
                f.setReadable(true,false);
            } catch (Exception e) {}
            Toast.makeText(this,"اتحفظ، اعمل ريستارت عشان يطبق",Toast.LENGTH_LONG).show();
        });
        l.addView(save); setContentView(l);
    }
}
