// renders bundled type for app widgets, whose views run in the launcher.
package com.harilvfs.npltz;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;

import androidx.core.content.res.ResourcesCompat;

final class WidgetFontBitmap {
    private WidgetFontBitmap() {
    }

    static Bitmap singleLine(
        Context context,
        String text,
        float sizeSp,
        int color
    ) {
        TextPaint paint = paint(context, sizeSp, color);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float inset = dp(context, 2f);
        int width = Math.max(
            1,
            (int) Math.ceil(paint.measureText(text) + inset * 2f)
        );
        int height = Math.max(
            1,
            (int) Math.ceil(metrics.descent - metrics.ascent + inset * 2f)
        );
        Bitmap bitmap = bitmap(context, width, height);
        new Canvas(bitmap).drawText(text, inset, inset - metrics.ascent, paint);
        return bitmap;
    }

    static Bitmap multiline(
        Context context,
        CharSequence text,
        int widthDp,
        float sizeSp,
        int color,
        int maxLines
    ) {
        TextPaint paint = paint(context, sizeSp, color);
        int width = Math.max(1, dp(context, widthDp));
        StaticLayout layout = new StaticLayout(
            text,
            paint,
            width,
            Layout.Alignment.ALIGN_NORMAL,
            1f,
            0f,
            true
        );
        int lines = Math.max(1, Math.min(maxLines, layout.getLineCount()));
        int height = Math.max(1, layout.getLineBottom(lines - 1));
        Bitmap bitmap = bitmap(context, width, height);
        Canvas canvas = new Canvas(bitmap);
        canvas.save();
        canvas.clipRect(0, 0, width, height);
        layout.draw(canvas);
        canvas.restore();
        return bitmap;
    }

    private static TextPaint paint(Context context, float sizeSp, int color) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        Typeface typeface = ResourcesCompat.getFont(
            context,
            R.font.dancing_script_bold
        );
        paint.setTypeface(typeface != null
            ? typeface
            : Typeface.create("cursive", Typeface.BOLD));
        paint.setTextSize(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            sizeSp,
            context.getResources().getDisplayMetrics()
        ));
        paint.setColor(color);
        return paint;
    }

    private static Bitmap bitmap(Context context, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(
            width,
            height,
            Bitmap.Config.ARGB_8888
        );
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        return bitmap;
    }

    private static int dp(Context context, float value) {
        return Math.round(
            value * context.getResources().getDisplayMetrics().density
        );
    }
}
