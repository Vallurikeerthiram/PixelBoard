/**
 * NothingBoard / PixelBoard - Nothing OS 5 Keyboard Look Runtime
 *
 * Applies Nothing OS 5 (Android 17) monochrome + Nothing Red (#D71921) aesthetics,
 * rounded top corners, hairline-free toolbar framing, and snappy tactile key motion.
 *
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.akshaykadam.pixelboard.extension.keyboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import com.akshaykadam.pixelboard.extension.settings.GboardNothingThemeSettings;

/**
 * Runtime hooks for Nothing OS 5 keyboard surface, toolbar accents, and tactile key feedback.
 */
public final class GboardNothingLookRuntime {
    public static final int NOTHING_RED = Color.parseColor("#D71921");
    public static final int NOTHING_BLACK = Color.parseColor("#000000");
    public static final int NOTHING_SURFACE_DARK = Color.parseColor("#141414");
    public static final int NOTHING_STROKE_DARK = Color.parseColor("#2A2A2A");
    public static final int NOTHING_SURFACE_LIGHT = Color.parseColor("#FFFFFF");
    public static final int NOTHING_STROKE_LIGHT = Color.parseColor("#E0E0E0");

    private static final float KEY_PRESSED_SCALE = 0.94f;
    private static final long KEY_PRESS_DURATION_MS = 55L;
    private static final long KEY_RELEASE_DURATION_MS = 110L;
    private static final float TOP_CORNER_RADIUS_DP = 22f;

    private static final DecelerateInterpolator PRESS_INTERPOLATOR = new DecelerateInterpolator(1.6f);
    private static final OvershootInterpolator RELEASE_INTERPOLATOR = new OvershootInterpolator(1.4f);

    private GboardNothingLookRuntime() {
    }

    /**
     * Called from the TopRoundedKeyboard outline hook on keyboard root views.
     */
    public static void onKeyboardView(View view) {
        if (view == null) {
            return;
        }
        try {
            Context context = view.getContext();
            if (context == null || !GboardNothingThemeSettings.isEnabled(context)) {
                return;
            }
            applyTopRoundedOutline(view, context);
            styleToolbarTree(view, context);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Called from SoftKeyView.setPressed(boolean) to give keys a crisp Nothing tactile spring.
     */
    public static void onSoftKeyPressed(View keyView, boolean pressed) {
        if (keyView == null) {
            return;
        }
        try {
            Context context = keyView.getContext();
            if (context == null || !GboardNothingThemeSettings.isEnabled(context)) {
                return;
            }
            float targetScale = pressed ? KEY_PRESSED_SCALE : 1.0f;
            if (Math.abs(keyView.getScaleX() - targetScale) < 0.002f) {
                return;
            }
            keyView.animate()
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .setDuration(pressed ? KEY_PRESS_DURATION_MS : KEY_RELEASE_DURATION_MS)
                    .setInterpolator(pressed ? PRESS_INTERPOLATOR : RELEASE_INTERPOLATOR)
                    .start();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Called from BasicPopupView.show(...) to animate key preview popups cleanly.
     */
    public static void onPopupViewShown(View popupView) {
        if (popupView == null) {
            return;
        }
        try {
            Context context = popupView.getContext();
            if (context == null || !GboardNothingThemeSettings.isEnabled(context)) {
                return;
            }
            popupView.setScaleX(0.88f);
            popupView.setScaleY(0.88f);
            popupView.setAlpha(0.75f);
            popupView.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(75L)
                    .setInterpolator(RELEASE_INTERPOLATOR)
                    .start();
        } catch (Throwable ignored) {
        }
    }

    static boolean isNightMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void applyTopRoundedOutline(View view, Context context) {
        final float radiusPx = TOP_CORNER_RADIUS_DP * context.getResources().getDisplayMetrics().density;
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                int w = v.getWidth();
                int h = v.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h + Math.round(radiusPx), radiusPx);
                }
            }
        });
    }

    private static void styleToolbarTree(View root, Context context) {
        if (!(root instanceof ViewGroup)) {
            return;
        }
        boolean night = isNightMode(context);
        styleToolbarRecursive((ViewGroup) root, context, night, 0);
    }

    private static void styleToolbarRecursive(ViewGroup group, Context context, boolean night, int depth) {
        if (depth > 6) {
            return;
        }
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null) {
                continue;
            }
            CharSequence desc = child.getContentDescription();
            if (desc != null) {
                String label = desc.toString().toLowerCase();
                if (label.contains("voice") || label.contains("dictat") || label.contains("mic")) {
                    applyNothingRedMicPill(child, context);
                } else if (label.contains("open features") || label.contains("features menu")) {
                    applyNothingMonochromePill(child, context, night);
                }
            }
            if (child instanceof ViewGroup) {
                styleToolbarRecursive((ViewGroup) child, context, night, depth + 1);
            }
        }
    }

    private static void applyNothingRedMicPill(View view, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.OVAL);
        pill.setColor(NOTHING_RED);
        pill.setStroke(Math.max(1, Math.round(density)), Color.argb(40, 255, 255, 255));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            view.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(Color.argb(64, 255, 255, 255)),
                    pill,
                    pill));
        } else {
            view.setBackground(pill);
        }
        tintChildIcons(view, Color.WHITE);
    }

    private static void applyNothingMonochromePill(View view, Context context, boolean night) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.OVAL);
        pill.setColor(night ? NOTHING_SURFACE_DARK : NOTHING_SURFACE_LIGHT);
        pill.setStroke(Math.max(1, Math.round(density)), night ? NOTHING_STROKE_DARK : NOTHING_STROKE_LIGHT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            view.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(Color.argb(40, 215, 25, 33)),
                    pill,
                    pill));
        } else {
            view.setBackground(pill);
        }
        tintChildIcons(view, night ? Color.WHITE : NOTHING_BLACK);
    }

    private static void tintChildIcons(View view, int color) {
        if (view instanceof ImageView) {
            ((ImageView) view).setImageTintList(ColorStateList.valueOf(color));
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                tintChildIcons(group.getChildAt(i), color);
            }
        }
    }
}
