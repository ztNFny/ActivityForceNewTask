package io.github.ztnfny.activityforcenewtask;

import android.app.AlertDialog;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LogActivity extends Activity {

    private SettingsHelper settingsHelper;
    private ArrayAdapter<String> adapter;
    private LogStore store;
    private Context context;
    final private ArrayList<String> logItems = new ArrayList<>();
    private String listType;

    @Override
    public void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Fit the content to any system-bar insets left by the window decor.
        getWindow().getDecorView().findViewById(android.R.id.content).setFitsSystemWindows(true);

        context = getApplicationContext();

        settingsHelper = new SettingsHelper(context);
        listType = settingsHelper.getListType();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, logItems);
        ListView listView = new ListView(this);
        listView.setId(android.R.id.list);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((final var parent, final var view, final var position, final var id) ->
                onListItemClick(listView, position));
        setContentView(listView);
        store = new LogStore(new File(getFilesDir(), Common.LOG_FILE));

        float scale = getResources().getDisplayMetrics().density;
        int padding = (int) (8 * scale + 0.5f);
        listView.setPadding(padding * 2, padding, padding * 2, padding);
        listView.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);

        Objects.requireNonNull(getActionBar()).setDisplayHomeAsUpEnabled(true);
        setTitle(R.string.pref_log_title);
    }

    @Override
    public void onResume() {
        super.onResume();
        listType = settingsHelper.getListType();
        getLogItems();
    }

    @Override
    public boolean onCreateOptionsMenu(final Menu menu) {
        getMenuInflater().inflate(R.menu.logactivity_menu, menu);
        return true;
    }

    private void onListItemClick(final ListView listView, final int position) {
        String listItem = (String) listView.getItemAtPosition(position);
        if (settingsHelper.addListItem(listItem, listType))
            Toast.makeText(context, R.string.toast_added, Toast.LENGTH_SHORT).show();
        removeLogItem(listItem);
    }

    @Override
    public boolean onOptionsItemSelected(final MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_clear) {
            runStorage(() -> {
                store.clear();
                return store.read();
            });
        } else if (itemId == R.id.action_help) {
            AlertDialog.Builder helpBuilder = new AlertDialog.Builder(this);
            helpBuilder.setTitle(R.string.button_help);
            helpBuilder.setMessage(getString(R.string.logging_help,
                    getString(R.string.acceptable_activity_help)));
            helpBuilder.setPositiveButton(R.string.button_ok, null);
            helpBuilder.show();
        } else if (itemId == android.R.id.home) {
            finish();
        }
        return true;
    }

    private void getLogItems() {
        runStorage(() -> store.read());
    }

    private void removeLogItem(final String logItem) {
        runStorage(() -> store.remove(logItem));
    }

    private interface StorageOperation {
        List<String> run() throws IOException;
    }

    private void runStorage(final StorageOperation operation) {
        LogStore.WORKER.execute(() -> {
            try {
                List<String> entries = operation.run();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    logItems.clear();
                    logItems.addAll(entries);
                    adapter.notifyDataSetChanged();
                });
            } catch (IOException exception) {
                android.util.Log.e("ActivityForceNewTask", "Could not access activity log", exception);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed())
                        Toast.makeText(this, R.string.log_error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
