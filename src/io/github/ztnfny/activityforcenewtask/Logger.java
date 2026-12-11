package io.github.ztnfny.activityforcenewtask;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.io.File;
import java.io.IOException;

public class Logger extends BroadcastReceiver {
    @Override
    public void onReceive(final Context context, final Intent intent) {
        String entry = ComponentEntry.normalize(intent.getStringExtra(Common.INTENT_COMPONENT_EXTRA));
        if (entry == null) return;
        PendingResult pending = goAsync();
        File file = new File(context.getFilesDir(), Common.LOG_FILE);
        LogStore.WORKER.execute(() -> {
            try {
                new LogStore(file).append(entry);
            } catch (IOException exception) {
                Log.e("ActivityForceNewTask", "Could not append activity log", exception);
            } finally {
                pending.finish();
            }
        });
    }
}
