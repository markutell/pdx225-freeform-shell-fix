package id.pdx225.freeformhook;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.util.List;

/**
 * Runtime workaround for the PDX225 LOS 24 legacy-freeform fallback issue.
 * Only hooks SystemUI and only suppresses the fallback observer callback when
 * the transition contains a legacy freeform task on the built-in display (0).
 */
public final class FreeformHook implements IXposedHookLoadPackage {
    private static final String TAG = "[PDX225-Freeform] ";
    private static final String SYSTEM_UI = "com.android.systemui";
    private static final String OBSERVER =
            "com.android.wm.shell.desktopmode.FreeformFallbackTransitionObserver";
    private static final int WINDOWING_MODE_FREEFORM = 5;
    private static final int DEFAULT_DISPLAY = 0;

    private static volatile boolean hookInstalled;
    private static volatile boolean loggedSuppression;

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if (!SYSTEM_UI.equals(lpparam.packageName) || hookInstalled) {
            return;
        }

        try {
            final Class<?> observerClass = XposedHelpers.findClassIfExists(
                    OBSERVER, lpparam.classLoader);
            if (observerClass == null) {
                XposedBridge.log(TAG + "Observer class not found in SystemUI classloader");
                return;
            }

            XposedBridge.hookAllMethods(observerClass, "onTransitionReady",
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (param.args == null || param.args.length == 0
                                    || param.args[0] == null) {
                                return;
                            }
                            try {
                                Object rawChanges = XposedHelpers.callMethod(
                                        param.args[0], "getChanges");
                                if (!(rawChanges instanceof Iterable)) {
                                    return;
                                }

                                for (Object change : (Iterable<?>) rawChanges) {
                                    if (change == null) continue;
                                    Object taskInfo = XposedHelpers.callMethod(
                                            change, "getTaskInfo");
                                    if (taskInfo == null) continue;

                                    int windowingMode = ((Number) XposedHelpers.callMethod(
                                            taskInfo, "getWindowingMode")).intValue();
                                    int displayId = XposedHelpers.getIntField(
                                            taskInfo, "displayId");

                                    if (windowingMode == WINDOWING_MODE_FREEFORM
                                            && displayId == DEFAULT_DISPLAY) {
                                        // This observer's only purpose is to move orphan
                                        // freeform tasks into a Desktop Mode desk. On the
                                        // internal display this desk is unavailable, and the
                                        // fallback can leave the task invisible/unrecovered.
                                        param.setResult(null);
                                        if (!loggedSuppression) {
                                            loggedSuppression = true;
                                            XposedBridge.log(TAG
                                                    + "Suppressed desktop fallback for legacy "
                                                    + "freeform task on display 0");
                                        }
                                        return;
                                    }
                                }
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + "Observer inspection failed: " + t);
                            }
                        }
                    });

            hookInstalled = true;
            XposedBridge.log(TAG + "Hook installed in SystemUI: " + OBSERVER
                    + ".onTransitionReady");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "Hook installation failed: " + t);
        }
    }
}
