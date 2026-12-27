package com.babadola.signature;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public class MainHook implements IXposedHookLoadPackage {
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!p.packageName.equals("com.android.systemui")) return;
        try {
            Class<?> clock = XposedHelpers.findClass("com.android.systemui.statusbar.policy.Clock", p.classLoader);
            XposedHelpers.findAndHookMethod(clock, "setText", CharSequence.class, new XC_MethodHook() {
                protected void beforeHookedMethod(MethodHookParam param) {
                    CharSequence s = (CharSequence) param.args[0];
                    if (s != null && !s.toString().contains("بابا دولا"))
                        param.args[0] = s + "  بابا دولا";
                }
            });
        } catch (Throwable t) { XposedBridge.log(t); }
    }
}
