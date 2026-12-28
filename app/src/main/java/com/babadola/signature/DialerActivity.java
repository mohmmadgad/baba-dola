package com.babadola.signature;
import android.*;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class DialerActivity extends Activity {
    FrameLayout content;
    String number = "";
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestPermissions(new String[]{Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_CALL_LOG, Manifest.permission.CALL_PHONE}, 1);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout tabs = new LinearLayout(this);
        tabs.setBackgroundColor(Color.rgb(249,249,249));
        String[] names = {"🕐\nالأخيرة", "👤\nجهات الاتصال", "⌨️\nلوحة الأرقام"};
        for (int i = 0; i < 3; i++) {
            Button t = new Button(this);
            t.setText(names[i]); t.setTextSize(12);
            t.setBackgroundColor(Color.TRANSPARENT);
            final int idx = i;
            t.setOnClickListener(v -> show(idx));
            tabs.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(tabs);
        setContentView(root);
        show(2);
    }
    void call(String num) {
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED)
            startActivity(new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + num)));
        else startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + num)));
    }
    void show(int idx) {
        content.removeAllViews();
        if (idx == 2) content.addView(keypad());
        else if (idx == 1) content.addView(listView(contacts()));
        else content.addView(listView(recents()));
    }
    List<String[]> contacts() {
        List<String[]> out = new ArrayList<>();
        try {
            Cursor c = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER}, null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
            while (c != null && c.moveToNext()) out.add(new String[]{c.getString(0), c.getString(1)});
            if (c != null) c.close();
        } catch (Exception e) {}
        return out;
    }
    List<String[]> recents() {
        List<String[]> out = new ArrayList<>();
        try {
            Cursor c = getContentResolver().query(CallLog.Calls.CONTENT_URI,
                new String[]{CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.TYPE},
                null, null, CallLog.Calls.DATE + " DESC LIMIT 100");
            while (c != null && c.moveToNext()) {
                String name = c.getString(0);
                String icon = c.getInt(2) == 3 ? "↙ " : c.getInt(2) == 2 ? "↗ " : "↘ ";
                out.add(new String[]{icon + (name != null ? name : c.getString(1)), c.getString(1)});
            }
            if (c != null) c.close();
        } catch (Exception e) {}
        return out;
    }
    View listView(List<String[]> data) {
        ListView lv = new ListView(this);
        List<String> labels = new ArrayList<>();
        for (String[] d : data) labels.add(d[0] + "\n" + d[1]);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        lv.setOnItemClickListener((p, v, pos, id) -> call(data.get(pos)[1]));
        return lv;
    }
    View keypad() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        TextView display = new TextView(this);
        display.setText(number); display.setTextSize(38);
        display.setTextColor(Color.BLACK); display.setGravity(Gravity.CENTER);
        display.setPadding(0, 40, 0, 30);
        root.addView(display);
        int size = getResources().getDisplayMetrics().widthPixels / 4 - 30;
        String[][] keys = {{"1",""},{"2","ABC"},{"3","DEF"},{"4","GHI"},{"5","JKL"},
            {"6","MNO"},{"7","PQRS"},{"8","TUV"},{"9","WXYZ"},{"*",""},{"0","+"},{"#",""}};
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        for (String[] k : keys) {
            Button btn = new Button(this);
            btn.setText(k[1].isEmpty() ? k[0] : k[0] + "\n" + k[1]);
            btn.setTextSize(20); btn.setTextColor(Color.BLACK);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.rgb(229,229,234));
            btn.setBackground(bg);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = size; lp.height = size; lp.setMargins(16, 12, 16, 12);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> { number += k[0]; display.setText(number); });
            grid.addView(btn);
        }
        root.addView(grid);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        Button callBtn = new Button(this);
        callBtn.setText("📞"); callBtn.setTextSize(26);
        GradientDrawable cg = new GradientDrawable();
        cg.setShape(GradientDrawable.OVAL);
        cg.setColor(Color.rgb(52,199,89));
        callBtn.setBackground(cg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(size, size);
        clp.setMargins(16, 16, 16, 16);
        callBtn.setLayoutParams(clp);
        callBtn.setOnClickListener(v -> { if (!number.isEmpty()) call(number); });
        Button del = new Button(this);
        del.setText("⌫"); del.setTextSize(24);
        del.setBackgroundColor(Color.TRANSPARENT);
        del.setOnClickListener(v -> {
            if (!number.isEmpty()) number = number.substring(0, number.length()-1);
            display.setText(number);
        });
        row.addView(callBtn); row.addView(del);
        root.addView(row);
        return root;
    }
}
