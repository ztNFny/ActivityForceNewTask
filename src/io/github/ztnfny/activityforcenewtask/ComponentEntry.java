package io.github.ztnfny.activityforcenewtask;

/** Canonical component names shared by manual input and logging. */
final class ComponentEntry {
    private ComponentEntry() {}

    static String normalize(final String value) {
        if (value == null) return null;
        String[] parts = value.trim().split("/", -1);
        if (parts.length != 2 || !validName(parts[0])) return null;
        String activity = parts[1].startsWith(".") ? parts[0] + parts[1] : parts[1];
        return validName(activity) ? parts[0] + "/" + activity : null;
    }

    private static boolean validName(final String name) {
        String[] segments = name.split("\\.", -1);
        for (String segment : segments) {
            if (segment.isEmpty() || !Character.isJavaIdentifierStart(segment.charAt(0))) return false;
            for (int i = 1; i < segment.length(); i++) {
                if (!Character.isJavaIdentifierPart(segment.charAt(i))) return false;
            }
        }
        return true;
    }
}
