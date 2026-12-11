package io.github.ztnfny.activityforcenewtask;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentEntryTest {
    @Test public void normalizesAbbreviatedAndPaddedNames() {
        assertEquals("com.example/com.example.MainActivity",
                ComponentEntry.normalize("  com.example/.MainActivity  "));
        assertEquals("com.example/com.example.MainActivity$Nested",
                ComponentEntry.normalize("com.example/com.example.MainActivity$Nested"));
    }

    @Test public void rejectsMalformedInput() {
        for (String value : new String[]{"", "com.example", "pkg/", "/Activity",
                "pkg/Activity/Other", "pkg/Bad Name", "pkg/.Bad\nName", "pkg/9Activity", "pkg/..Activity"}) {
            assertNull(value, ComponentEntry.normalize(value));
        }
        assertNull(ComponentEntry.normalize(null));
    }
}
