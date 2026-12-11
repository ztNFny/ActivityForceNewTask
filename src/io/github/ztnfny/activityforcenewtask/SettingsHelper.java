package io.github.ztnfny.activityforcenewtask;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.util.HashSet;
import java.util.Set;


public class SettingsHelper {
    private final SharedPreferences sharedPreferences;
    private Context context;

    // Framework-managed, read-only remote preferences in system_server.
    public SettingsHelper(final SharedPreferences preferences) {
        sharedPreferences = preferences;
    }

    // Called from activities.
    public SettingsHelper(final Context context) {
        sharedPreferences = context.getSharedPreferences(Common.PREFS, Context.MODE_PRIVATE);
        this.context = context;
    }

    public boolean isModDisabled() {
        return sharedPreferences.getBoolean(Common.PREF_DISABLED, false);
    }

    public boolean isLogEnabled() {
        return sharedPreferences.getBoolean(Common.PREF_LOG_ENABLED, false);
    }

    public boolean isListed(final String component) {
        return getListItems(getListType()).contains(component);
    }

    public boolean shouldForceNewTask(final String component) {
        String listType = getListType();
        boolean listed = getListItems(listType).contains(component);
        return Common.PREF_WHITELIST.equals(listType) == listed;
    }

    // The methods below are only called from activities (SharedPreferences)
    public boolean addListItem(final String listItem, final String listType) {
        final String normalizedItem = ComponentEntry.normalize(listItem);
        if (normalizedItem == null) {
            Toast.makeText(context, R.string.invalid_component, Toast.LENGTH_SHORT).show();
            return false;
        }
        Set<String> set = new HashSet<>();
        Set<String> listItems = getListItems(listType);
        if (listItems.contains(normalizedItem)) {
            Toast.makeText(context, R.string.toast_duplicate, Toast.LENGTH_SHORT).show();
            return false;
        }
        set.addAll(listItems);
        set.add(normalizedItem);
        SharedPreferences.Editor prefEditor = sharedPreferences.edit();
        prefEditor.putStringSet(listType, set);
        prefEditor.apply();
        return true;
    }

    public void removeListItem(final String listItem, final String listType) {
        SharedPreferences.Editor prefEditor = sharedPreferences.edit();
        Set<String> stringSet = new HashSet<>(getListItems(listType));
        stringSet.remove(listItem);
        prefEditor.putStringSet(listType, stringSet);
        prefEditor.apply();
    }

    public Set<String> getListItems(final String listType) {
        return sharedPreferences.getStringSet(listType, new HashSet<>());
    }

    public String getListType() {
        String value = sharedPreferences.getString(Common.PREF_LIST_TYPE, Common.PREF_LIST_DEFAULT);
        return Common.PREF_LIST_WHITELIST.equals(value) ? Common.PREF_WHITELIST : Common.PREF_BLACKLIST;
    }
}
