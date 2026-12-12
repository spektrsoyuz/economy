/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy;

import java.util.Locale;

/**
 * Class for plugin-wide constants.
 *
 * @since 1.0.0
 */
public final class Constants {

    // Locale
    public static final Locale DEFAULT_LOCALE = Locale.US;

    // Config paths
    public static final String CONFIG_PRIMARY = "config.conf";
    public static final String CONFIG_MESSAGES = "messages.conf";

    // Constructor
    private Constants() {
        throw new UnsupportedOperationException("This class cannot be instantiated.");
    }

}
