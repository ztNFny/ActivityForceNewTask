package io.github.ztnfny.activityforcenewtask;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.appcompat.app.AppCompatActivity;

public class Preferences extends AppCompatActivity {
    @Override
    public void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.preferences_activity);
        final Toolbar toolbar = findViewById(R.id.preferences_toolbar);
        setSupportActionBar(toolbar);

        final View root = findViewById(R.id.preferences_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (final var view, final var windowInsets) -> {
            final Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
        final WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), root);
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        if (savedInstanceState == null)
            getSupportFragmentManager().beginTransaction().replace(R.id.preferences_content, new PrefsFragment()).commit();

    }

    public static class PrefsFragment extends PreferenceFragmentCompat {

        @Override
        public void onCreatePreferences(final Bundle savedInstanceState, final String rootKey) {

            getPreferenceManager().setSharedPreferencesName(Common.PREFS);
            getPreferenceManager().setSharedPreferencesMode(MODE_PRIVATE);
            setPreferencesFromResource(R.xml.prefs, rootKey);
            final Activity activity = requireActivity();

            final Preference pref_show_app_icon = this.findPreference("pref_show_app_icon");
            pref_show_app_icon.setOnPreferenceChangeListener((final var preference, final var newValue) -> {
                PackageManager p = activity.getPackageManager();
                int state = (Boolean) newValue ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                final ComponentName alias = new ComponentName(activity, "io.github.ztnfny.activityforcenewtask.PreferencesAlias");
                p.setComponentEnabledSetting(alias, state, PackageManager.DONT_KILL_APP);
                return true;
            });

            final Preference pref_list = this.findPreference("pref_list");
            pref_list.setOnPreferenceClickListener((final var arg0) -> {
                Intent i = new Intent(activity, BlacklistActivity.class);
                startActivity(i);
                return true;
            });

            final Preference pref_log = this.findPreference("pref_log");
            pref_log.setOnPreferenceClickListener((final var arg0) -> {
                Intent i = new Intent(activity, LogActivity.class);
                startActivity(i);
                return true;
            });

        }
    }
}