package com.babadola.signature;
import android.app.Activity; import android.os.Bundle; import android.widget.TextView; import android.view.Gravity;
public class MainActivity extends Activity {
    protected void onCreate(Bundle b){ super.onCreate(b);
        TextView t=new TextView(this); t.setText("بابا دولا\nفعل الموديول من LSPosed واعمل ريستارت");
        t.setTextSize(24); t.setGravity(Gravity.CENTER); setContentView(t); }
}
