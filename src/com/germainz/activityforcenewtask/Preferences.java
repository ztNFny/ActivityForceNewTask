package com.germainz.activityforcenewtask;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.appcompat.app.AppCompatActivity;

public class Preferences extends AppCompatActivity {
    @Override
    public void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null)
            getSupportFragmentManager().beginTransaction().replace(android.R.id.content, new PrefsFragment()).commit();

    }

    public static class PrefsFragment extends PreferenceFragmentCompat {

        @Override
        public void onCreatePreferences(final Bundle savedInstanceState, final String rootKey) {

            getPreferenceManager().setSharedPreferencesName(Common.PREFS);
            getPreferenceManager().setSharedPreferencesMode(MODE_PRIVATE);
            setPreferencesFromResource(R.xml.prefs, rootKey);
            final Activity activity = requireActivity();

            final Preference pref_show_app_icon = this.findPreference("pref_show_app_icon");
            pref_show_app_icon.setOnPreferenceChangeListener((preference, newValue) -> {
                PackageManager p = activity.getPackageManager();
                int state = (Boolean) newValue ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                final ComponentName alias = new ComponentName(activity, "com.germainz.activityforcenewtask.PreferencesAlias");
                p.setComponentEnabledSetting(alias, state, PackageManager.DONT_KILL_APP);
                return true;
            });

            final Preference pref_list = this.findPreference("pref_list");
            pref_list.setOnPreferenceClickListener(arg0 -> {
                Intent i = new Intent(activity, BlacklistActivity.class);
                startActivity(i);
                return true;
            });

            final Preference pref_log = this.findPreference("pref_log");
            pref_log.setOnPreferenceClickListener(arg0 -> {
                Intent i = new Intent(activity, LogActivity.class);
                startActivity(i);
                return true;
            });

        }
    }
}