/**
 * NothingBoard / PixelBoard - Nothing OS 5 Keyboard Look Runtime
 *
 * Applies Nothing OS 5 (Android 17) translucent dark/light glass surface,
 * subtle Nothing white keycaps with white wavy tap ripple, Nothing Red (#D71921)
 * Enter/Search & Mic accents, and uniform InsetDrawable keycap geometry.
 *
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.akshaykadam.pixelboard.extension.keyboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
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
 * Runtime hooks for Nothing OS 5 translucent keyboard surface, uniform keycaps, and wavy white tap motion.
 */
public final class GboardNothingLookRuntime {
    public static final int NOTHING_RED = Color.parseColor("#D71921");
    public static final int NOTHING_BLACK = Color.parseColor("#000000");

    // Translucent Nothing OS 5 glass surfaces
    private static final int NOTHING_GLASS_DARK = Color.parseColor("#E608080A");
    private static final int NOTHING_GLASS_LIGHT = Color.parseColor("#E8F4F4F4");

    // Subtle Nothing white keycap fills & hairline strokes
    private static final int KEY_FILL_DARK = Color.parseColor("#16FFFFFF");
    private static final int KEY_STROKE_DARK = Color.parseColor("#24FFFFFF");
    private static final int KEY_FILL_LIGHT = Color.parseColor("#B8FFFFFF");
    private static final int KEY_STROKE_LIGHT = Color.parseColor("#1F000000");

    // Subtle Nothing white wavy ripple on tap (replaces red ripple)
    private static final int RIPPLE_WHITE_DARK = Color.parseColor("#38FFFFFF");
    private static final int RIPPLE_SUBTLE_LIGHT = Color.parseColor("#22000000");

    private static final int TOOLBAR_PILL_DARK = Color.parseColor("#1AFFFFFF");
    private static final int TOOLBAR_PILL_LIGHT = Color.parseColor("#CCFFFFFF");

    private static final float KEY_PRESSED_SCALE = 0.945f;
    private static final long KEY_PRESS_DURATION_MS = 50L;
    private static final long KEY_RELEASE_DURATION_MS = 135L;
    private static final float TOP_CORNER_RADIUS_DP = 22f;
    private static final float KEY_CORNER_RADIUS_DP = 11f;

    private static final DecelerateInterpolator PRESS_INTERPOLATOR = new DecelerateInterpolator(1.5f);
    private static final OvershootInterpolator RELEASE_INTERPOLATOR = new OvershootInterpolator(1.65f);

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
            applyNothingSurface(surfaceRoot, night);
            applyTopRoundedOutline(surfaceRoot, context);
            styleTree(surfaceRoot, context, night, 0);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Called from SoftKeyView.setPressed(boolean) for subtle Nothing wavy spring motion on tap.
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
            popupView.setScaleX(0.90f);
            popupView.setScaleY(0.90f);
            popupView.setAlpha(0.80f);
            popupView.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(80L)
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

    private static void applyNothingSurface(View view, boolean night) {
        view.setBackgroundColor(night ? NOTHING_GLASS_DARK : NOTHING_GLASS_LIGHT);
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
            } else if (!isSpacebarKey(label)) {
                applyNothingKeycap(view, context, night);
            } else {
                applyNothingSpacebar(view, context, night);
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

    private static boolean isSpacebarKey(String label) {
        return label.equals("space") || label.contains("spacebar") || label.equals("english");
    }

    private static void applyNothingRedOval(View view, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.OVAL);
        pill.setColor(NOTHING_RED);
        pill.setStroke(Math.max(1, Math.round(density)), Color.argb(48, 255, 255, 255));
        setKeycapDrawable(view, pill, RIPPLE_WHITE_DARK);
        tintChildContent(view, Color.WHITE);
    }

    private static void applyNothingMonochromeOval(View view, Context context, boolean night) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.OVAL);
        pill.setColor(night ? TOOLBAR_PILL_DARK : TOOLBAR_PILL_LIGHT);
        pill.setStroke(Math.max(1, Math.round(density * 0.75f)),
                night ? KEY_STROKE_DARK : KEY_STROKE_LIGHT);
        setKeycapDrawable(view, pill, night ? RIPPLE_WHITE_DARK : RIPPLE_SUBTLE_LIGHT);
        tintChildContent(view, night ? Color.WHITE : NOTHING_BLACK);
    }

    private static void applyNothingRedKeycap(View view, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable keyBg = new GradientDrawable();
        keyBg.setShape(GradientDrawable.RECTANGLE);
        keyBg.setCornerRadius(KEY_CORNER_RADIUS_DP * density);
        keyBg.setColor(NOTHING_RED);
        clearInnerChildBackgrounds(view);
        setKeycapDrawable(view, wrapWithViewInsets(view, keyBg), RIPPLE_WHITE_DARK);
        tintChildContent(view, Color.WHITE);
    }

    private static void applyNothingSpacebar(View view, Context context, boolean night) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable keyBg = new GradientDrawable();
        keyBg.setShape(GradientDrawable.RECTANGLE);
        keyBg.setCornerRadius(KEY_CORNER_RADIUS_DP * density);
        keyBg.setColor(night ? KEY_FILL_DARK : KEY_FILL_LIGHT);
        keyBg.setStroke(Math.max(1, Math.round(density * 0.75f)),
                night ? KEY_STROKE_DARK : KEY_STROKE_LIGHT);
        clearInnerChildBackgrounds(view);
        setKeycapDrawable(view, wrapWithViewInsets(view, keyBg),
                night ? RIPPLE_WHITE_DARK : RIPPLE_SUBTLE_LIGHT);
        tintChildContent(view, night ? Color.WHITE : NOTHING_BLACK);
    }

    private static void applyNothingKeycap(View view, Context context, boolean night) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable keyBg = new GradientDrawable();
        keyBg.setShape(GradientDrawable.RECTANGLE);
        keyBg.setCornerRadius(KEY_CORNER_RADIUS_DP * density);
        keyBg.setColor(night ? KEY_FILL_DARK : KEY_FILL_LIGHT);
        keyBg.setStroke(Math.max(1, Math.round(density * 0.75f)),
                night ? KEY_STROKE_DARK : KEY_STROKE_LIGHT);
        clearInnerChildBackgrounds(view);
        setKeycapDrawable(view, wrapWithViewInsets(view, keyBg),
                night ? RIPPLE_WHITE_DARK : RIPPLE_SUBTLE_LIGHT);
        tintChildContent(view, night ? Color.WHITE : NOTHING_BLACK);
    }

    /**
     * Preserves SoftKeyView's edge padding (used on A, L, Shift, Backspace, Enter/Search)
     * so every keycap pill stays uniform in size instead of stretching to the screen edge.
     */
    private static Drawable wrapWithViewInsets(View view, Drawable content) {
        int padL = view.getPaddingLeft();
        int padT = view.getPaddingTop();
        int padR = view.getPaddingRight();
        int padB = view.getPaddingBottom();
        if (padL == 0 && padT == 0 && padR == 0 && padB == 0) {
            return content;
        }
        return new InsetDrawable(content, padL, padT, padR, padB);
    }

    /**
     * Clears any inner grey pill background inside SoftKeyView (such as on Search/Enter)
     * so our Nothing pill renders cleanly without a double-layered box.
     */
    private static void clearInnerChildBackgrounds(View view) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child != null && child.getBackground() != null) {
                child.setBackground(null);
            }
        }
    }

    private static void setKeycapDrawable(View view, Drawable content, int rippleColor) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            view.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor),
                    content,
                    content));
        } else {
            view.setBackground(content);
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
