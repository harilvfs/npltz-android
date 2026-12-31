// small type helpers. Layout, colour and motion belong to Material 3.
package com.harilvfs.npltz;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.color.MaterialColors;

public final class Ui {
    public static final int NORMAL = 0;
    public static final int MEDIUM = 1;
    public static final int BOLD = 2;

    private static Typeface interNormal;
    private static Typeface interMedium;
    private static Typeface interBold;
    private static Typeface brand;

    private Ui() {
    }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static int color(View view, int attr) {
        return MaterialColors.getColor(view, attr);
    }

    public static void initFonts(Context context) {
        ensureInter(context);
    }

    private static void ensureInter(Context context) {
        if (interNormal != null || context == null) {
            return;
        }
        try {
            interNormal = ResourcesCompat.getFont(context, R.font.inter_regular);
            interMedium = ResourcesCompat.getFont(context, R.font.inter_medium);
            interBold = ResourcesCompat.getFont(context, R.font.inter_bold);
            brand = ResourcesCompat.getFont(
                context,
                R.font.dancing_script_bold
            );
        } catch (RuntimeException ignored) {
            interNormal = systemTypeface(NORMAL);
            interMedium = systemTypeface(MEDIUM);
            interBold = systemTypeface(BOLD);
            brand = Typeface.create("cursive", Typeface.BOLD);
        }
    }

    public static Typeface brandTypeface() {
        return brand != null ? brand : Typeface.create("cursive", Typeface.BOLD);
    }

    public static Typeface typeface(int weight) {
        Typeface typeface = weight == BOLD
            ? interBold
            : weight == MEDIUM ? interMedium : interNormal;
        return typeface != null ? typeface : systemTypeface(weight);
    }

    private static Typeface systemTypeface(int weight) {
        if (weight == MEDIUM) {
            return Typeface.create("sans-serif-medium", Typeface.NORMAL);
        }
        if (weight == BOLD) {
            return Typeface.create("sans-serif", Typeface.BOLD);
        }
        return Typeface.create("sans-serif", Typeface.NORMAL);
    }

    public static float sp(Context context, float value) {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            value,
            context.getResources().getDisplayMetrics()
        );
    }

    // keep every text view on the bundled inter faces.
    public static void applyTypography(View view) {
        if (view == null) {
            return;
        }
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            if ("brand".equals(text.getTag())) {
                text.setTypeface(brandTypeface());
                return;
            }
            text.setTypeface(typeface(weightOf(text.getTypeface())));
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyTypography(group.getChildAt(i));
            }
        }
    }

    private static int weightOf(Typeface current) {
        if (current == null) {
            return NORMAL;
        }
        if (current.isBold()
            || current.equals(interBold)
            || current.equals(systemTypeface(BOLD))) {
            return BOLD;
        }
        if (current.equals(interMedium)
            || current.equals(systemTypeface(MEDIUM))) {
            return MEDIUM;
        }
        return NORMAL;
    }

    public static boolean isLightTheme(Context context) {
        return (context.getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_NO;
    }
}
