package com.mycompany.projectfinal;

import java.util.Collection;

/**
 * Generates IDs such as BOR1001 / MEM1001 that never collide with existing ones,
 * even after records have been deleted.
 */
public final class IdGenerator {
    private IdGenerator() {}

    public static String next(String prefix, Collection<String> existingIds, int firstNumber) {
        int max = firstNumber - 1;
        if (existingIds != null) {
            for (String id : existingIds) {
                if (id != null && id.startsWith(prefix)) {
                    try {
                        max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                    } catch (NumberFormatException ignored) {
                        // not one of our generated IDs - skip it
                    }
                }
            }
        }
        return prefix + (max + 1);
    }
}
