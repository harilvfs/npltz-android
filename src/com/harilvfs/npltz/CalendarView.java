// draws and handles the month and year calendar.
package com.harilvfs.npltz;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CalendarView extends View {
    public interface Host {

        void onCalendarChanged();

        void onDaySelected(int year, int month, int day);

        boolean hasEvents(int year, int month, int day);
    }

    public static final int MODE_MONTH = 0;
    public static final int MODE_YEAR = 1;

    private final Host host;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics fontMetrics = new Paint.FontMetrics();
    private final Path starPath = new Path();
    private final Path heartPath = new Path();
    private final Path sparklePath = new Path();
    private final Typeface sans;
    private final Typeface sansMedium;
    private final Typeface sansBold;
    private final boolean nepali;

    private final List<DayHit> dayHits = new ArrayList<>();
    private final List<MonthHit> monthHits = new ArrayList<>();

    private final GestureDetector gestures;

    private Theme theme;
    private int mode = MODE_MONTH;
    private static final float CONTENT_SCALE = 1.1f;

    private boolean compact;
    private boolean hideAd;
    private boolean interactive = true;
    private int viewYear = CalendarLogic.BS_EPOCH_YEAR;
    private int viewMonth = 1;
    private int selectedDay = -1;
    private LocalDate todayAd;
    private NepaliDate todayBs;

    // ad day-of-month for the visible bs month, computed once per month
    // instead of allocating a LocalDate for every cell on every draw pass.
    private final int[] adDayCache = new int[32];
    private final int[] adMonthCache = new int[32];
    private int adCacheYear = -1;
    private int adCacheMonth = -1;
    private int adNewYearCacheYear = -1;
    private int adNewYearMonth = -1;
    private int adNewYearDay = -1;

    private float density;
    private float scaledDensity;

    private int pressedDay = -1;
    private float downX;
    private float downY;
    private float touchSlop;
    private boolean flingHandled;
    private boolean horizontalSwipe;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            refreshToday();
            handler.postDelayed(this, 30000L);
        }
    };

    public CalendarView(Context context, Prefs prefs, Host host) {
        super(context);
        this.host = host;
        this.theme = Theme.byKey(prefs.getTheme());
        this.nepali = prefs.isNepali();
        this.hideAd = prefs.hideAdInCalendar();
        this.density = getResources().getDisplayMetrics().density;
        this.scaledDensity = getResources().getDisplayMetrics().scaledDensity;

        sans = Ui.typeface(Ui.NORMAL);
        sansMedium = Ui.typeface(Ui.MEDIUM);
        sansBold = Ui.typeface(Ui.BOLD);
        todayAd = LocalDate.now();
        todayBs = CalendarLogic.adToBs(todayAd);
        if (todayBs != null) {
            viewYear = todayBs.year;
            viewMonth = todayBs.month;
            selectedDay = todayBs.day;
        }

        setPadding(dp(8), dp(6), dp(8), dp(10));
        setClickable(true);
        setFocusable(true);
        touchSlop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        gestures = new GestureDetector(context, new GestureListener());
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
        invalidate();
    }

    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
        setClickable(interactive);
        setFocusable(interactive);
    }

    public void setHideAd(boolean hideAd) {
        if (this.hideAd == hideAd) {
            return;
        }
        this.hideAd = hideAd;
        invalidate();
    }

    public void setCompact(boolean compact) {
        if (this.compact == compact) {
            return;
        }
        this.compact = compact;
        if (compact) {
            setPadding(dp(4), dp(2), dp(4), dp(4));
        } else {
            setPadding(dp(8), dp(6), dp(8), dp(10));
        }
        requestLayout();
        invalidate();
    }

    private float headerHeight() {
        return dp(compact ? 22 : 38);
    }

    private float cellHeight(float width) {
        float textScale = scaledDensity / density;
        if (compact) {
            return dp(30f * textScale);
        }
        float inner = width - getPaddingLeft() - getPaddingRight();
        float cellWidth = inner > 0 ? inner / 7f : dp(44);
        return Math.max(
            dp(44f) * textScale,
            Math.min(dp(58f) * textScale, cellWidth)
        );
    }

    public int getMode() {
        return mode;
    }

    public int getDesiredHeight() {
        int width = getWidth() > 0 ? getWidth() : dp(328);
        return mode == MODE_YEAR ? yearHeight(width) : monthHeight(width);
    }

    public int getViewYear() {
        return viewYear;
    }

    public int getViewMonth() {
        return viewMonth;
    }

    public int getSelectedDay() {
        return selectedDay;
    }

    public NepaliDate getTodayBs() {
        return todayBs;
    }

    // restores the view to a saved position without playing the entry
    // animations. used after an activity recreation (theme, text size,
    // language or rotation).
    public void restoreState(int year, int month, int day, int newMode) {
        if (year >= CalendarLogic.BS_EPOCH_YEAR && year <= CalendarLogic.BS_MAX_YEAR
            && month >= 1 && month <= 12) {
            viewYear = year;
            viewMonth = month;
        }
        mode = newMode == MODE_YEAR ? MODE_YEAR : MODE_MONTH;
        if (day > 0 && CalendarLogic.isValidBsDate(viewYear, viewMonth, day)) {
            selectedDay = day;
        } else {
            selectedDay = selectedForMonth(viewYear, viewMonth);
        }
        requestLayout();
        invalidate();
        notifyChanged();
    }

    public void setMode(int newMode) {
        int next = newMode == MODE_YEAR ? MODE_YEAR : MODE_MONTH;
        if (next == mode) {
            return;
        }
        mode = next;
        if (mode == MODE_MONTH) {
            selectedDay = selectedForMonth(viewYear, viewMonth);
        }
        requestLayout();
        invalidate();
        notifyChanged();
        animateModeIn();
    }

    public void showMonth() {
        setMode(MODE_MONTH);
    }

    public void jumpToToday() {
        jumpToToday(true);
    }

    public void jumpToToday(boolean animate) {
        jumpToToday(animate, false);
    }

    public void jumpToToday(boolean animate, boolean keepMode) {
        if (todayBs != null) {
            viewYear = todayBs.year;
            viewMonth = todayBs.month;
            selectedDay = todayBs.day;
        }
        if (!keepMode) {
            mode = MODE_MONTH;
        }
        requestLayout();
        invalidate();
        notifyChanged();
        if (animate) {
            animateRefreshIn();
        }
    }

    public void goTo(int year, int month, int day) {
        if (year < CalendarLogic.BS_EPOCH_YEAR || year > CalendarLogic.BS_MAX_YEAR) {
            return;
        }
        if (month < 1 || month > 12) {
            return;
        }
        viewYear = year;
        viewMonth = month;
        mode = MODE_MONTH;
        if (day > 0 && CalendarLogic.isValidBsDate(year, month, day)) {
            selectedDay = day;
        } else {
            selectedDay = selectedForMonth(year, month);
        }
        requestLayout();
        invalidate();
        notifyChanged();
        animateRefreshIn();
    }

    public void changeStep(int delta) {
        if (mode == MODE_YEAR) {
            int year = viewYear + delta;
            if (year >= CalendarLogic.BS_EPOCH_YEAR && year <= CalendarLogic.BS_MAX_YEAR) {
                viewYear = year;
                invalidate();
                notifyChanged();
                animateStepIn(delta);
            }
            return;
        }
        int index = viewYear * 12 + (viewMonth - 1) + delta;
        int year = index / 12;
        int month = index % 12 + 1;
        if (year < CalendarLogic.BS_EPOCH_YEAR || year > CalendarLogic.BS_MAX_YEAR) {
            return;
        }
        viewYear = year;
        viewMonth = month;
        selectedDay = selectedForMonth(year, month);
        requestLayout();
        invalidate();
        notifyChanged();
        animateStepIn(delta);
    }

    public void refreshToday() {
        LocalDate now = LocalDate.now();
        if (now.equals(todayAd)) {
            return;
        }
        NepaliDate previous = todayBs;
        todayAd = now;
        todayBs = CalendarLogic.adToBs(now);
        if (previous != null && todayBs != null) {
            if (mode == MODE_MONTH
                && viewYear == previous.year && viewMonth == previous.month) {
                viewYear = todayBs.year;
                viewMonth = todayBs.month;
                selectedDay = todayBs.day;
            } else if (mode == MODE_YEAR && viewYear == previous.year) {
                viewYear = todayBs.year;
            }
        }
        requestLayout();
        invalidate();
        notifyChanged();
        animateRefreshIn();
    }

    private void animateModeIn() {
        animate().cancel();
        setPivotX(getWidth() / 2f);
        setPivotY(getHeight() / 2f);
        setAlpha(0.35f);
        setScaleX(0.95f);
        setScaleY(0.95f);
        animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .withLayer()
            .setDuration(220)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void animateMonthIn(RectF source) {
        animate().cancel();
        int height = getDesiredHeight();
        float maxY = height > 0 ? height : getHeight();
        float pivotX = source != null ? source.centerX() : getWidth() / 2f;
        float pivotY = source != null ? source.centerY() : maxY / 2f;
        setPivotX(Math.max(0f, Math.min(pivotX, getWidth())));
        setPivotY(Math.max(0f, Math.min(pivotY, maxY)));
        setAlpha(0.3f);
        setScaleX(0.92f);
        setScaleY(0.92f);
        animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .withLayer()
            .setDuration(220)
            .setInterpolator(new DecelerateInterpolator())
            .withEndAction(() -> {
                setPivotX(getWidth() / 2f);
                setPivotY(getHeight() / 2f);
            })
            .start();
    }

    private void animateStepIn(int delta) {
        animate().cancel();
        float shift = (getWidth() > 0 ? getWidth() : dp(320)) * 0.045f;
        setTranslationX(delta > 0 ? shift : -shift);
        setAlpha(0.55f);
        animate()
            .translationX(0f)
            .alpha(1f)
            .withLayer()
            .setDuration(170)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void animateRefreshIn() {
        animate().cancel();
        setPivotX(getWidth() / 2f);
        setPivotY(getHeight() / 2f);
        setAlpha(0.6f);
        setScaleX(0.995f);
        setScaleY(0.995f);
        animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .withLayer()
            .setDuration(150)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void notifyChanged() {
        if (host != null) {
            host.onCalendarChanged();
        }
    }

    private int selectedForMonth(int year, int month) {
        if (todayBs != null && todayBs.year == year && todayBs.month == month) {
            return todayBs.day;
        }
        return 1;
    }

    private int adDayOfMonth(int day) {
        if (adCacheYear != viewYear || adCacheMonth != viewMonth) {
            int days = CalendarLogic.daysInMonth(viewYear, viewMonth);
            for (int d = 1; d <= Math.min(days, adDayCache.length - 1); d++) {
                LocalDate ad = CalendarLogic.bsToAd(viewYear, viewMonth, d);
                adDayCache[d] = ad == null ? -1 : ad.getDayOfMonth();
                adMonthCache[d] = ad == null ? -1 : ad.getMonthValue();
            }
            adCacheYear = viewYear;
            adCacheMonth = viewMonth;
        }
        return day >= 1 && day < adDayCache.length ? adDayCache[day] : -1;
    }

    private boolean isAdNewYear(int day) {
        adDayOfMonth(day);
        return day >= 1 && day < adDayCache.length
            && adMonthCache[day] == 1 && adDayCache[day] == 1;
    }

    private void ensureAdNewYear() {
        if (adNewYearCacheYear == viewYear) {
            return;
        }
        adNewYearCacheYear = viewYear;
        adNewYearMonth = -1;
        adNewYearDay = -1;
        // jan 1 of the ad year that ends this bs year.
        NepaliDate bs = CalendarLogic.adToBs(LocalDate.of(viewYear - 56, 1, 1));
        if (bs != null && bs.year == viewYear) {
            adNewYearMonth = bs.month;
            adNewYearDay = bs.day;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.removeCallbacks(ticker);
        handler.postDelayed(ticker, 30000L);
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(ticker);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        handler.removeCallbacks(ticker);
        if (visibility == VISIBLE) {
            handler.postDelayed(ticker, 30000L);
        }
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        density = getResources().getDisplayMetrics().density;
        scaledDensity = getResources().getDisplayMetrics().scaledDensity;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) {
            width = dp(328);
        }
        int height = mode == MODE_YEAR ? yearHeight(width) : monthHeight(width);
        setMeasuredDimension(
            resolveSize(width, widthMeasureSpec),
            resolveSize(height, heightMeasureSpec)
        );
    }

    private int rowsFor(int year, int month) {
        int days = CalendarLogic.daysInMonth(year, month);
        int start = CalendarLogic.monthStartWeekday(year, month);
        if (days <= 0 || start < 0) {
            return 6;
        }
        return Math.max(5, (start + days + 6) / 7);
    }

    private int monthHeight(int width) {
        return getPaddingTop() + getPaddingBottom() + (int) headerHeight()
            + rowsFor(viewYear, viewMonth) * (int) cellHeight(width);
    }

    private int yearHeight(int width) {
        int inner = width - getPaddingLeft() - getPaddingRight();
        int columns = inner >= dp(560) ? 4 : 3;
        int rows = (12 + columns - 1) / columns;
        return getPaddingTop() + getPaddingBottom()
            + rows * dp(108) + (rows - 1) * dp(8);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!interactive) {
            return false;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
            flingHandled = false;
            horizontalSwipe = false;
            updatePressed(downX, downY);
        } else if (action == MotionEvent.ACTION_MOVE) {
            float dx = event.getX() - downX;
            float dy = event.getY() - downY;
            if (!horizontalSwipe
                && Math.abs(dx) > touchSlop
                && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                horizontalSwipe = true;

                // take clear horizontal drags before the scroll view does.
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                clearPressed();
                if (!flingHandled && Math.abs(dx) >= dp(36)) {
                    flingHandled = true;
                    changeStep(dx < 0 ? 1 : -1);
                }
            }
        }
        boolean handled = gestures.onTouchEvent(event);
        if (action == MotionEvent.ACTION_UP) {
            float dx = event.getX() - downX;
            float dy = event.getY() - downY;
            if (!flingHandled
                && Math.abs(dx) > dp(32)
                && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                flingHandled = true;
                changeStep(dx < 0 ? 1 : -1);
                handled = true;
            }
            if (horizontalSwipe) {
                handled = true;
            }
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            clearPressed();
            horizontalSwipe = false;
        }
        return handled || super.onTouchEvent(event);
    }

    private final class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDown(MotionEvent event) {
            return true;
        }

        @Override
        public boolean onSingleTapUp(MotionEvent event) {
            if (horizontalSwipe || flingHandled) {
                return true;
            }
            handleTap(event.getX(), event.getY());
            return true;
        }

        @Override
        public boolean onFling(MotionEvent first, MotionEvent second,
                               float velocityX, float velocityY) {
            if (first == null || second == null || flingHandled) {
                return false;
            }
            float dx = second.getX() - first.getX();
            float dy = second.getY() - first.getY();
            if (Math.abs(dx) > dp(36) && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                flingHandled = true;
                changeStep(dx < 0 ? 1 : -1);
                return true;
            }
            return false;
        }
    }

    private void updatePressed(float x, float y) {
        pressedDay = -1;
        if (mode != MODE_MONTH) {
            return;
        }
        for (DayHit hit : dayHits) {
            if (!hit.adjacent && hit.rect.contains(x, y)) {
                pressedDay = hit.day;
                break;
            }
        }
        if (pressedDay >= 0) {
            invalidate();
        }
    }

    private void clearPressed() {
        if (pressedDay < 0) {
            return;
        }
        pressedDay = -1;
        invalidate();
    }

    private void handleTap(float x, float y) {
        if (mode == MODE_MONTH) {
            for (DayHit hit : dayHits) {
                if (hit.rect.contains(x, y)) {
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (hit.adjacent) {
                        goTo(hit.year, hit.month, hit.day);
                        if (host != null) {
                            host.onDaySelected(hit.year, hit.month, hit.day);
                        }
                        return;
                    }
                    selectedDay = hit.day;
                    invalidate();
                    notifyChanged();
                    if (host != null) {
                        host.onDaySelected(viewYear, viewMonth, hit.day);
                    }
                    return;
                }
            }
        } else {
            for (MonthHit hit : monthHits) {
                if (hit.rect.contains(x, y)) {
                    RectF source = new RectF(hit.rect);
                    viewMonth = hit.month;
                    mode = MODE_MONTH;
                    selectedDay = selectedForMonth(viewYear, viewMonth);
                    requestLayout();
                    invalidate();
                    notifyChanged();
                    animateMonthIn(source);
                    return;
                }
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        if (mode == MODE_YEAR) {
            drawYear(canvas);
        } else {
            drawMonth(canvas);
        }
    }

    private void drawMonth(Canvas canvas) {
        int days = CalendarLogic.daysInMonth(viewYear, viewMonth);
        int start = CalendarLogic.monthStartWeekday(viewYear, viewMonth);
        if (days <= 0 || start < 0) {
            return;
        }

        int innerLeft = getPaddingLeft();
        int innerRight = getWidth() - getPaddingRight();
        int gridTop = getPaddingTop() + (int) headerHeight();
        float cellWidth = (innerRight - innerLeft) / 7f;
        float cellHeight = cellHeight(getWidth());
        int rows = rowsFor(viewYear, viewMonth);

        drawWeekdays(canvas, innerLeft, getPaddingTop(), innerRight - innerLeft);
        drawGridLines(canvas, innerLeft, gridTop, innerRight - innerLeft,
            cellHeight, rows);

        int prevMonth = viewMonth - 1;
        int prevYear = viewYear;
        if (prevMonth < 1) {
            prevMonth = 12;
            prevYear--;
        }
        int prevDays = prevYear >= CalendarLogic.BS_EPOCH_YEAR
            ? CalendarLogic.daysInMonth(prevYear, prevMonth)
            : 0;
        int nextMonth = viewMonth + 1;
        int nextYear = viewYear;
        if (nextMonth > 12) {
            nextMonth = 1;
            nextYear++;
        }

        int count = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 7; col++) {
                int day = row * 7 + col - start + 1;
                int cellYear = viewYear;
                int cellMonth = viewMonth;
                int cellDay = day;
                boolean adjacent = false;
                if (day < 1) {
                    if (prevDays <= 0) {
                        continue;
                    }
                    cellYear = prevYear;
                    cellMonth = prevMonth;
                    cellDay = prevDays + day;
                    adjacent = true;
                } else if (day > days) {
                    if (nextYear > CalendarLogic.BS_MAX_YEAR) {
                        continue;
                    }
                    cellYear = nextYear;
                    cellMonth = nextMonth;
                    cellDay = day - days;
                    adjacent = true;
                }
                if (cellDay < 1) {
                    continue;
                }

                float cellLeft = innerLeft + col * cellWidth;
                float cellTop = gridTop + row * cellHeight;
                DayHit hit = obtainDayHit(count++);
                hit.year = cellYear;
                hit.month = cellMonth;
                hit.day = cellDay;
                hit.adjacent = adjacent;
                hit.rect.set(cellLeft, cellTop, cellLeft + cellWidth, cellTop + cellHeight);

                if (adjacent) {
                    drawAdjacentDay(canvas, hit.rect, cellDay, cellYear, cellMonth);
                    continue;
                }

                boolean isToday = todayBs != null
                    && todayBs.year == viewYear
                    && todayBs.month == viewMonth
                    && todayBs.day == day;
                boolean isSelected = selectedDay == day;

                drawDay(canvas, hit.rect, day, col, isToday, isSelected);
            }
        }
        trimHits(dayHits, count);
    }

    private DayHit obtainDayHit(int index) {
        DayHit hit;
        if (index < dayHits.size()) {
            hit = dayHits.get(index);
        } else {
            hit = new DayHit();
            dayHits.add(hit);
        }
        return hit;
    }

    private MonthHit obtainMonthHit(int index) {
        MonthHit hit;
        if (index < monthHits.size()) {
            hit = monthHits.get(index);
        } else {
            hit = new MonthHit();
            monthHits.add(hit);
        }
        return hit;
    }

    private static void trimHits(List<?> hits, int count) {
        while (hits.size() > count) {
            hits.remove(hits.size() - 1);
        }
    }

    private void drawDay(Canvas canvas, RectF rect, int day, int column, boolean isToday,
                         boolean isSelected) {
        float textScale = scaledDensity / density;
        float centerX = rect.centerX();
        float size = Math.min(rect.width(), rect.height());
        float radius = compact
            ? dp(11.5f) * textScale
            : Math.min(dp(23), size * 0.46f);
        float radiusDp = radius / density;
        float scale = radiusDp / 23f;
        float circleY = compact
            ? rect.centerY() - dp(2f) * textScale
            : hideAd ? rect.centerY() : rect.centerY() - dp(4f) * textScale;
        float adY = rect.centerY() + dp(11f) * textScale;
        float tileBase = compact ? sp(36f) : sp(36f * CONTENT_SCALE);
        float tileWidth = Math.min(tileBase, rect.width() - dp(2));
        float tileHeight = Math.min(tileBase, rect.height() - dp(2));
        float tileLeft = centerX - tileWidth / 2f;
        float tileTop = rect.centerY() - tileHeight / 2f;
        float tileRight = centerX + tileWidth / 2f;
        float tileBottom = rect.centerY() + tileHeight / 2f;
        float tileCorner = Math.min(tileWidth, tileHeight) / 3f;
        float tileScale = Math.min(tileWidth, tileHeight) / dp(36f);

        boolean newYear = CalendarLogic.isNewYear(viewMonth, day);
        boolean adNewYear = isAdNewYear(day);
        boolean birthday = CalendarLogic.isBirthday(viewMonth, day);
        boolean special = newYear || adNewYear || birthday;
        int accent = newYear
            ? theme.warning
            : adNewYear ? theme.secondary : theme.error;

        if (isToday) {
            fillDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                tileBottom, tileCorner, theme.primary);
            if (pressedDay == day) {
                fillDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                    tileBottom, tileCorner, Theme.soft(theme.onPrimary, 0x24));
            }
        } else if (isSelected) {
            strokeDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                tileBottom, tileCorner, theme.primary, 1.2f);
            if (pressedDay == day) {
                fillDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                    tileBottom, tileCorner, Theme.soft(theme.primary, 0x1F));
            }
        } else if (special) {
            fillDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                tileBottom, tileCorner, Theme.soft(accent, 0x12));
            strokeDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                tileBottom, tileCorner, Theme.soft(accent, 0x8A), 1.2f);
        } else if (pressedDay == day) {
            fillDayShape(canvas, centerX, circleY, radius, tileLeft, tileTop, tileRight,
                tileBottom, tileCorner, Theme.soft(theme.primary, 0x1F));
        }

        if (special && (isToday || isSelected)) {
            if (compact) {
                strokeCircle(canvas, centerX, circleY, radius + dp(2f) * textScale,
                    Theme.soft(accent, 0xB0), 1.2f);
            } else {
                strokeRoundRect(canvas, tileLeft, tileTop, tileRight, tileBottom,
                    tileCorner, Theme.soft(accent, 0xB0), 1.4f);
            }
        }

        int dayColor;
        if (isToday) {
            dayColor = theme.onPrimary;
        } else if (isSelected) {
            dayColor = theme.primary;
        } else if (special) {
            dayColor = accent;
        } else if (column == 6) {
            dayColor = theme.error;
        } else if (column == 0) {
            dayColor = theme.yellow;
        } else {
            dayColor = theme.onSurface;
        }

        int adDay = compact ? -1 : adDayOfMonth(day);
        int adColor;
        if (isToday) {
            adColor = Theme.soft(theme.onPrimary, 0xD0);
        } else if (isSelected) {
            adColor = theme.primary;
        } else if (column == 6) {
            adColor = Theme.soft(theme.error, 0xB0);
        } else if (column == 0) {
            adColor = Theme.soft(theme.yellow, 0xB0);
        } else {
            adColor = theme.onSurfaceVariant;
        }

        float daySize = compact ? 15.5f
            : Math.max(16f, Math.min(20f, rect.width() / density * 0.44f))
                * CONTENT_SCALE;
        String dayLabel = CalendarLogic.number(day, nepali);
        drawText(canvas, dayLabel, centerX, circleY, daySize,
            dayColor, isSelected || isToday || special ? sansBold : sansMedium,
            Paint.Align.CENTER);

        if (!hideAd && adDay > 0 && !compact) {
            float adSize = Math.max(9.5f, 10.5f * scale) * CONTENT_SCALE;
            String adLabel = CalendarLogic.number(adDay, nepali);
            drawText(canvas, adLabel, centerX, adY, adSize, adColor, sans,
                Paint.Align.CENTER);
        }

        boolean hasEvent = host != null && host.hasEvents(viewYear, viewMonth, day);
        if (hasEvent) {
            float dotRadius = compact
                ? dp(1.8f) * textScale
                : dp(2.4f * scale * tileScale);
            float dotX;
            float dotY;
            if (compact) {
                float offset = radius + dp(3f) * textScale;
                dotX = centerX + offset * 0.7071f;
                dotY = Math.max(dp(3f), circleY - offset * 0.7071f);
            } else {
                dotX = tileRight - dp(5f * scale * tileScale);
                dotY = tileTop + dp(5f * scale * tileScale);
            }
            fillCircle(canvas, dotX, dotY, dotRadius,
                isToday ? theme.onPrimary : theme.warning);
        }

        if (special && !compact) {
            float markScale = scale * tileScale;
            float markX = tileLeft + dp(3f * markScale);
            float markY = tileTop + dp(3f * markScale);
            if (newYear) {
                drawStar(canvas, markX, markY, dp(4.2f * markScale), accent);
            } else if (adNewYear) {
                drawSparkle(canvas, markX, markY, dp(4.0f * markScale), accent);
            } else {
                drawHeart(canvas, markX, markY, dp(3.2f * markScale), accent);
            }
        }
    }

    private void drawWeekdays(Canvas canvas, float left, float top, float width) {
        float cellWidth = width / 7f;
        for (int i = 0; i < 7; i++) {
            int color = i == 6
                ? theme.error
                : i == 0 ? theme.yellow : theme.onSurfaceVariant;
            String label = CalendarLogic.weekdayShort(i, nepali);
            float size = compact ? 10.5f : 12f * CONTENT_SCALE;
            paint.setLetterSpacing(nepali ? 0f : 0.08f);
            drawText(canvas, label, left + (i + 0.5f) * cellWidth,
                top + dp(compact ? 13 : 24), size, color, sansMedium, Paint.Align.CENTER);
        }
        paint.setLetterSpacing(0f);
    }

    private void drawGridLines(Canvas canvas, float left, float top, float width,
                               float cellHeight, int rows) {
        float right = left + width;
        float bottom = top + rows * cellHeight;
        float cellWidth = width / 7f;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, density * 0.75f));
        paint.setColor(theme.outlineVariant);

        for (int row = 1; row < rows; row++) {
            float y = top + row * cellHeight;
            canvas.drawLine(left, y, right, y, paint);
        }
        for (int col = 1; col < 7; col++) {
            float x = left + col * cellWidth;
            canvas.drawLine(x, top, x, bottom, paint);
        }

        paint.setColor(Theme.soft(theme.outline, 0xB0));
        canvas.drawLine(left, top, right, top, paint);
    }

    private void drawMiniGridLines(Canvas canvas, float left, float top,
                                   float cellWidth, float cellHeight, int rows,
                                   int color) {
        float right = left + cellWidth * 7f;
        float bottom = top + cellHeight * rows;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, density * 0.5f));
        paint.setColor(color);

        for (int row = 1; row < rows; row++) {
            float y = top + row * cellHeight;
            canvas.drawLine(left, y, right, y, paint);
        }
        for (int col = 1; col < 7; col++) {
            float x = left + col * cellWidth;
            canvas.drawLine(x, top, x, bottom, paint);
        }
    }

    private void drawYear(Canvas canvas) {
        ensureAdNewYear();
        int innerLeft = getPaddingLeft();
        int innerRight = getWidth() - getPaddingRight();
        int innerTop = getPaddingTop();
        int inner = innerRight - innerLeft;
        int columns = inner >= dp(560) ? 4 : 3;
        int rows = (12 + columns - 1) / columns;
        float gap = dp(8);
        float cardWidth = (inner - gap * (columns - 1)) / columns;
        float cardHeight = dp(108);

        for (int month = 1; month <= 12; month++) {
            int index = month - 1;
            int row = index / columns;
            int column = index % columns;
            float left = innerLeft + column * (cardWidth + gap);
            float top = innerTop + row * (cardHeight + gap);
            MonthHit hit = obtainMonthHit(month - 1);
            hit.month = month;
            RectF card = hit.rect;
            card.set(left, top, left + cardWidth, top + cardHeight);

            boolean current = month == viewMonth;
            int nameColor = current ? theme.primary : theme.onSurfaceVariant;
            String monthLabel = CalendarLogic.monthName(month, nepali);
            drawText(canvas, monthLabel, card.centerX(),
                top + dp(16), 13.5f, nameColor,
                current ? sansBold : sansMedium, Paint.Align.CENTER);

            float gridLeft = left + dp(4);
            float cellWidth = (cardWidth - dp(8)) / 7f;
            for (int i = 0; i < 7; i++) {
                int weekdayColor = i == 6
                    ? theme.error
                    : i == 0 ? theme.yellow : theme.onSurfaceVariant;
                String label = CalendarLogic.weekdayShort(i, nepali);
                if (!label.isEmpty()) {
                    label = label.substring(0, 1);
                }
                drawText(canvas, label, gridLeft + (i + 0.5f) * cellWidth,
                    top + dp(29), 6.5f, weekdayColor, sansMedium, Paint.Align.CENTER);
            }

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density * 0.75f));
            paint.setColor(Theme.soft(theme.outline, 0x90));
            float headerY = top + dp(34);
            canvas.drawLine(left + dp(4), headerY,
                left + cardWidth - dp(4), headerY, paint);

            int start = CalendarLogic.monthStartWeekday(viewYear, month);
            int days = CalendarLogic.daysInMonth(viewYear, month);
            if (start < 0 || days <= 0) {
                continue;
            }

            int prevMonth = month - 1;
            int prevYear = viewYear;
            if (prevMonth < 1) {
                prevMonth = 12;
                prevYear--;
            }
            int prevDays = prevYear >= CalendarLogic.BS_EPOCH_YEAR
                ? CalendarLogic.daysInMonth(prevYear, prevMonth)
                : 0;
            int nextMonth = month + 1;
            int nextYear = viewYear;
            if (nextMonth > 12) {
                nextMonth = 1;
                nextYear++;
            }

            int miniRows = (start + days + 6) / 7;
            float gridTop = top + dp(34);
            float cellHeight = (cardHeight - dp(36)) / miniRows;
            float daySize = Math.min(10.5f, Math.max(6.5f,
                cellHeight / density * 0.62f));
            int cells = miniRows * 7;
            int gridColor = Theme.soft(theme.outlineVariant, 0xD0);
            drawMiniGridLines(canvas, gridLeft, gridTop, cellWidth, cellHeight,
                miniRows, gridColor);

            for (int cell = 0; cell < cells; cell++) {
                int day = cell - start + 1;
                int cellDay = day;
                boolean adjacent = false;
                if (day < 1) {
                    if (prevDays <= 0) {
                        continue;
                    }
                    cellDay = prevDays + day;
                    adjacent = true;
                } else if (day > days) {
                    if (nextYear > CalendarLogic.BS_MAX_YEAR) {
                        continue;
                    }
                    cellDay = day - days;
                    adjacent = true;
                }

                int cellRow = cell / 7;
                int cellColumn = cell % 7;
                float x = gridLeft + (cellColumn + 0.5f) * cellWidth;
                float y = gridTop + (cellRow + 0.5f) * cellHeight;

                if (adjacent) {
                    int muted = Theme.soft(theme.onSurfaceVariant, 0x70);
                    drawText(canvas, CalendarLogic.number(cellDay, nepali),
                        x, y, daySize, muted, sans, Paint.Align.CENTER);
                    continue;
                }

                boolean today = todayBs != null
                    && todayBs.year == viewYear
                    && todayBs.month == month
                    && todayBs.day == day;
                boolean newYear = CalendarLogic.isNewYear(month, day);
                boolean adNewYear = month == adNewYearMonth && day == adNewYearDay;
                boolean birthday = CalendarLogic.isBirthday(month, day);
                boolean special = newYear || adNewYear || birthday;
                int accent = newYear
                    ? theme.warning
                    : adNewYear ? theme.secondary : theme.error;
                float markerRadius = Math.min(cellWidth, cellHeight) * 0.42f;
                if (special && !today) {
                    fillCircle(canvas, x, y, markerRadius,
                        Theme.soft(accent, 0x30));
                }
                int color;
                if (today) {
                    color = theme.primary;
                } else if (special) {
                    color = accent;
                } else if (cellColumn == 6) {
                    color = theme.error;
                } else if (cellColumn == 0) {
                    color = theme.yellow;
                } else {
                    color = current ? theme.onSurface : theme.onSurfaceVariant;
                }
                if (today) {
                    strokeCircle(canvas, x, y, markerRadius, color, 1.0f);
                }
                drawText(canvas, CalendarLogic.number(day, nepali), x, y, daySize,
                    color, today ? sansBold : sans, Paint.Align.CENTER);
            }

        }
        trimHits(monthHits, 12);
    }

    private void drawAdjacentDay(Canvas canvas, RectF rect, int day, int year, int month) {
        float textScale = scaledDensity / density;
        float centerX = rect.centerX();
        float size = Math.min(rect.width(), rect.height());
        float radius = compact
            ? dp(11.5f) * textScale
            : Math.min(dp(23), size * 0.46f);
        float radiusDp = radius / density;
        float scale = radiusDp / 23f;
        float circleY = compact
            ? rect.centerY() - dp(2f) * textScale
            : hideAd ? rect.centerY() : rect.centerY() - dp(4f) * textScale;
        float daySize = compact ? 15.5f
            : Math.max(16f, Math.min(20f, rect.width() / density * 0.44f))
                * CONTENT_SCALE;
        int color = Theme.soft(theme.onSurfaceVariant, compact ? 0x70 : 0x88);
        drawText(canvas, CalendarLogic.number(day, nepali), centerX, circleY, daySize,
            color, sansMedium, Paint.Align.CENTER);
        if (compact || hideAd) {
            return;
        }
        LocalDate ad = CalendarLogic.bsToAd(year, month, day);
        if (ad == null) {
            return;
        }
        drawText(canvas, CalendarLogic.number(ad.getDayOfMonth(), nepali),
            centerX, rect.centerY() + dp(11f) * textScale,
            Math.max(9.5f, 10.5f * scale) * CONTENT_SCALE,
            Theme.soft(theme.onSurfaceVariant, 0x60), sans, Paint.Align.CENTER);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private float sp(float value) {
        return value * scaledDensity;
    }

    private void drawText(Canvas canvas, String text, float x, float centerY, float sizeSp,
                          int color, Typeface typeface, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(typeface);
        paint.setTextSize(sizeSp * scaledDensity);
        paint.setColor(color);
        paint.setTextAlign(align);
        paint.getFontMetrics(fontMetrics);
        float baseline = centerY - (fontMetrics.ascent + fontMetrics.descent) / 2f;
        canvas.drawText(text, x, baseline, paint);
    }

    private void fillCircle(Canvas canvas, float cx, float cy, float radius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawCircle(cx, cy, radius, paint);
    }

    private void strokeCircle(Canvas canvas, float cx, float cy, float radius, int color,
                              float widthDp) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(widthDp));
        paint.setColor(color);
        canvas.drawCircle(cx, cy, radius - dp(widthDp) / 2f, paint);
    }

    private void fillRoundRect(Canvas canvas, float left, float top, float right, float bottom,
                               float corner, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRoundRect(left, top, right, bottom, corner, corner, paint);
    }

    private void strokeRoundRect(Canvas canvas, float left, float top, float right, float bottom,
                                 float corner, int color, float widthDp) {
        float inset = dp(widthDp) / 2f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(widthDp));
        paint.setColor(color);
        canvas.drawRoundRect(left + inset, top + inset, right - inset, bottom - inset,
            corner, corner, paint);
    }

    private void fillDayShape(Canvas canvas, float cx, float cy, float radius,
                              float left, float top, float right, float bottom,
                              float corner, int color) {
        if (compact) {
            fillCircle(canvas, cx, cy, radius, color);
        } else {
            fillRoundRect(canvas, left, top, right, bottom, corner, color);
        }
    }

    private void strokeDayShape(Canvas canvas, float cx, float cy, float radius,
                                float left, float top, float right, float bottom,
                                float corner, int color, float widthDp) {
        if (compact) {
            strokeCircle(canvas, cx, cy, radius, color, widthDp);
        } else {
            strokeRoundRect(canvas, left, top, right, bottom, corner, color, widthDp);
        }
    }

    private void drawStar(Canvas canvas, float cx, float cy, float outerRadius, int color) {
        starPath.reset();
        float innerRadius = outerRadius * 0.46f;
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            float r = (i % 2 == 0) ? outerRadius : innerRadius;
            float x = cx + (float) Math.cos(angle) * r;
            float y = cy + (float) Math.sin(angle) * r;
            if (i == 0) {
                starPath.moveTo(x, y);
            } else {
                starPath.lineTo(x, y);
            }
        }
        starPath.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawPath(starPath, paint);
    }

    private void drawHeart(Canvas canvas, float cx, float cy, float size, int color) {
        heartPath.reset();
        heartPath.moveTo(cx, cy + size);
        heartPath.cubicTo(
            cx - size * 1.8f, cy - size * 0.4f,
            cx - size * 0.9f, cy - size * 1.4f,
            cx, cy - size * 0.55f
        );
        heartPath.cubicTo(
            cx + size * 0.9f, cy - size * 1.4f,
            cx + size * 1.8f, cy - size * 0.4f,
            cx, cy + size
        );
        heartPath.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawPath(heartPath, paint);
    }

    private void drawSparkle(Canvas canvas, float cx, float cy, float size, int color) {
        sparklePath.reset();
        float x = cx - size * 0.9f;
        float y = cy + size * 0.25f;
        sparklePath.moveTo(x, y - size);
        sparklePath.quadTo(x, y, x + size, y);
        sparklePath.quadTo(x, y, x, y + size);
        sparklePath.quadTo(x, y, x - size, y);
        sparklePath.quadTo(x, y, x, y - size);
        float sx = cx + size * 1.1f;
        float sy = cy - size * 0.85f;
        float s = size * 0.32f;
        sparklePath.moveTo(sx, sy - s);
        sparklePath.quadTo(sx, sy, sx + s, sy);
        sparklePath.quadTo(sx, sy, sx, sy + s);
        sparklePath.quadTo(sx, sy, sx - s, sy);
        sparklePath.quadTo(sx, sy, sx, sy - s);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawPath(sparklePath, paint);
    }

    private static final class DayHit {
        int year;
        int month;
        int day;
        boolean adjacent;
        final RectF rect = new RectF();
    }

    private static final class MonthHit {
        int month;
        final RectF rect = new RectF();
    }
}
