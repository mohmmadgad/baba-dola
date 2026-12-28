package com.babadola.signature;
import android.app.Activity; import android.content.SharedPreferences;
import android.os.Bundle; import android.provider.Settings; import android.content.Intent; import android.net.Uri; import android.view.Gravity;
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
            if (!Settings.System.canWrite(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:"+getPackageName())));
                Toast.makeText(this,"فعل السماح بتعديل إعدادات النظام وارجع احفظ تاني",Toast.LENGTH_LONG).show();
                return;
            }
            Settings.System.putString(getContentResolver(),"baba_name",name.getText().toString().trim());
            Settings.System.putInt(getContentResolver(),"baba_photo",photo.isChecked()?1:0);
            Settings.System.putInt(getContentResolver(),"baba_on",on.isChecked()?1:0);
            Toast.makeText(this,"اتحفظ، اعمل ريستارت عشان يطبق",Toast.LENGTH_LONG).show();
        });
        l.addView(save);
        Button control = new Button(this);
        control.setText("فتح مركز التحكم المخصص");
        control.setOnClickListener(v -> startActivity(new Intent(this, ControlCenterActivity.class)));
        l.addView(control);
        TextView note = new TextView(this);
        note.setText("ملاحظة: بعض تعديلات الواجهة تحتاج تفعيل نطاق التطبيق المناسب من LSPosed ثم إعادة تشغيل واجهة النظام.");
        note.setTextSize(12);
        note.setPadding(8, 24, 8, 8);
        l.addView(note);
        setContentView(l);
    }
}
