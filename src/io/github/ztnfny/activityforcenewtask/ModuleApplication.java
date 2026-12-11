package io.github.ztnfny.activityforcenewtask;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.UserManager;
import android.util.Log;

import androidx.annotation.NonNull;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;

/** Keeps the existing private UI preferences mirrored to the framework's remote store. */
public class ModuleApplication extends Application {
    private SharedPreferences localPreferences;
    private XposedService service;
    // SharedPreferences keeps listeners weakly; retain this listener for the app lifetime.
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceListener =
            (final var preferences, final var key) -> publishPreferences();

    @Override
    public void onCreate() {
        super.onCreate();
        XposedServiceHelper.registerListener(new XposedServiceHelper.OnServiceListener() {
            @Override
            public void onServiceBind(@NonNull final XposedService boundService) {
                synchronized (ModuleApplication.this) {
                    service = boundService;
                    publishPreferences();
                }
            }

            @Override
            public void onServiceDied(@NonNull final XposedService deadService) {
                synchronized (ModuleApplication.this) {
                    if (service == deadService) service = null;
                }
            }
        });
        if (getSystemService(UserManager.class).isUserUnlocked()) {
            initializePreferences();
        } else {
            // The service provider can start this application during Direct Boot.
            BroadcastReceiver unlockReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(final Context context, final Intent intent) {
                    initializePreferences();
                    unregisterReceiver(this);
                }
            };
            registerReceiver(unlockReceiver, new IntentFilter(Intent.ACTION_USER_UNLOCKED));
            if (getSystemService(UserManager.class).isUserUnlocked()) {
                initializePreferences();
            }
        }
    }

    private synchronized void initializePreferences() {
        if (localPreferences != null) return;
        localPreferences = getSharedPreferences(Common.PREFS, MODE_PRIVATE);
        localPreferences.registerOnSharedPreferenceChangeListener(preferenceListener);
        publishPreferences();
    }

    private synchronized void publishPreferences() {
        if (service == null || localPreferences == null) return;
        try {
            SharedPreferences.Editor editor = service.getRemotePreferences(Common.PREFS).edit().clear();
            for (Map.Entry<String, ?> entry : localPreferences.getAll().entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                else if (value instanceof String) editor.putString(key, (String) value);
                else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                else if (value instanceof Long) editor.putLong(key, (Long) value);
                else if (value instanceof Float) editor.putFloat(key, (Float) value);
                else if (value instanceof Set<?>) {
                    Set<String> copy = new HashSet<>();
                    for (Object item : (Set<?>) value) copy.add((String) item);
                    editor.putStringSet(key, copy);
                }
            }
            editor.apply();
        } catch (RuntimeException exception) {
            Log.e("ActivityForceNewTask", "Could not publish Xposed settings", exception);
        }
    }
}
