package io.github.ztnfny.activityforcenewtask;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import static org.junit.Assert.*;

public class LogStoreTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test public void removalPreservesEntriesAppendedAfterDisplayedSnapshot() throws Exception {
        LogStore store = new LogStore(new File(folder.getRoot(), "log"));
        store.append("first");
        assertEquals(Arrays.asList("first"), store.read());
        store.append("newer");
        assertEquals(Arrays.asList("newer"), store.remove("first"));
        assertEquals(Arrays.asList("newer"), store.read());
        store.clear();
        assertTrue(store.read().isEmpty());
    }

    @Test public void rotationBoundsFileAndRetainsLatestEntry() throws Exception {
        File file = new File(folder.getRoot(), "log");
        LogStore store = new LogStore(file);
        String entry = "x".repeat(1024);
        for (int i = 0; i < 600; i++) store.append(entry + i);
        assertTrue(file.length() <= LogStore.MAX_BYTES);
        java.util.List<String> entries = store.read();
        assertEquals(entry + 599, entries.get(entries.size() - 1));
        assertFalse(entries.contains(entry + 0));
    }

    @Test public void missingLogIsEmptyAndReadKeepsBoundedTail() throws Exception {
        File file = new File(folder.getRoot(), "log");
        LogStore store = new LogStore(file);
        assertTrue(store.read().isEmpty());
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 1100; i++) text.append(i).append('\n');
        Files.writeString(file.toPath(), text);
        assertEquals(LogStore.MAX_VISIBLE_ENTRIES, store.read().size());
        assertEquals("100", store.read().get(0));
    }
}
