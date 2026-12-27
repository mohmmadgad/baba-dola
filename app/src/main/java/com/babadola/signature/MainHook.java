package com.babadola.signature;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.widget.TextView;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public class MainHook implements IXposedHookLoadPackage {
    static Bitmap circle;
    Bitmap getCircle(Context c) throws Exception {
        if (circle != null) return circle;
        Context m = c.createPackageContext("com.babadola.signature", 0);
        int id = m.getResources().getIdentifier("baba", "drawable", "com.babadola.signature");
        Bitmap src = BitmapFactory.decodeResource(m.getResources(), id);
        int s = Math.min(src.getWidth(), src.getHeight());
        Bitmap sq = Bitmap.createBitmap(src, (src.getWidth()-s)/2, (src.getHeight()-s)/2, s, s);
        circle = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(circle);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new BitmapShader(sq, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        cv.drawCircle(s/2f, s/2f, s/2f, p);
        return circle;
    }
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!p.packageName.equals("com.android.systemui")) return;
        final XSharedPreferences prefs = new XSharedPreferences("com.babadola.signature","baba");
        XposedHelpers.findAndHookMethod(TextView.class, "setText",
            CharSequence.class, TextView.BufferType.class, new XC_MethodHook() {
            protected void beforeHookedMethod(MethodHookParam param) {
                CharSequence s = (CharSequence) param.args[0];
                if (s == null) return;
                String t = s.toString().trim();
                prefs.reload();
                String name = prefs.getString("name","بابا دولا");
                if (!prefs.getBoolean("on",true)) return;
                if (t.length() > 8 || t.contains(name)
                    || !t.matches("^[0-9٠-٩]{1,2}[:：][0-9٠-٩]{2}.*")) return;
                try {
                    TextView tv = (TextView) param.thisObject;
                    int size = (int) tv.getTextSize();
                    BitmapDrawable d = new BitmapDrawable(tv.getResources(), getCircle(tv.getContext()));
                    d.setBounds(0, 0, size, size);
                    SpannableStringBuilder b = new SpannableStringBuilder();
                    if (prefs.getBoolean("photo",true)) b.append("\uFFFC ");
                    b.append(name).append(" ").append(t);
                    if (prefs.getBoolean("photo",true))
                        b.setSpan(new ImageSpan(d, ImageSpan.ALIGN_CENTER), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    param.args[0] = b;
                } catch (Throwable e) {
                    XposedBridge.log(e);
                    param.args[0] = t + "  " + name;
                }
            }
        });
    }
}
