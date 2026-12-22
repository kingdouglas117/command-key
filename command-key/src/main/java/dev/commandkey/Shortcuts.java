package dev.commandkey;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

final class Shortcuts {
    private static final String PREFIX = "shortcut.";

    static int key(Properties bindings, String id) {
        try {
            return Math.max(0, Integer.parseInt(bindings.getProperty(PREFIX + id, "0")));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    static Map<Integer, String> byKey(Properties bindings, String scope) {
        Map<Integer, String> ids = new HashMap<>();
        for (String id : bindings.stringPropertyNames()) {
            if (!id.startsWith(scope)) continue;
            int key = key(bindings, id);
            if (key != 0) ids.put(key, id);
        }
        return ids;
    }

    static boolean update(Properties bindings, String scope, String id, String command, int key) {
        if (command.isEmpty()) {
            bindings.remove(id);
            bindings.remove(PREFIX + id);
            return true;
        }
        if (key != 0 && !id.equals(byKey(bindings, scope).getOrDefault(key, id))) return false;
        bindings.setProperty(id, command);
        if (key == 0) bindings.remove(PREFIX + id);
        else bindings.setProperty(PREFIX + id, Integer.toString(key));
        return true;
    }
}
