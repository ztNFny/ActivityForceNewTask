package io.github.ztnfny.activityforcenewtask;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** All app log access runs through one worker, including receiver writes. */
final class LogStore {
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    static final long MAX_BYTES = 256 * 1024;
    static final int MAX_VISIBLE_ENTRIES = 1000;
    private final File file;

    LogStore(final File file) { this.file = file; }

    List<String> read() throws IOException {
        ArrayDeque<String> entries = new ArrayDeque<>();
        if (!file.exists()) return new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (entries.size() == MAX_VISIBLE_ENTRIES) entries.removeFirst();
                entries.addLast(line);
            }
        }
        return new ArrayList<>(entries);
    }

    void append(final String entry) throws IOException {
        if (entry == null || entry.indexOf('\n') >= 0 || entry.indexOf('\r') >= 0) return;
        byte[] bytes = (entry + "\n").getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES / 2) return;
        if (file.length() + bytes.length > MAX_BYTES) {
            List<String> entries = read();
            // Retain a tail that leaves room for subsequent appends.
            long retained = 0;
            int start = entries.size();
            while (start > 0) {
                long size = (entries.get(start - 1) + "\n").getBytes(StandardCharsets.UTF_8).length;
                if (retained + size > MAX_BYTES / 2) break;
                retained += size;
                start--;
            }
            write(entries.subList(start, entries.size()));
        }
        try (FileOutputStream output = new FileOutputStream(file, true)) {
            output.write(bytes);
        }
    }

    List<String> remove(final String entry) throws IOException {
        List<String> entries = read();
        entries.removeIf(entry::equals);
        write(entries);
        return entries;
    }

    void clear() throws IOException { write(new ArrayList<>()); }

    private void write(final List<String> entries) throws IOException {
        File temporary = new File(file.getPath() + ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary.toPath(), StandardCharsets.UTF_8)) {
                for (String entry : entries) {
                    writer.write(entry);
                    writer.newLine();
                }
            }
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }
}
