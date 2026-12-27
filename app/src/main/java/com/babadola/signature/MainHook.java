package com.babadola.signature;
import android.widget.TextView;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public class MainHook implements IXposedHookLoadPackage {
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!p.packageName.equals("com.android.systemui")) return;
        XposedBridge.log("BabaDola: loaded in SystemUI");
        XC_MethodHook hook = new XC_MethodHook() {
            protected void beforeHookedMethod(MethodHookParam param) {
                CharSequence s = (CharSequence) param.args[0];
                if (s == null) return;
                String t = s.toString().trim();
                if (t.length() <= 8 && t.matches("^[0-9٠-٩]{1,2}[:：][0-9٠-٩]{2}.*")
                        && !t.contains("بابا دولا"))
                    param.args[0] = t + "  بابا دولا";
            }
        };
        XposedHelpers.findAndHookMethod(TextView.class, "setText",
            CharSequence.class, TextView.BufferType.class, hook);
    }
}
