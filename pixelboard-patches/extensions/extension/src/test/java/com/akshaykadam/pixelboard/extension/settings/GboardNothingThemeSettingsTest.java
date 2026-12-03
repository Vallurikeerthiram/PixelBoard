package com.akshaykadam.pixelboard.extension.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class GboardNothingThemeSettingsTest {

    @After
    public void tearDown() {
        GboardNothingThemeSettings.clearCacheForTest();
    }

    @Test
    public void defaultIsEnabled() {
        assertTrue(GboardNothingThemeSettings.readEnabled(null));
        assertTrue(GboardNothingThemeSettings.isEnabled(RuntimeEnvironment.getApplication()));
    }

    @Test
    public void writeEnabledPersistsValue() {
        var prefs = GboardPatchesSettings.preferences(RuntimeEnvironment.getApplication());
        GboardNothingThemeSettings.writeEnabled(prefs, false);
        assertFalse(GboardNothingThemeSettings.readEnabled(prefs));
        assertFalse(GboardNothingThemeSettings.isEnabled(RuntimeEnvironment.getApplication()));

        GboardNothingThemeSettings.writeEnabled(prefs, true);
        assertTrue(GboardNothingThemeSettings.readEnabled(prefs));
        assertTrue(GboardNothingThemeSettings.isEnabled(RuntimeEnvironment.getApplication()));
    }
}
