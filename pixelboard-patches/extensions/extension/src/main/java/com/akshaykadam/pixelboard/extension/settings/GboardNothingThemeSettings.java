/**
 * NothingBoard / PixelBoard - Nothing OS 5 Aesthetics Extension
 *
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.akshaykadam.pixelboard.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Preference helper for the Nothing OS 5 (Android 17) monochrome & Nothing Red theme.
 */
public final class GboardNothingThemeSettings {
    public static final String PREF_KEY_ENABLED = "nothing_os5_theme_enabled";
    public static final boolean DEFAULT_ENABLED = true;

    private static volatile Boolean cachedEnabled;

    private GboardNothingThemeSettings() {
    }

    public static boolean readEnabled(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_ENABLED;
        }
        return preferences.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static boolean isEnabled(Context context) {
        Boolean cached = cachedEnabled;
        if (cached != null) {
            return cached.booleanValue();
        }
        if (context == null) {
            return DEFAULT_ENABLED;
        }
        try {
            boolean enabled = readEnabled(GboardPatchesSettings.preferences(context));
            cachedEnabled = Boolean.valueOf(enabled);
            return enabled;
        } catch (Throwable ignored) {
            return DEFAULT_ENABLED;
        }
    }

    public static void writeEnabled(SharedPreferences preferences, boolean enabled) {
        cachedEnabled = Boolean.valueOf(enabled);
        if (preferences != null) {
            preferences.edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
        }
    }

    static void clearCacheForTest() {
        cachedEnabled = null;
    }
}
