// sliding month/year switch.
package com.harilvfs.npltz;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;

public final class ModeSwitchView extends View {
    public interface Listener {
        void onModeChange(boolean yearMode);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics metrics = new Paint.FontMetrics();
    private final RectF rect = new RectF();
    private final Typeface typeface;
    private final String monthLabel;
    private final String yearLabel;
    private final float density;
    private float textSize;
    private final float touchSlop;

    private Listener listener;
    private ValueAnimator animator;
    private boolean yearMode;
    private float progress;
    private float downX;
    private float downY;
    private float downProgress;
    private boolean dragging;
    private boolean touchSelecting;

    public ModeSwitchView(Context context) {
        this(context, null);
    }

    public ModeSwitchView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ModeSwitchView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = getResources().getDisplayMetrics().density;
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            14f,
            getResources().getDisplayMetrics()
        );
        typeface = Ui.typeface(Ui.MEDIUM);
        monthLabel = context.getString(R.string.month);
        yearLabel = context.getString(R.string.year);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setClickable(true);
        setFocusable(true);
        updateContentDescription();
    }

    public void setTextSizeSp(float sizeSp) {
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            sizeSp,
            getResources().getDisplayMetrics()
        );
        invalidate();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public boolean isYearMode() {
        return yearMode;
    }

    public void setYearMode(boolean year) {
        if (year == yearMode) {
            return;
        }
        yearMode = year;
        updateContentDescription();
        if (getWidth() <= 0 || !isLaidOut()) {
            cancelAnimator();
            progress = year ? 1f : 0f;
            invalidate();
            return;
        }
        animateTo(year ? 1f : 0f);
    }

    private void select(boolean year, boolean fromUser) {
        boolean changed = year != yearMode;
        yearMode = year;
        updateContentDescription();
        if (changed && fromUser) {
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        if (getWidth() <= 0 || !isLaidOut()) {
            cancelAnimator();
            progress = year ? 1f : 0f;
            invalidate();
        } else {
            animateTo(year ? 1f : 0f);
        }
        if (changed && listener != null) {
            listener.onModeChange(year);
        }
    }

    private void animateTo(float target) {
        cancelAnimator();
        if (progress == target) {
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(180L);
        animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    private void cancelAnimator() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    private void updateContentDescription() {
        setContentDescription(
            monthLabel + " / " + yearLabel + ", "
                + (yearMode ? yearLabel : monthLabel)
        );
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimator();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) {
            return;
        }
        float inset = 2f * density;
        float trackRadius = height / 2f;
        int trackColor = Ui.color(
            this,
            com.google.android.material.R.attr.colorSurfaceContainerHighest
        );
        int thumbColor = Ui.color(
            this,
            com.google.android.material.R.attr.colorSecondaryContainer
        );
        int activeText = Ui.color(
            this,
            com.google.android.material.R.attr.colorOnSecondaryContainer
        );
        int inactiveText = Ui.color(
            this,
            com.google.android.material.R.attr.colorOnSurfaceVariant
        );

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(trackColor);
        rect.set(0f, 0f, width, height);
        canvas.drawRoundRect(rect, trackRadius, trackRadius, paint);

        float side = (width - inset * 2f) / 2f;
        float left = inset + progress * side;
        rect.set(left, inset, left + side, height - inset);
        float thumbRadius = rect.height() / 2f;
        paint.setColor(thumbColor);
        canvas.drawRoundRect(rect, thumbRadius, thumbRadius, paint);

        if (isPressed()) {
            int overlay = Ui.color(
                this,
                com.google.android.material.R.attr.colorOnSurface
            );
            paint.setColor(Theme.soft(overlay, 0x1F));
            rect.set(0f, 0f, width, height);
            canvas.drawRoundRect(rect, trackRadius, trackRadius, paint);
        }

        float leftCenter = inset + side / 2f;
        float rightCenter = width - leftCenter;
        paint.setTextSize(textSize);
        paint.setTypeface(typeface);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.getFontMetrics(metrics);
        float baseline = height / 2f - (metrics.ascent + metrics.descent) / 2f;

        paint.setColor(Theme.blend(inactiveText, activeText, 1f - progress));
        canvas.drawText(monthLabel, leftCenter, baseline, paint);
        paint.setColor(Theme.blend(inactiveText, activeText, progress));
        canvas.drawText(yearLabel, rightCenter, baseline, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelAnimator();
                downX = event.getX();
                downY = event.getY();
                downProgress = progress;
                dragging = false;
                setPressed(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - downX;
                float dy = event.getY() - downY;
                if (!dragging
                    && Math.abs(dx) > touchSlop
                    && Math.abs(dx) > Math.abs(dy)) {
                    dragging = true;
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                }
                if (dragging) {
                    float side = Math.max(1f, (getWidth() - 4f * density) / 2f);
                    progress = Math.max(0f, Math.min(1f, downProgress + dx / side));
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                setPressed(false);
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                boolean target = dragging
                    ? progress >= 0.5f
                    : event.getX() >= getWidth() / 2f;
                dragging = false;
                touchSelecting = true;
                performClick();
                touchSelecting = false;
                select(target, true);
                return true;
            case MotionEvent.ACTION_CANCEL:
                setPressed(false);
                dragging = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                animateTo(yearMode ? 1f : 0f);
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        if (!touchSelecting) {
            select(!yearMode, true);
        }
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            select(false, true);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            select(true, true);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Switch");
        info.setCheckable(true);
        info.setChecked(yearMode);
    }
}
