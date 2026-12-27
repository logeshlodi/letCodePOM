package io.github.logeshlodi.letcode.base;

import java.util.Arrays;
import java.util.Locale;

/** The browsers the framework can start. */
public enum Browser {

    CHROME, FIREFOX, EDGE;

    /** Turns a setting such as "firefox" or "Edge" into a Browser, with a clear error for typos. */
    public static Browser from(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown browser '" + name + "'. Use one of "
                    + Arrays.toString(values()).toLowerCase(Locale.ROOT), e);
        }
    }
}
