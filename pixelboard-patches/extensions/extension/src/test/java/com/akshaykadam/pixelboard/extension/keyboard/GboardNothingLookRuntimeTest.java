package com.akshaykadam.pixelboard.extension.keyboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class GboardNothingLookRuntimeTest {

    @Test
    public void onKeyboardViewRoundsOutlineAndStylesMicAndFeaturesButtons() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout root = new FrameLayout(context);
        ImageView micButton = new ImageView(context);
        micButton.setContentDescription("Voice typing");
        ImageView featuresButton = new ImageView(context);
        featuresButton.setContentDescription("Open features menu");
        root.addView(micButton);
        root.addView(featuresButton);

        GboardNothingLookRuntime.onKeyboardView(root);

        assertNotNull(root.getOutlineProvider());
        assertNotNull(micButton.getBackground());
        assertNotNull(featuresButton.getBackground());
    }

    @Test
    public void nullViewsAreHandledSafely() {
        GboardNothingLookRuntime.onKeyboardView(null);
        GboardNothingLookRuntime.onSoftKeyPressed(null, true);
        GboardNothingLookRuntime.onPopupViewShown(null);
        assertEquals(0xFFD71921, GboardNothingLookRuntime.NOTHING_RED);
    }

    @Test
    public void onSoftKeyPressedHandlesViewSafely() {
        Context context = RuntimeEnvironment.getApplication();
        View key = new View(context);
        GboardNothingLookRuntime.onSoftKeyPressed(key, true);
        GboardNothingLookRuntime.onSoftKeyPressed(key, false);
    }
}
