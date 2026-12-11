package com.germainz.activityforcenewtask;

import android.app.AlertDialog;
import android.app.ListActivity;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import java.util.ArrayList;

public class BlacklistActivity extends ListActivity {

    private SettingsHelper settingsHelper;
    private ArrayAdapter<String> adapter;
    private AlertDialog addDialog;
    private EditText addInput;
    private String listType;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        settingsHelper = new SettingsHelper(getApplicationContext());
        listType = settingsHelper.getListType();
        ArrayList<String> listItems = new ArrayList<String>(settingsHelper.getListItems(listType));
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listItems);
        setListAdapter(adapter);

        float scale = getResources().getDisplayMetrics().density;
        int padding = (int) (8 * scale + 0.5f);
        getListView().setPadding(padding * 2, padding, padding * 2, padding);
        getListView().setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);

        getActionBar().setDisplayHomeAsUpEnabled(true);
        if (savedInstanceState != null && savedInstanceState.getBoolean("adding"))
            showAddDialog(savedInstanceState.getString("input", ""));
        if (listType.equals(Common.PREF_BLACKLIST))
            setTitle(R.string.list_type_entries_blacklist);
        else
            setTitle(R.string.list_type_entries_whitelist);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.blacklist_menu, menu);
        return true;
    }

    @Override
    public void onListItemClick(ListView listView, View view, int position, long id) {
        String listItem = (String) listView.getItemAtPosition(position);
        removeListItem(listItem, listType);
        super.onListItemClick(listView, view, position, id);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_add) {
            showAddDialog("");
        } else if (itemId == R.id.action_help) {
            AlertDialog.Builder helpBuilder = new AlertDialog.Builder(this);
            helpBuilder.setTitle(R.string.button_help);
            if (listType.equals(Common.PREF_BLACKLIST))
                helpBuilder.setMessage(getString(R.string.blacklist_help,
                        getString(R.string.acceptable_activity_help)));
            else
                helpBuilder.setMessage(getString(R.string.whitelist_help,
                        getString(R.string.acceptable_activity_help)));
            helpBuilder.setPositiveButton(R.string.button_ok, null);
            helpBuilder.show();
        } else if (itemId == android.R.id.home) {
            onBackPressed();
        }
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshItems();
    }

    private void refreshItems() {
        listType = settingsHelper.getListType();
        setTitle(Common.PREF_BLACKLIST.equals(listType)
                ? R.string.list_type_entries_blacklist : R.string.list_type_entries_whitelist);
        ArrayList<String> items = new ArrayList<>(settingsHelper.getListItems(listType));
        java.util.Collections.sort(items);
        adapter.setNotifyOnChange(false);
        adapter.clear();
        adapter.addAll(items);
        adapter.notifyDataSetChanged();
    }

    private void showAddDialog(String text) {
        addInput = new EditText(this);
        addInput.setSingleLine(true);
        addInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        addInput.setText(text);
        addInput.setSelection(text.length());
        addDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.button_add).setView(addInput)
                .setPositiveButton(R.string.button_ok, null)
                .setNegativeButton(R.string.button_cancel, null).create();
        addDialog.setOnShowListener(dialog -> addDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String normalized = ComponentEntry.normalize(addInput.getText().toString());
                    if (normalized == null) {
                        addInput.setError(getString(R.string.invalid_component));
                    } else if (settingsHelper.addListItem(normalized, listType)) {
                        refreshItems();
                        addDialog.dismiss();
                    }
                }));
        addDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        addDialog.show();
        addInput.requestFocus();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        boolean adding = addDialog != null && addDialog.isShowing();
        state.putBoolean("adding", adding);
        if (adding) state.putString("input", addInput.getText().toString());
    }

    @Override
    protected void onDestroy() {
        if (addDialog != null) addDialog.dismiss();
        super.onDestroy();
    }

    private void removeListItem(String s, String listType) {
        settingsHelper.removeListItem(s, listType);
        adapter.remove(s);
    }

}