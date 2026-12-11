package io.github.ztnfny.activityforcenewtask;

import android.content.SharedPreferences;
import org.junit.Test;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Arrays;
import static org.junit.Assert.*;

public class SettingsHelperTest {
    private final Map<String, Object> values = new HashMap<>();
    private final SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (final var proxy, final var method, final var args) -> {
                if (method.getName().startsWith("get"))
                    return values.containsKey(args[0]) ? values.get(args[0]) : args[1];
                throw new AssertionError("Unexpected preference operation: " + method.getName());
            });
    private final SettingsHelper settings = new SettingsHelper(preferences);

    @Test
    public void defaultsToEnabledBlacklistWithoutLogging() {
        assertFalse(settings.isModDisabled());
        assertFalse(settings.isLogEnabled());
        assertEquals(Common.PREF_BLACKLIST, settings.getListType());
        assertFalse(settings.isListed("example/.Activity"));
    }

    @Test
    public void readsRemoteChangesWithoutLegacyReloadOrCachedListType() {
        values.put(Common.PREF_BLACKLIST, new HashSet<>(Arrays.asList("blocked/.Activity")));
        assertTrue(settings.isListed("blocked/.Activity"));
        values.put(Common.PREF_LIST_TYPE, Common.PREF_LIST_WHITELIST);
        values.put(Common.PREF_WHITELIST, new HashSet<>(Arrays.asList("allowed/.Activity")));
        assertEquals(Common.PREF_WHITELIST, settings.getListType());
        assertFalse(settings.isListed("blocked/.Activity"));
        assertTrue(settings.isListed("allowed/.Activity"));
        values.put(Common.PREF_DISABLED, true);
        values.put(Common.PREF_LOG_ENABLED, true);
        assertTrue(settings.isModDisabled());
        assertTrue(settings.isLogEnabled());
    }

    @Test
    public void invalidListTypeFallsBackToBlacklist() {
        values.put(Common.PREF_LIST_TYPE, "invalid");
        assertEquals(Common.PREF_BLACKLIST, settings.getListType());
    }
    @Test
    public void forceDecisionReadsModeOnceEvenIfPreferencesChange() {
        int[] reads = {0};
        SharedPreferences changing = (SharedPreferences) Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
                (final var proxy, final var method, final var args) -> {
                    if (method.getName().equals("getString"))
                        return reads[0]++ == 0 ? Common.PREF_LIST_BLACKLIST : Common.PREF_LIST_WHITELIST;
                    if (method.getName().equals("getStringSet")) {
                        assertEquals(Common.PREF_BLACKLIST, args[0]);
                        return new HashSet<>(Arrays.asList("blocked/Activity"));
                    }
                    throw new AssertionError(method.getName());
                });
        assertFalse(new SettingsHelper(changing).shouldForceNewTask("blocked/Activity"));
        assertEquals(1, reads[0]);
    }

}
