package com.babadola.signature;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
public class DialerActivity extends Activity {
    String number = "";
    TextView display;
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.WHITE);
        root.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_LTR);
        display = new TextView(this);
        display.setTextSize(40); display.setTextColor(Color.BLACK);
        display.setGravity(Gravity.CENTER);
        display.setPadding(0, 60, 0, 40);
        root.addView(display);
        String[][] keys = {{"1",""},{"2","ABC"},{"3","DEF"},{"4","GHI"},{"5","JKL"},
            {"6","MNO"},{"7","PQRS"},{"8","TUV"},{"9","WXYZ"},{"*",""},{"0","+"},{"#",""}};
        int size = getResources().getDisplayMetrics().widthPixels / 4 - 30;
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
            lp.width = size; lp.height = size;
            lp.setMargins(18, 14, 18, 14);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> { number += k[0]; display.setText(number); });
            btn.setOnLongClickListener(v -> {
                if (k[0].equals("0")) { number += "+"; display.setText(number); return true; }
                return false;
            });
            grid.addView(btn);
        }
        root.addView(grid);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        Button call = new Button(this);
        call.setText("📞"); call.setTextSize(28);
        GradientDrawable cg = new GradientDrawable();
        cg.setShape(GradientDrawable.OVAL);
        cg.setColor(Color.rgb(52,199,89));
        call.setBackground(cg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(size, size);
        clp.setMargins(18, 20, 18, 20);
        call.setLayoutParams(clp);
        call.setOnClickListener(v -> {
            if (!number.isEmpty())
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number)));
        });
        Button del = new Button(this);
        del.setText("⌫"); del.setTextSize(26);
        del.setBackgroundColor(Color.TRANSPARENT);
        del.setOnClickListener(v -> {
            if (!number.isEmpty()) number = number.substring(0, number.length()-1);
            display.setText(number);
        });
        row.addView(call); row.addView(del);
        root.addView(row);
        setContentView(root);
    }
}
