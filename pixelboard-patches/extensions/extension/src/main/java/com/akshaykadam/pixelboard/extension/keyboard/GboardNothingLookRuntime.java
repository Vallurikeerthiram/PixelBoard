/**
 * NothingBoard / PixelBoard - Nothing OS 5 Keyboard Look Runtime
 *
 * Applies Nothing OS 5 (Android 17) AMOLED black / crisp light monochrome surface,
 * Nothing Red (#D71921) mic & Enter accents, rounded top corners, and tactile key motion.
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
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import com.akshaykadam.pixelboard.extension.settings.GboardNothingThemeSettings;

/**
 * Runtime hooks for Nothing OS 5 keyboard surface, keycaps, toolbar accents, and tactile feedback.
 */
public final class GboardNothingLookRuntime {
    public static final int NOTHING_RED = Color.parseColor("#D71921");
    public static final int NOTHING_BLACK = Color.parseColor("#000000");
    public static final int NOTHING_KEY_DARK = Color.parseColor("#181818");
    public static final int NOTHING_SURFACE_DARK = Color.parseColor("#121212");
    public static final int NOTHING_STROKE_DARK = Color.parseColor("#2A2A2A");
    public static final int NOTHING_BG_LIGHT = Color.parseColor("#F2F2F2");
    public static final int NOTHING_SURFACE_LIGHT = Color.parseColor("#FFFFFF");
    public static final int NOTHING_STROKE_LIGHT = Color.parseColor("#DCDCDC");

    private static final float KEY_PRESSED_SCALE = 0.94f;
    private static final long KEY_PRESS_DURATION_MS = 55L;
    private static final long KEY_RELEASE_DURATION_MS = 110L;
    private static final float TOP_CORNER_RADIUS_DP = 22f;
    private static final float KEY_CORNER_RADIUS_DP = 10f;

    private static final DecelerateInterpolator PRESS_INTERPOLATOR = new DecelerateInterpolator(1.6f);
    private static final OvershootInterpolator RELEASE_INTERPOLATOR = new OvershootInterpolator(1.4f);

    private GboardNothingLookRuntime() {
    }

    /**
     * Called from TopRoundedKeyboard, SoftKeyboardView.onAttachedToWindow, and AccessPointsBar.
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
            boolean night = isNightMode(context);
            View surfaceRoot = findKeyboardSurfaceRoot(view);
            applyNothingSurface(surfaceRoot, context, night);
            applyTopRoundedOutline(surfaceRoot, context);
            styleTree(surfaceRoot, context, night, 0);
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

    private static View findKeyboardSurfaceRoot(View view) {
        View current = view;
        for (int i = 0; i < 4; i++) {
            ViewParent parent = current.getParent();
            if (!(parent instanceof View)) {
                break;
            }
            View parentView = (View) parent;
            String className = parentView.getClass().getName();
            if (className.contains("KeyboardView") || className.contains("keyboard")) {
                current = parentView;
            } else {
                break;
            }
        }
        return current;
    }

    private static void applyNothingSurface(View view, Context context, boolean night) {
        view.setBackgroundColor(night ? NOTHING_BLACK : NOTHING_BG_LIGHT);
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

    private static void styleTree(View view, Context context, boolean night, int depth) {
        if (view == null || depth > 8) {
            return;
        }
        String className = view.getClass().getName();
        CharSequence desc = view.getContentDescription();
        String label = desc != null ? desc.toString().toLowerCase() : "";

        if (label.contains("voice") || label.contains("dictat") || label.contains("mic")) {
            applyNothingRedOval(view, context);
            return;
        }
        if (label.contains("open features") || label.contains("features menu")) {
            applyNothingMonochromeOval(view, context, night);
            return;
        }
        if (className.endsWith("SoftKeyView")) {
            if (isActionEnterKey(label)) {
                applyNothingRedKeycap(view, context);
            } else {
                applyNothingKeycap(view, context, night);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                styleTree(group.getChildAt(i), context, night, depth + 1);
            }
        }
    }

    private static boolean isActionEnterKey(String label) {
        return label.equals("enter")
                || label.equals("done")
                || label.equals("search")
                || label.equals("send")
                || label.equals("go")
                || label.equals("next")
                || label.contains("action");
    }

    private static void applyNothingRedOval(View view, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.OVAL);
        pill.setColor(NOTHING_RED);
        pill.setStroke(Math.max(1, Math.round(density)), Color.argb(48, 255, 255, 255));
        setRippleOrBackground(view, pill, Color.argb(64, 255, 255, 255));
        tintChildContent(view, Color.WHITE);
    }

    private static void applyNothingMonochromeOval(View view, Context context, boolean night) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.OVAL);
        pill.setColor(night ? NOTHING_SURFACE_DARK : NOTHING_SURFACE_LIGHT);
        pill.setStroke(Math.max(1, Math.round(density)), night ? NOTHING_STROKE_DARK : NOTHING_STROKE_LIGHT);
        setRippleOrBackground(view, pill, Color.argb(40, 215, 25, 33));
        tintChildContent(view, night ? Color.WHITE : NOTHING_BLACK);
    }

    private static void applyNothingRedKeycap(View view, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable keyBg = new GradientDrawable();
        keyBg.setShape(GradientDrawable.RECTANGLE);
        keyBg.setCornerRadius(KEY_CORNER_RADIUS_DP * density);
        keyBg.setColor(NOTHING_RED);
        setRippleOrBackground(view, keyBg, Color.argb(72, 255, 255, 255));
        tintChildContent(view, Color.WHITE);
    }

    private static void applyNothingKeycap(View view, Context context, boolean night) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable keyBg = new GradientDrawable();
        keyBg.setShape(GradientDrawable.RECTANGLE);
        keyBg.setCornerRadius(KEY_CORNER_RADIUS_DP * density);
        keyBg.setColor(night ? NOTHING_KEY_DARK : NOTHING_SURFACE_LIGHT);
        keyBg.setStroke(Math.max(1, Math.round(density * 0.75f)),
                night ? NOTHING_STROKE_DARK : NOTHING_STROKE_LIGHT);
        setRippleOrBackground(view, keyBg, Color.argb(40, 215, 25, 33));
        tintChildContent(view, night ? Color.WHITE : NOTHING_BLACK);
    }

    private static void setRippleOrBackground(View view, GradientDrawable shape, int rippleColor) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            view.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor),
                    shape,
                    shape));
        } else {
            view.setBackground(shape);
        }
    }

    private static void tintChildContent(View view, int color) {
        if (view instanceof ImageView) {
            ((ImageView) view).setImageTintList(ColorStateList.valueOf(color));
            return;
        }
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(color);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                tintChildContent(group.getChildAt(i), color);
            }
        }
    }
}
