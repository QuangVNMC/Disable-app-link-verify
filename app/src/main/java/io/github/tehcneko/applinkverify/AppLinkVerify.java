package io.github.tehcneko.applinkverify;

import android.content.Intent;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Disables Android App Links verification on Android 13 and above, restoring the legacy
 * link-handling behaviour.
 *
 * <p>The framework decides whether an intent is an App Link through
 * {@code DomainVerificationUtils.isDomainVerificationIntent(Intent, long)}. Forcing that
 * check to false makes the resolver skip App Link approval entirely.</p>
 */
public class AppLinkVerify implements IXposedHookLoadPackage {

    private static final String TAG = "AppLinkVerify";
    private static final String UTILS_CLASS =
            "com.android.server.pm.verify.domain.DomainVerificationUtils";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (!"android".equals(loadPackageParam.packageName)) {
            return;
        }

        try {
            Class<?> utils = XposedHelpers.findClass(UTILS_CLASS, loadPackageParam.classLoader);
            XposedHelpers.findAndHookMethod(utils, "isDomainVerificationIntent",
                    Intent.class, long.class, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            param.setResult(false);
                        }
                    });
            XposedBridge.log(TAG + ": App Link verification disabled (Android 13+)");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": failed to hook isDomainVerificationIntent: " + t);
        }
    }
}
