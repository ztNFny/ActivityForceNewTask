package io.github.ztnfny.activityforcenewtask;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.util.Log;

import androidx.annotation.NonNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import io.github.libxposed.api.XposedModule;

public class XposedMod extends XposedModule {
    private static final String TAG = "ActivityForceNewTask";

    // This system-server module intentionally hooks private framework implementation classes.
    @SuppressLint("PrivateApi")
    @Override
    public void onSystemServerStarting(@NonNull final SystemServerStartingParam param) {
        try {
            Class<?> activityRecord = Class.forName(
                    "com.android.server.wm.ActivityRecord", false, param.getClassLoader());
            Field intentField = field(activityRecord, "intent");
            Field requestCodeField = field(activityRecord, "requestCode");
            Field infoField = field(activityRecord, "info");
            Field launchedFromUidField = field(activityRecord, "launchedFromUid");
            Field componentField = field(activityRecord, "mActivityComponent");
            Field serviceField = field(activityRecord, "mAtmService");
            Field contextField = field(serviceField.getType(), "mContext");
            SettingsHelper settings = new SettingsHelper(getRemotePreferences(Common.PREFS));

            for (Constructor<?> constructor : activityRecord.getDeclaredConstructors()) {
                hook(constructor).intercept((final var chain) -> {
                    // Preserve constructor exceptions and only inspect fully initialized records.
                    Object result = chain.proceed();
                    try {
                        Object record = chain.getThisObject();
                        Intent intent = (Intent) intentField.get(record);
                        if (settings.isModDisabled() || intent == null
                                || requestCodeField.getInt(record) != -1
                                || (intent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0
                                || intent.getAction() == null) return result;

                        ActivityInfo info = (ActivityInfo) infoField.get(record);
                        if (info == null || info.applicationInfo == null
                                || launchedFromUidField.getInt(record) == info.applicationInfo.uid)
                            return result;
                        ComponentName component = (ComponentName) componentField.get(record);
                        if (component == null) return result;
                        String componentName = component.flattenToString();

                        try {
                            if (settings.isLogEnabled()) {
                                log(Log.INFO, TAG, "componentString: " + componentName);
                                Context context = (Context) contextField.get(serviceField.get(record));
                                if (context != null) {
                                    context.sendBroadcast(new Intent(Common.INTENT_LOG)
                                            .setComponent(new ComponentName(Common.PACKAGE_NAME,
                                                    Common.PACKAGE_NAME + ".Logger"))
                                            .putExtra(Common.INTENT_COMPONENT_EXTRA, componentName));
                                }
                            }
                        } catch (Exception exception) {
                            log(Log.ERROR, TAG, "Could not log activity", exception);
                        }

                        if (!settings.shouldForceNewTask(componentName)) return result;
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    } catch (Exception exception) {
                        // A module error must not turn a successful system-server constructor into a failure.
                        log(Log.ERROR, TAG, "Could not process ActivityRecord", exception);
                    }
                    return result;
                });
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            log(Log.ERROR, TAG, "Could not install ActivityRecord hooks", exception);
        }
    }

    private static Field field(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Framework fields can move to a superclass between Android releases.
            }
        }
        assert type != null;
        throw new NoSuchFieldException(type.getName() + "." + name);
    }
}
