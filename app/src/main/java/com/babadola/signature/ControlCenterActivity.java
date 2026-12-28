package com.babadola.signature;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
public class ControlCenterActivity extends Activity {
    boolean torch = false;
    GradientDrawable bg(int c, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(c); g.setCornerRadius(r); return g;
    }
    TextView tile(String label, boolean on, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setText(label); t.setTextColor(Color.WHITE); t.setTextSize(28);
        t.setGravity(Gravity.CENTER);
        t.setBackground(bg(on ? Color.parseColor("#0A84FF") : Color.parseColor("#3A3A3C"), 90f));
        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0; p.height = 240; p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        p.setMargins(14, 14, 14, 14); t.setLayoutParams(p);
        t.setOnClickListener(l); return t;
    }
    void refresh() { recreate(); }
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(50, 140, 50, 50);
        root.setBackgroundColor(Color.parseColor("#E61C1C1E"));
        root.setOnClickListener(v -> finish());
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        BluetoothAdapter bt = BluetoothAdapter.getDefaultAdapter();
        boolean airplane = Settings.Global.getInt(getContentResolver(), Settings.Global.AIRPLANE_MODE_ON, 0) != 0;
        grid.addView(tile("✈️", airplane, v -> startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))));
        grid.addView(tile("📶", wifi != null && wifi.isWifiEnabled(), v -> startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS))));
        grid.addView(tile("🛜", bt != null && bt.isEnabled(), v -> startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
        grid.addView(tile("🔦", torch, v -> {
            try {
                CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
                torch = !torch;
                cm.setTorchMode(cm.getCameraIdList()[0], torch);
                ((TextView) v).setBackground(bg(torch ? Color.WHITE : Color.parseColor("#3A3A3C"), 90f));
            } catch (Exception e) {}
        }));
        grid.addView(tile("🌙", false, v -> startActivity(new Intent("android.settings.ZEN_MODE_SETTINGS"))));
        grid.addView(tile("📷", false, v -> {
            Intent i = new Intent("android.media.action.IMAGE_CAPTURE");
            startActivity(i);
        }));
        grid.addView(tile("⏰", false, v -> startActivity(new Intent("android.intent.action.SHOW_ALARMS"))));
        grid.addView(tile("🧮", false, v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.google.android.calculator");
            if (i != null) startActivity(i);
        }));
        root.addView(grid);
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        TextView bl = new TextView(this); bl.setText("☀️  السطوع");
        bl.setTextColor(Color.WHITE); bl.setTextSize(17); bl.setPadding(10, 50, 10, 10);
        root.addView(bl);
        SeekBar bright = new SeekBar(this); bright.setMax(255);
        try { bright.setProgress(Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS)); } catch (Exception e) {}
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                if (u) Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.max(p, 10));
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(bright);
        TextView vl = new TextView(this); vl.setText("🔊  الصوت");
        vl.setTextColor(Color.WHITE); vl.setTextSize(17); vl.setPadding(10, 40, 10, 10);
        root.addView(vl);
        SeekBar vol = new SeekBar(this);
        vol.setMax(am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        vol.setProgress(am.getStreamVolume(AudioManager.STREAM_MUSIC));
        vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                if (u) am.setStreamVolume(AudioManager.STREAM_MUSIC, p, 0);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(vol);
        setContentView(root);
    }
}
