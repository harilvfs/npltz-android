// main screen, sheets, settings and app wiring.
package com.harilvfs.npltz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.Manifest;
import android.app.AppOpsManager;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.lang.reflect.Method;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity implements CalendarView.Host {
    private static final int REQUEST_NOTIFICATIONS = 2081;
    private static final String TUI_REPO_URL = "https://github.com/harilvfs/npltz";
    private static final String ANDROID_REPO_URL = "https://github.com/harilvfs/npltz-android";
    private static final String DEV_GITHUB_URL = "https://github.com/harilvfs";
    private static final String DEV_ISSUES_URL = "https://github.com/harilvfs/npltz-android/issues";
    private static final String DEV_WEBSITE_URL = "https://chalisehari.com.np";
    private static final String DEV_X_URL = "https://x.com/harilvfs";
    private static final String DEV_BLUESKY_URL = "https://bsky.app/profile/chalisehari.com.np";
    private static final String DEV_EMAIL_URL = "mailto:harilvfs@chalisehari.com.np";

    private static final String KEY_YEAR = "calendar_year";
    private static final String KEY_MONTH = "calendar_month";
    private static final String KEY_DAY = "calendar_day";
    private static final String KEY_MODE = "calendar_mode";
    private static final String KEY_SETTINGS = "settings_open";
    private static final String KEY_HIDE_AD = "hide_ad_open";
    private static final String KEY_BACKUP = "backup_open";
    private static final String KEY_ABOUT = "about_open";
    private static final String KEY_CHANGELOG = "changelog_open";
    private static final String KEY_INTRO = "intro_open";
    private static final String KEY_INTRO_PAGE = "intro_page";
    private static final String KEY_INTRO_REPLAY = "intro_replay";
    private static final int INTRO_PAGE_COUNT = 4;
    private static final int[] INTRO_TITLES = {
        R.string.intro_page_1_title,
        R.string.intro_page_2_title,
        R.string.intro_page_3_title,
        R.string.intro_page_4_title,
    };
    private static final int[] INTRO_BODIES = {
        R.string.intro_page_1_body,
        R.string.intro_page_2_body,
        R.string.intro_page_3_body,
        R.string.intro_page_4_body,
    };
    private static final String UPDATE_PREFS = "update_state";
    private static final String KEY_DOWNLOAD_ID = "download_id";
    private static final String KEY_DOWNLOAD_TAG = "download_tag";
    private static final String KEY_DOWNLOADED_TAG = "downloaded_tag";
    private static final String STATE_UPDATE_PENDING_TAG = "update_pending_tag";
    private static final String STATE_UPDATE_AWAITING_PERMISSION = "update_awaiting_permission";
    private static final long NO_DOWNLOAD = -1L;
    private static final long PAGE_ENTER_DURATION = 300L;
    private static final long PAGE_EXIT_DURATION = 260L;
    private static final PathInterpolator PAGE_ENTER_INTERPOLATOR =
        new PathInterpolator(0.2f, 0f, 0f, 1f);
    private static final PathInterpolator PAGE_EXIT_INTERPOLATOR =
        new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    private Prefs prefs;
    private Theme theme;
    private boolean nepali;

    private View rootView;
    private AppBarLayout appBar;
    private View homeBar;
    private MaterialToolbar toolbar;
    private LinearLayout searchBar;
    private EditText searchInput;
    private MaterialButton searchBack;
    private MaterialButton searchClear;
    private MaterialButton searchSubmit;
    private boolean searchOpen;
    private View settingsBar;
    private LinearLayout settingsSearchBar;
    private EditText settingsSearchInput;
    private MaterialButton settingsSearchBack;
    private MaterialButton settingsSearchClear;
    private TextView settingsEmpty;
    private View settingsStarNote;
    private boolean settingsSearchOpen;
    private boolean settingsAutostartAvailable;
    private androidx.core.widget.NestedScrollView homeScroll;
    private LinearLayout homeContent;
    private MaterialButton previousMonth;
    private MaterialButton nextMonth;
    private TextView headlineView;
    private TextView rangeView;
    private MaterialButtonToggleGroup modeGroup;
    private MaterialButton monthTab;
    private MaterialButton yearTab;
    private View modeIndicator;
    private FrameLayout calendarHost;
    private MaterialCardView calendarCard;
    private MaterialCardView todayCard;
    private TextView todayDate;
    private TextView todayMeta;
    private TextView todayStatus;
    private NepalClockView clockView;
    private LinearLayout monthStats;
    private TextView statDaysValue;
    private TextView statDaysLabel;
    private TextView statWeekValue;
    private TextView statWeekLabel;
    private TextView statLeftValue;
    private TextView statLeftLabel;
    private MaterialCardView upcomingCard;
    private TextView upcomingLabel;
    private TextView upcomingDaysLabel;
    private LinearLayout upcomingDaysList;
    private TextView specialDatesLabel;
    private LinearLayout specialDatesList;
    private MaterialButton addEventButton;
    private SwipeRefreshLayout homeRefresh;

    private View settingsHost;
    private View settingsOverlay;
    private MaterialToolbar settingsToolbar;
    private androidx.core.widget.NestedScrollView settingsScroll;
    private LinearLayout settingsList;
    private TextView subtitleTheme;
    private TextView subtitleIcon;
    private TextView subtitleTextSize;
    private TextView subtitleLanguage;
    private TextView subtitleAd;
    private TextView subtitleName;
    private TextView subtitleEvents;
    private TextView subtitleReminder;
    private TextView subtitleAutostart;
    private TextView subtitleUpdate;
    private TextView subtitleBackup;
    private View autostartHeader;
    private View autostartCard;
    private TextView settingsFooter;
    private MaterialSwitch switchClock24h;
    private MaterialSwitch switchGreeting;
    private SwipeRefreshLayout settingsRefresh;

    private View hideAdHost;
    private View hideAdOverlay;
    private MaterialToolbar hideAdToolbar;
    private androidx.core.widget.NestedScrollView hideAdScroll;
    private LinearLayout hideAdList;
    private View hideAdCalendarRow;
    private MaterialSwitch switchHideAdCalendar;
    private MaterialSwitch switchHideAdAll;
    private boolean syncingHideAd;

    private View backupHost;
    private View backupOverlay;
    private MaterialToolbar backupToolbar;
    private androidx.core.widget.NestedScrollView backupScroll;
    private LinearLayout backupList;
    private TextView backupFolderPath;
    private TextView backupFolderNote;
    private TextView backupLastText;
    private TextView backupAutoSubtitle;
    private TextView backupTimeValue;
    private TextView backupTimeStatus;
    private View backupTimeCard;
    private MaterialButton backupTimeChange;
    private MaterialSwitch switchAutoBackup;
    private SwipeRefreshLayout backupRefresh;
    private boolean syncingAutoBackup;

    private View aboutHost;
    private View aboutOverlay;
    private MaterialToolbar aboutToolbar;
    private androidx.core.widget.NestedScrollView aboutScroll;
    private LinearLayout aboutList;
    private ImageView aboutAppIcon;
    private TextView aboutVersion;
    private TextView aboutFooter;
    private SwipeRefreshLayout aboutRefresh;

    private View changelogHost;
    private View changelogOverlay;
    private MaterialToolbar changelogToolbar;
    private androidx.core.widget.NestedScrollView changelogScroll;
    private LinearLayout changelogList;
    private LinearLayout changelogReleases;
    private TextView changelogEmpty;
    private SwipeRefreshLayout changelogRefresh;
    private final Set<String> expandedChangelogVersions = new HashSet<>();
    private boolean changelogSeeded;

    private View introHost;
    private View introOverlay;
    private LinearLayout introHeader;
    private LinearLayout introBottom;
    private LinearLayout introDots;
    private View introContent;
    private View[] introPreviews;
    private TextView introTitle;
    private TextView introBody;
    private MaterialButton introSkip;
    private MaterialButton introBack;
    private MaterialButton introNext;
    private final List<View> introDotViews = new ArrayList<>();
    private GestureDetector introGesture;
    private int introPage;
    private boolean introOpen;
    private boolean introReplay;
    private boolean introLanguageSwitching;

    private CalendarView calendar;
    private final Set<String> eventDays = new HashSet<>();
    private boolean settingsOpen;
    private boolean hideAdOpen;
    private boolean backupOpen;
    private boolean aboutOpen;
    private boolean changelogOpen;
    private boolean syncingModeTabs;
    private boolean suppressChromeAnimation;
    private String lastHeadline;
    private boolean checkingUpdate;
    private String updateSubtitle;
    private UpdateChecker.Release pendingInstallPermission;
    private boolean awaitingInstallPermission;
    private boolean updateReceiverRegistered;
    private LinearProgressIndicator updateProgress;
    private final Handler updateProgressHandler = new Handler(Looper.getMainLooper());
    private boolean updateProgressPolling;
    private final Runnable updateProgressTicker = new Runnable() {
        @Override
        public void run() {
            if (!updateProgressPolling) {
                return;
            }
            long id = updatePrefs().getLong(KEY_DOWNLOAD_ID, NO_DOWNLOAD);
            if (id <= 0) {
                updateProgressPolling = false;
                setUpdateProgressVisible(false);
                refreshUpdateSubtitle();
                return;
            }
            UpdateInstaller.Progress progress = UpdateInstaller.progress(
                MainActivity.this,
                id
            );
            if (isDownloadActive(progress.status)) {
                applyDownloadProgress(progress);
                updateProgressHandler.postDelayed(this, 500L);
            } else {
                updateProgressPolling = false;
                setUpdateProgressVisible(false);
                handleDownloadResult(id, progress.status);
            }
        }
    };
    private final ActivityResultLauncher<String> backupLauncher =
        registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"),
            uri -> {
                if (uri != null) {
                    writeBackup(uri);
                }
            }
        );
    private final ActivityResultLauncher<String[]> restoreLauncher =
        registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    readBackupForRestore(uri);
                }
            }
        );
    private final BroadcastReceiver updateDownloadReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(
                intent.getAction())) {
                return;
            }
            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, NO_DOWNLOAD);
            if (id > 0) {
                handleDownloadResult(id, UpdateInstaller.status(MainActivity.this, id));
            }
        }
    };

    @Override
    protected void attachBaseContext(Context newBase) {
        Prefs savedPrefs = new Prefs(newBase);
        Configuration configuration = new Configuration(
            newBase.getResources().getConfiguration()
        );
        configuration.setLocale(Locale.forLanguageTag(
            "ne".equals(savedPrefs.getScript()) ? "ne" : "en"
        ));
        float scale = savedPrefs.getTextScale();
        float base = configuration.fontScale <= 0f ? 1f : configuration.fontScale;
        configuration.fontScale = base * scale;
        super.attachBaseContext(newBase.createConfigurationContext(configuration));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = new Prefs(this);
        theme = Theme.byKey(prefs.getTheme());
        AppIcon selectedIcon = AppIcon.byKey(prefs.getAppIcon());
        setTheme(theme.light ? R.style.AppTheme_Light : R.style.AppTheme);
        getTheme().applyStyle(theme.styleRes, true);
        getTheme().applyStyle(R.style.ThemeOverlay_Npltz_Typography, true);
        super.onCreate(savedInstanceState);
        AppIcon.apply(this, selectedIcon);

        Ui.initFonts(this);
        nepali = prefs.isNepali();
        applyWindowStyle();
        setContentView(R.layout.activity_main);

        rootView = findViewById(R.id.root);
        bindViews();
        setupUi();
        applyInsets();
        restoreState(savedInstanceState);
        if (savedInstanceState == null && !prefs.isIntroSeen()) {
            openIntro(false, false, 0);
        }

        // mirror the current state so existing installs get an auto-backup too.
        NotificationScheduler.createChannel(this);
        NotificationScheduler.scheduleSpecialDays(this);
        EventNotifier.ensureChannel(this);
        EventNotifier.rescheduleAll(this);
        BackupManager.syncScheduledBackup(this);
        if (prefs.isAutoBackupEnabled() && BackupManager.shouldBackupOnOpen(this)) {
            BackupManager.runScheduledBackup(this, null);
        }
        handleEventIntent(getIntent());
    }

    private void bindViews() {
        appBar = findViewById(R.id.app_bar);
        homeBar = findViewById(R.id.home_bar);
        toolbar = findViewById(R.id.toolbar);
        searchBar = findViewById(R.id.search_bar);
        searchInput = findViewById(R.id.search_input);
        searchBack = findViewById(R.id.search_back);
        searchClear = findViewById(R.id.search_clear);
        searchSubmit = findViewById(R.id.search_submit);
        homeScroll = findViewById(R.id.home_scroll);
        homeRefresh = findViewById(R.id.home_refresh);
        homeContent = findViewById(R.id.home_content);
        previousMonth = findViewById(R.id.previous_month);
        nextMonth = findViewById(R.id.next_month);
        headlineView = findViewById(R.id.headline);
        rangeView = findViewById(R.id.range);
        modeGroup = findViewById(R.id.mode_group);
        monthTab = findViewById(R.id.tab_month);
        yearTab = findViewById(R.id.tab_year);
        modeIndicator = findViewById(R.id.mode_indicator);
        calendarHost = findViewById(R.id.calendar_host);
        calendarCard = findViewById(R.id.calendar_card);
        todayCard = findViewById(R.id.today_card);
        todayDate = findViewById(R.id.today_date);
        todayMeta = findViewById(R.id.today_meta);
        todayStatus = findViewById(R.id.today_status);
        clockView = findViewById(R.id.clock);
        monthStats = findViewById(R.id.month_stats);
        statDaysValue = findViewById(R.id.stat_days_value);
        statDaysLabel = findViewById(R.id.stat_days_label);
        statWeekValue = findViewById(R.id.stat_week_value);
        statWeekLabel = findViewById(R.id.stat_week_label);
        statLeftValue = findViewById(R.id.stat_left_value);
        statLeftLabel = findViewById(R.id.stat_left_label);
        upcomingCard = findViewById(R.id.upcoming_card);
        upcomingLabel = findViewById(R.id.upcoming_label);
        upcomingDaysLabel = findViewById(R.id.upcoming_days_label);
        upcomingDaysList = findViewById(R.id.upcoming_days_list);
        specialDatesLabel = findViewById(R.id.special_dates_label);
        specialDatesList = findViewById(R.id.special_dates_list);
        addEventButton = findViewById(R.id.add_event_button);

        settingsOverlay = findViewById(R.id.settings_overlay);
        settingsHost = findViewById(R.id.settings_host);
        hideAdHost = findViewById(R.id.hide_ad_host);
        backupHost = findViewById(R.id.backup_host);
        aboutHost = findViewById(R.id.about_host);
        changelogHost = findViewById(R.id.changelog_host);
        introHost = findViewById(R.id.intro_host);
        if (settingsOverlay != null) {
            bindSettingsViews();
        }
    }

    // inflate the settings and about pages once, off the critical path, so
    // opening them never hitches on first-time layout inflation.
    private void prewarmPages() {
        if (rootView == null) {
            return;
        }
        rootView.postDelayed(() -> {
            ensureSettings();
            ensureHideAd();
            ensureBackup();
            ensureAbout();
            ensureChangelog();
        }, 800);
    }

    private void ensureSettings() {
        if (settingsOverlay != null || settingsHost == null) {
            return;
        }
        settingsOverlay = getLayoutInflater().inflate(
            R.layout.view_settings, (ViewGroup) settingsHost, false
        );
        ((ViewGroup) settingsHost).addView(settingsOverlay);
        bindSettingsViews();
        bindRefresh(settingsRefresh, this::refreshSettings);
        Ui.applyTypography(settingsOverlay);
        settingsToolbar.setNavigationOnClickListener(view -> closeSettings());
        bindSettingsSearch();
        bindSettingsRows();
        switchClock24h.setChecked(prefs.isClock24Hour());
        switchGreeting.setChecked(prefs.isGreetingEnabled());
        bindSwitchListeners();
        if (lastBars != null) {
            applySettingsInsets(lastBars);
        }
    }

    private void bindSettingsViews() {
        settingsBar = settingsOverlay.findViewById(R.id.settings_bar);
        settingsToolbar = settingsOverlay.findViewById(R.id.settings_toolbar);
        settingsSearchBar = settingsOverlay.findViewById(R.id.settings_search_bar);
        settingsSearchInput = settingsOverlay.findViewById(R.id.settings_search_input);
        settingsSearchBack = settingsOverlay.findViewById(R.id.settings_search_back);
        settingsSearchClear = settingsOverlay.findViewById(R.id.settings_search_clear);
        settingsEmpty = settingsOverlay.findViewById(R.id.settings_empty);
        settingsStarNote = settingsOverlay.findViewById(R.id.settings_star_note);
        settingsScroll = settingsOverlay.findViewById(R.id.settings_scroll);
        settingsList = settingsOverlay.findViewById(R.id.settings_list);
        subtitleTheme = settingsOverlay.findViewById(R.id.subtitle_theme);
        subtitleIcon = settingsOverlay.findViewById(R.id.subtitle_icon);
        subtitleTextSize = settingsOverlay.findViewById(R.id.subtitle_text_size);
        subtitleLanguage = settingsOverlay.findViewById(R.id.subtitle_language);
        subtitleAd = settingsOverlay.findViewById(R.id.subtitle_ad);
        subtitleName = settingsOverlay.findViewById(R.id.subtitle_name);
        subtitleEvents = settingsOverlay.findViewById(R.id.subtitle_events);
        subtitleReminder = settingsOverlay.findViewById(R.id.subtitle_reminder);
        subtitleAutostart = settingsOverlay.findViewById(R.id.subtitle_autostart);
        subtitleUpdate = settingsOverlay.findViewById(R.id.subtitle_update);
        updateProgress = settingsOverlay.findViewById(R.id.update_progress);
        subtitleBackup = settingsOverlay.findViewById(R.id.subtitle_backup);
        autostartHeader = settingsOverlay.findViewById(R.id.autostart_header);
        autostartCard = settingsOverlay.findViewById(R.id.autostart_card);
        settingsFooter = settingsOverlay.findViewById(R.id.settings_footer);
        switchClock24h = settingsOverlay.findViewById(R.id.switch_clock_24h);
        switchGreeting = settingsOverlay.findViewById(R.id.switch_greeting);
        settingsRefresh = settingsOverlay.findViewById(R.id.settings_refresh);
    }

    private void setupUi() {
        Ui.applyTypography(rootView);

        toolbar.setNavigationOnClickListener(view -> openSearch());
        bindSearchBar();
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_settings) {
                openSettings();
                return true;
            }
            return false;
        });
        android.view.MenuItem settingsItem = toolbar.getMenu().findItem(R.id.action_settings);
        if (settingsItem != null) {
            androidx.core.view.MenuItemCompat.setIconTintList(settingsItem,
                ColorStateList.valueOf(Ui.color(
                toolbar,
                com.google.android.material.R.attr.colorOnSurface
            )));
        }

        previousMonth.setOnClickListener(view -> calendar.changeStep(-1));
        nextMonth.setOnClickListener(view -> calendar.changeStep(1));
        todayCard.setOnClickListener(view -> openToday());
        addEventButton.setOnClickListener(view -> {
            NepaliDate today = calendar != null
                ? calendar.getTodayBs()
                : CalendarLogic.todayBs();
            if (today != null) {
                openEventEditor(today.year, today.month, today.day, null, false);
            }
        });
        modeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked || syncingModeTabs || calendar == null) {
                return;
            }
            updateModeIndicator(true);
            calendar.setMode(checkedId == R.id.tab_year
                ? CalendarView.MODE_YEAR
                : CalendarView.MODE_MONTH);
        });
        modeIndicator.post(() -> updateModeIndicator(false));

        calendar = new CalendarView(this, prefs, this);
        calendar.setTheme(theme);
        calendar.setCompact(isLandscape());
        calendarHost.addView(calendar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        eventDays.clear();
        eventDays.addAll(EventStore.dayKeys(this));

        clockView.configure(prefs.isClock24Hour(), nepali);

        introGesture = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent first, MotionEvent second,
                                   float velocityX, float velocityY) {
                if (!introOpen || first == null || second == null) {
                    return false;
                }
                float dx = second.getX() - first.getX();
                float dy = second.getY() - first.getY();
                if (Math.abs(dx) < dp(64) || Math.abs(dx) <= Math.abs(dy)) {
                    return false;
                }
                if (dx < 0 && introPage < INTRO_PAGE_COUNT - 1) {
                    showIntroPage(introPage + 1, true);
                    return true;
                }
                if (dx > 0 && introPage > 0) {
                    showIntroPage(introPage - 1, true);
                    return true;
                }
                return false;
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (searchOpen) {
                    closeSearch();
                    return;
                }
                if (settingsSearchOpen) {
                    closeSettingsSearch();
                    return;
                }
                if (introOpen) {
                    if (introPage > 0) {
                        showIntroPage(introPage - 1, true);
                    } else {
                        finishIntro();
                    }
                    return;
                }
                if (changelogOpen) {
                    closeChangelog();
                    return;
                }
                if (aboutOpen) {
                    closeAbout();
                    return;
                }
                if (hideAdOpen) {
                    closeHideAd();
                    return;
                }
                if (backupOpen) {
                    closeBackup();
                    return;
                }
                if (settingsOpen) {
                    closeSettings();
                    return;
                }
                if (calendar != null && calendar.getMode() == CalendarView.MODE_YEAR) {
                    calendar.showMonth();
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });

        refreshChrome();
        refreshSummaries();
        refreshHomeDashboard();
        bindRefresh(homeRefresh, this::refreshHome);
    }

    private void bindRefresh(SwipeRefreshLayout refresh, Runnable action) {
        if (refresh == null) {
            return;
        }
        refresh.setColorSchemeColors(theme.primary);
        refresh.setProgressBackgroundColorSchemeColor(theme.surfaceContainerHigh);
        refresh.setOnRefreshListener(() -> {
            action.run();
            refresh.postDelayed(() -> refresh.setRefreshing(false), 420L);
        });
    }

    private void resetToToday() {
        if (calendar != null) {
            calendar.jumpToToday(false, true);
        }
    }

    private void refreshHome() {
        resetToToday();
        refreshEventCalendar();
        refreshChrome();
        if (clockView != null) {
            clockView.start();
        }
        syncScheduledState();
        WidgetSupport.refreshAll(this);
        GreetingWidgetSupport.refreshAll(this);
    }

    private void syncScheduledState() {
        if (prefs.isNotifyEnabled()) {
            NotificationScheduler.scheduleDaily(
                this,
                prefs.getNotifyHour(),
                prefs.getNotifyMinute()
            );
        }
        if (prefs.isPersistentNotifyEnabled()) {
            NotificationScheduler.showPersistent(this);
            NotificationScheduler.schedulePersistentRefresh(this);
        } else {
            NotificationScheduler.cancelPersistent(this);
        }
        EventNotifier.rescheduleAll(this);
    }

    private void refreshSettings() {
        if (settingsOverlay == null) {
            return;
        }
        refreshHome();
        if (switchClock24h != null) {
            switchClock24h.setChecked(prefs.isClock24Hour());
        }
        if (switchGreeting != null) {
            switchGreeting.setChecked(prefs.isGreetingEnabled());
        }
        refreshSummaries();
        refreshHideAdScreen();
        if (settingsSearchOpen && settingsSearchInput != null) {
            applySettingsFilter(settingsSearchInput.getText().toString());
        }
    }

    private void refreshAbout() {
        resetToToday();
        bindAboutHero();
    }

    private void refreshChangelog() {
        resetToToday();
        renderChangelog();
    }

    private void bindSettingsSearch() {
        if (settingsSearchBar == null) {
            return;
        }
        settingsSearchBack.setOnClickListener(view -> closeSettingsSearch());
        settingsSearchClear.setOnClickListener(view -> {
            settingsSearchInput.setText("");
            settingsSearchInput.requestFocus();
        });
        settingsSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (settingsSearchOpen) {
                    applySettingsFilter(editable.toString());
                }
            }
        });
        settingsSearchInput.setOnEditorActionListener((view, actionId, event) -> {
            InputMethodManager manager = (InputMethodManager) getSystemService(
                Context.INPUT_METHOD_SERVICE
            );
            if (manager != null) {
                manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
            return actionId == EditorInfo.IME_ACTION_DONE;
        });
        android.view.MenuItem searchItem = settingsToolbar.getMenu().findItem(
            R.id.action_search_settings
        );
        if (searchItem != null) {
            androidx.core.view.MenuItemCompat.setIconTintList(
                searchItem,
                ColorStateList.valueOf(Ui.color(
                    settingsToolbar,
                    com.google.android.material.R.attr.colorOnSurface
                ))
            );
        }
        settingsToolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_search_settings) {
                openSettingsSearch();
                return true;
            }
            return false;
        });
    }

    private void openSettingsSearch() {
        if (settingsSearchBar == null || settingsSearchOpen) {
            return;
        }
        settingsSearchOpen = true;
        settingsSearchBar.animate().cancel();
        settingsToolbar.animate().cancel();
        settingsSearchBar.setAlpha(1f);
        settingsSearchBar.setScaleX(1f);
        settingsToolbar.setVisibility(View.VISIBLE);
        settingsToolbar.setAlpha(1f);
        settingsSearchBar.setVisibility(View.VISIBLE);
        int settingsPivot = settingsBar != null ? settingsBar.getWidth() : 0;
        if (settingsPivot <= 0) {
            settingsPivot = settingsSearchBar.getWidth();
        }
        settingsSearchBar.setPivotX(settingsPivot);
        settingsSearchBar.setPivotY(dp(27));
        settingsSearchBar.setAlpha(0f);
        settingsSearchBar.setScaleX(0.45f);
        settingsSearchBar.animate()
            .alpha(1f)
            .scaleX(1f)
            .setDuration(260L)
            .setInterpolator(PAGE_ENTER_INTERPOLATOR)
            .withLayer()
            .start();
        settingsToolbar.animate()
            .alpha(0f)
            .setDuration(120L)
            .withEndAction(() -> {
                if (settingsSearchOpen) {
                    settingsToolbar.setVisibility(View.INVISIBLE);
                    settingsToolbar.setAlpha(1f);
                }
            })
            .start();
        settingsSearchInput.requestFocus();
        settingsSearchInput.setSelection(settingsSearchInput.getText().length());
        settingsSearchInput.postDelayed(() -> {
            if (!settingsSearchOpen) {
                return;
            }
            InputMethodManager manager = (InputMethodManager) getSystemService(
                Context.INPUT_METHOD_SERVICE
            );
            if (manager != null) {
                manager.showSoftInput(settingsSearchInput, InputMethodManager.SHOW_IMPLICIT);
            }
        }, 180L);
        applySettingsFilter(settingsSearchInput.getText().toString());
    }

    private void closeSettingsSearch() {
        if (settingsSearchBar == null || !settingsSearchOpen) {
            return;
        }
        settingsSearchOpen = false;
        InputMethodManager manager = (InputMethodManager) getSystemService(
            Context.INPUT_METHOD_SERVICE
        );
        if (manager != null && settingsSearchInput.getWindowToken() != null) {
            manager.hideSoftInputFromWindow(settingsSearchInput.getWindowToken(), 0);
        }
        settingsSearchInput.clearFocus();
        settingsSearchClear.setVisibility(View.GONE);
        settingsSearchInput.setText("");
        applySettingsFilter("");
        settingsSearchBar.animate().cancel();
        settingsToolbar.animate().cancel();
        settingsToolbar.setVisibility(View.VISIBLE);
        settingsToolbar.setAlpha(0f);
        settingsToolbar.animate()
            .alpha(1f)
            .setDuration(220L)
            .setInterpolator(PAGE_ENTER_INTERPOLATOR)
            .start();
        int closePivot = settingsBar != null ? settingsBar.getWidth() : 0;
        if (closePivot <= 0) {
            closePivot = settingsSearchBar.getWidth();
        }
        settingsSearchBar.setPivotX(closePivot);
        settingsSearchBar.animate()
            .alpha(0f)
            .scaleX(0.45f)
            .setDuration(200L)
            .setInterpolator(PAGE_EXIT_INTERPOLATOR)
            .withLayer()
            .withEndAction(() -> {
                if (!settingsSearchOpen) {
                    settingsSearchBar.setVisibility(View.GONE);
                    settingsSearchBar.setAlpha(1f);
                    settingsSearchBar.setScaleX(1f);
                }
            })
            .start();
    }

    private void resetSettingsSearch() {
        if (settingsSearchBar == null) {
            return;
        }
        settingsSearchOpen = false;
        settingsSearchBar.animate().cancel();
        settingsToolbar.animate().cancel();
        settingsSearchBar.setVisibility(View.GONE);
        settingsSearchBar.setAlpha(1f);
        settingsSearchBar.setScaleX(1f);
        settingsSearchInput.setText("");
        settingsSearchClear.setVisibility(View.GONE);
        settingsToolbar.setVisibility(View.VISIBLE);
        settingsToolbar.setAlpha(1f);
        applySettingsFilter("");
    }

    private void applySettingsFilter(String raw) {
        if (settingsList == null) {
            return;
        }
        String query = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        boolean searching = !query.isEmpty();
        if (settingsSearchClear != null) {
            settingsSearchClear.setVisibility(
                settingsSearchInput != null
                    && !settingsSearchInput.getText().toString().isEmpty()
                    ? View.VISIBLE
                    : View.GONE
            );
        }
        boolean anyVisible = false;
        View pendingHeader = null;
        for (int i = 0; i < settingsList.getChildCount(); i++) {
            View child = settingsList.getChildAt(i);
            int id = child.getId();
            if (id == R.id.settings_empty || id == R.id.settings_footer
                || id == R.id.settings_star_note) {
                continue;
            }
            if (child instanceof com.google.android.material.card.MaterialCardView) {
                boolean available = child != autostartCard || settingsAutostartAvailable;
                boolean matches = filterSettingsCard((ViewGroup) child, searching, query);
                boolean visible = available && matches;
                child.setVisibility(visible ? View.VISIBLE : View.GONE);
                if (pendingHeader != null) {
                    pendingHeader.setVisibility(visible ? View.VISIBLE : View.GONE);
                }
                if (visible) {
                    anyVisible = true;
                }
                pendingHeader = null;
            } else {
                if (pendingHeader != null) {
                    pendingHeader.setVisibility(searching ? View.GONE : View.VISIBLE);
                }
                pendingHeader = child;
            }
        }
        if (pendingHeader != null) {
            pendingHeader.setVisibility(searching ? View.GONE : View.VISIBLE);
        }
        if (settingsEmpty != null) {
            settingsEmpty.setVisibility(searching && !anyVisible ? View.VISIBLE : View.GONE);
        }
        if (settingsStarNote != null) {
            settingsStarNote.setVisibility(searching ? View.GONE : View.VISIBLE);
        }
        if (settingsFooter != null) {
            settingsFooter.setVisibility(searching ? View.GONE : View.VISIBLE);
        }
    }

    private boolean filterSettingsCard(ViewGroup card, boolean searching, String query) {
        if (card.getChildCount() == 0) {
            return !searching;
        }
        View inner = card.getChildAt(0);
        if (!(inner instanceof ViewGroup)) {
            return !searching;
        }
        ViewGroup container = (ViewGroup) inner;
        boolean anyVisible = false;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (!isSettingsRow(child)) {
                continue;
            }
            boolean visible = !searching || settingsRowMatches(child, query);
            child.setVisibility(visible ? View.VISIBLE : View.GONE);
            if (visible) {
                anyVisible = true;
            }
        }
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (isSettingsRow(child)) {
                continue;
            }
            boolean visible = !searching;
            if (searching && i > 0 && i + 1 < container.getChildCount()) {
                View prev = container.getChildAt(i - 1);
                View next = container.getChildAt(i + 1);
                visible = isSettingsRow(prev) && isSettingsRow(next)
                    && prev.getVisibility() == View.VISIBLE
                    && next.getVisibility() == View.VISIBLE;
            }
            child.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
        return anyVisible;
    }

    private boolean isSettingsRow(View view) {
        return view.getId() != View.NO_ID && view.getId() != R.id.settings_empty;
    }

    private boolean settingsRowMatches(View row, String query) {
        StringBuilder text = new StringBuilder();
        collectSettingsText(row, text);
        String haystack = text.toString().toLowerCase(Locale.ROOT);
        for (String token : query.split("\\s+")) {
            if (!token.isEmpty() && !haystack.contains(token)) {
                return false;
            }
        }
        return true;
    }

    private void collectSettingsText(View view, StringBuilder out) {
        if (view instanceof TextView) {
            CharSequence value = ((TextView) view).getText();
            if (value != null) {
                out.append(value).append(' ');
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectSettingsText(group.getChildAt(i), out);
            }
        }
    }

    private void bindSettingsRows() {
        settingsRow(R.id.row_theme, this::openThemeSheet);
        settingsRow(R.id.row_icon, this::openIconSheet);
        settingsRow(R.id.row_text_size, this::openTextSizeSheet);
        settingsRow(R.id.row_language, this::openLanguageSheet);
        settingsRow(R.id.row_hide_ad, this::openHideAd);
        settingsRow(R.id.row_name, this::openNameDialog);
        settingsRow(R.id.row_events, this::openEventsSheet);
        settingsRow(R.id.row_backup, this::openBackup);
        settingsRow(R.id.row_reminder, this::openReminderDialog);
        settingsRow(R.id.row_autostart, this::openAutostartSettings);
        settingsRow(R.id.row_update, this::checkForUpdates);
        settingsRow(R.id.row_about, this::openAbout);
        settingsRow(R.id.row_changelog, this::openChangelog);
        settingsRow(R.id.row_tui_repo, () -> openUrl(TUI_REPO_URL));
        settingsRow(R.id.row_android_repo, () -> openUrl(ANDROID_REPO_URL));
        settingsRow(R.id.row_report_issue, () -> openUrl(DEV_ISSUES_URL));
        settingsRow(R.id.row_report_mail, this::openBugReportMail);

        findViewById(R.id.row_clock_24h).setOnClickListener(
            view -> switchClock24h.setChecked(!switchClock24h.isChecked())
        );
        findViewById(R.id.row_greeting).setOnClickListener(
            view -> switchGreeting.setChecked(!switchGreeting.isChecked())
        );
    }

    private void settingsRow(int id, Runnable action) {
        View row = findViewById(id);
        if (row != null) {
            row.setOnClickListener(view -> action.run());
        }
    }

    private void bindSwitchListeners() {
        switchClock24h.setOnCheckedChangeListener((button, checked) -> {
            prefs.setClock24Hour(checked);
            if (clockView != null) {
                clockView.configure(checked, nepali);
            }
            GreetingWidgetSupport.refreshAll(this);
            refreshSummaries();
        });

        switchGreeting.setOnCheckedChangeListener((button, checked) -> {
            prefs.setGreetingEnabled(checked);
            refreshToolbarTitle();
            GreetingWidgetSupport.refreshAll(this);
            Toast.makeText(
                this,
                getString(checked ? R.string.greeting_on : R.string.greeting_off),
                Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!updateReceiverRegistered) {
            IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
            ContextCompat.registerReceiver(
                this,
                updateDownloadReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            );
            updateReceiverRegistered = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAutostartRow();
        syncUpdateState();
        startUpdateProgressPolling();
        if (clockView != null) {
            clockView.start();
        }
        prewarmPages();
        if (calendar != null) {
            calendar.refreshToday();
        }
        refreshHomeDashboard();
        if (prefs.isNotifyEnabled()) {
            NotificationScheduler.scheduleDaily(
                this,
                prefs.getNotifyHour(),
                prefs.getNotifyMinute()
            );
        }
        if (prefs.isPersistentNotifyEnabled()) {
            NotificationScheduler.showPersistent(this);
            NotificationScheduler.schedulePersistentRefresh(this);
        } else {
            NotificationScheduler.cancelPersistent(this);
        }
        WidgetSupport.refreshAll(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopUpdateProgressPolling();
        if (clockView != null) {
            clockView.stop();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (updateReceiverRegistered) {
            unregisterReceiver(updateDownloadReceiver);
            updateReceiverRegistered = false;
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (handleEventIntent(intent)) {
            return;
        }
        if (calendar != null) {
            suppressChromeAnimation = true;
            calendar.jumpToToday(false);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (introOpen && introGesture != null) {
            introGesture.onTouchEvent(event);
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (calendar != null) {
            outState.putInt(KEY_YEAR, calendar.getViewYear());
            outState.putInt(KEY_MONTH, calendar.getViewMonth());
            outState.putInt(KEY_DAY, calendar.getSelectedDay());
            outState.putInt(KEY_MODE, calendar.getMode());
        }
        outState.putBoolean(KEY_SETTINGS, settingsOpen);
        outState.putBoolean(KEY_HIDE_AD, hideAdOpen);
        outState.putBoolean(KEY_BACKUP, backupOpen);
        outState.putBoolean(KEY_ABOUT, aboutOpen);
        outState.putBoolean(KEY_CHANGELOG, changelogOpen);
        outState.putBoolean(KEY_INTRO, introOpen);
        outState.putInt(KEY_INTRO_PAGE, introPage);
        outState.putBoolean(KEY_INTRO_REPLAY, introReplay);
        if (pendingInstallPermission != null) {
            outState.putString(STATE_UPDATE_PENDING_TAG, pendingInstallPermission.tag);
        }
        outState.putBoolean(STATE_UPDATE_AWAITING_PERMISSION, awaitingInstallPermission);
    }

    private void restoreState(Bundle state) {
        if (state == null || calendar == null) {
            return;
        }
        String pendingUpdateTag = state.getString(STATE_UPDATE_PENDING_TAG);
        if (pendingUpdateTag != null) {
            pendingInstallPermission = UpdateChecker.fromTag(pendingUpdateTag);
        }
        awaitingInstallPermission = state.getBoolean(
            STATE_UPDATE_AWAITING_PERMISSION,
            false
        );
        int year = state.getInt(KEY_YEAR, -1);
        if (year > 0) {
            calendar.restoreState(
                year,
                state.getInt(KEY_MONTH, 1),
                state.getInt(KEY_DAY, 1),
                state.getInt(KEY_MODE, CalendarView.MODE_MONTH)
            );
        }
        if (state.getBoolean(KEY_SETTINGS, false)) {
            openSettings(false);
        }
        if (state.getBoolean(KEY_HIDE_AD, false)) {
            openHideAd(false);
        }
        if (state.getBoolean(KEY_BACKUP, false)) {
            openBackup(false);
        }
        if (state.getBoolean(KEY_ABOUT, false)) {
            openAbout(false);
        }
        if (state.getBoolean(KEY_CHANGELOG, false)) {
            openChangelog(false);
        }
        if (state.getBoolean(KEY_INTRO, false)) {
            openIntro(
                false,
                state.getBoolean(KEY_INTRO_REPLAY, false),
                state.getInt(KEY_INTRO_PAGE, 0)
            );
        }
    }

    @Override
    public void onCalendarChanged() {
        refreshChrome();
        refreshHomeDashboard();
    }

    @Override
    public void onDaySelected(int year, int month, int day) {
        showDaySheet(year, month, day);
    }

    @Override
    public boolean hasEvents(int year, int month, int day) {
        return eventDays.contains(EventStore.dateKey(year, month, day));
    }

    private boolean handleEventIntent(Intent intent) {
        if (intent == null) {
            return false;
        }
        long id = intent.getLongExtra(EventNotifier.EXTRA_EVENT_ID, -1L);
        if (id <= 0) {
            return false;
        }
        intent.removeExtra(EventNotifier.EXTRA_EVENT_ID);
        EventStore.Event event = EventStore.find(this, id);
        if (event == null) {
            return false;
        }
        final int year = event.year;
        final int month = event.month;
        final int day = event.day;
        if (calendar != null) {
            suppressChromeAnimation = true;
            calendar.goTo(year, month, day);
        }
        if (rootView != null) {
            rootView.post(() -> showDaySheet(year, month, day));
        } else {
            showDaySheet(year, month, day);
        }
        return true;
    }

    private void refreshChrome() {
        if (calendar == null || headlineView == null) {
            return;
        }
        int year = calendar.getViewYear();
        int month = calendar.getViewMonth();
        boolean yearMode = calendar.getMode() == CalendarView.MODE_YEAR;

        String headline = yearMode
            ? CalendarLogic.number(year, nepali)
            : CalendarLogic.monthName(month, nepali) + " "
                + CalendarLogic.number(year, nepali);
        boolean hideRange = prefs.hideAdInCalendar();
        String range = hideRange
            ? ""
            : yearMode
                ? CalendarLogic.yearAdRangeLabel(year, nepali)
                : CalendarLogic.monthAdRangeLabel(year, month, nepali);

        boolean animate = !suppressChromeAnimation
            && lastHeadline != null
            && !lastHeadline.equals(headline);
        if (animate) {
            headlineView.animate().cancel();
            headlineView.setAlpha(0.55f);
            headlineView.setTranslationY(dp(4));
            rangeView.animate().cancel();
            rangeView.setAlpha(0.55f);
        }
        headlineView.setText(headline);
        rangeView.setVisibility(hideRange ? View.GONE : View.VISIBLE);
        if (!hideRange) {
            rangeView.setText(range);
        }
        if (animate) {
            headlineView.animate()
                .alpha(1f)
                .translationY(0f)
                .withLayer()
                .setDuration(150)
                .start();
            if (!hideRange) {
                rangeView.animate()
                    .alpha(1f)
                    .withLayer()
                    .setDuration(170)
                    .start();
            }
        }
        lastHeadline = headline;

        int checkedTab = modeGroup.getCheckedButtonId();
        int targetTab = yearMode ? R.id.tab_year : R.id.tab_month;
        syncingModeTabs = true;
        modeGroup.check(targetTab);
        syncingModeTabs = false;
        if (checkedTab != View.NO_ID && checkedTab != targetTab) {
            updateModeIndicator(true);
        }
        suppressChromeAnimation = false;
    }

    private void updateModeIndicator(boolean animate) {
        if (modeIndicator == null || modeGroup == null) {
            return;
        }
        View selected = modeGroup.getCheckedButtonId() == R.id.tab_year
            ? yearTab
            : monthTab;
        if (selected == null) {
            return;
        }
        float target = modeGroup.getLeft() + selected.getLeft()
            + selected.getWidth() / 2f - modeIndicator.getWidth() / 2f;
        modeIndicator.animate().cancel();
        if (animate) {
            modeIndicator.animate()
                .translationX(target)
                .setDuration(180)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
        } else {
            modeIndicator.setTranslationX(target);
        }
    }

    private String displayName(String raw) {
        if (raw == null) {
            return "user";
        }
        String clean = raw.trim();
        if (clean.isEmpty()) {
            return "user";
        }
        if (clean.equalsIgnoreCase("user")) {
            return "user";
        }
        return Character.toUpperCase(clean.charAt(0)) + clean.substring(1);
    }

    private void refreshToolbarTitle() {
        if (toolbar == null) {
            return;
        }
        int titleColor = Ui.color(
            toolbar,
            com.google.android.material.R.attr.colorOnSurface
        );
        if (!prefs.isGreetingEnabled()) {
            toolbar.setTitleTextAppearance(
                this,
                R.style.TextAppearance_Npltz_TitleLarge
            );
            toolbar.setTitle(R.string.app_name);
            toolbar.setTitleTextColor(titleColor);
            TextView titleView = toolbarTitleView();
            if (titleView != null) {
                titleView.setMovementMethod(null);
                titleView.setClickable(false);
                titleView.setHighlightColor(Color.TRANSPARENT);
            }
            Ui.applyTypography(toolbar);
            return;
        }

        String prefix = greetingPrefix();
        String name = displayName(prefs.getGreetingName(this));
        SpannableStringBuilder title = new SpannableStringBuilder(prefix)
            .append(name);
        title.setSpan(
            new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    openNameDialog();
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    ds.setColor(theme.primary);
                    ds.setUnderlineText(false);
                }
            },
            prefix.length(),
            title.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        toolbar.setTitleTextAppearance(
            this,
            R.style.TextAppearance_Npltz_TitleMedium
        );
        toolbar.setTitle(title);
        toolbar.setTitleTextColor(titleColor);
        TextView titleView = toolbarTitleView();
        if (titleView != null) {
            titleView.setMovementMethod(LinkMovementMethod.getInstance());
            titleView.setHighlightColor(Color.TRANSPARENT);
        }
        Ui.applyTypography(toolbar);
    }

    private TextView toolbarTitleView() {
        CharSequence title = toolbar.getTitle();
        if (title == null) {
            return null;
        }
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof TextView
                && TextUtils.equals(((TextView) child).getText(), title)) {
                return (TextView) child;
            }
        }
        return null;
    }

    private String greetingPrefix() {
        int hour = Calendar.getInstance(
            TimeZone.getTimeZone("Asia/Kathmandu")
        ).get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 12) {
            return nepali ? "\u0936\u0941\u092d \u092a\u094d\u0930\u092d\u093e\u0924, " : "Good morning, ";
        }
        if (hour >= 12 && hour < 17) {
            return nepali ? "\u0936\u0941\u092d \u0926\u093f\u0909\u0901\u0938\u094b, " : "Good afternoon, ";
        }
        if (hour >= 17 && hour < 21) {
            return nepali ? "\u0936\u0941\u092d \u0938\u093e\u0901\u091d, " : "Good evening, ";
        }
        return nepali ? "\u0936\u0941\u092d \u0930\u093e\u0924\u094d\u0930\u0940, " : "Good night, ";
    }

    private void refreshHomeDashboard() {
        refreshTodayCard();
        refreshMonthStats();
        refreshUpcoming();
        refreshToolbarTitle();
        Ui.applyTypography(todayCard);
        Ui.applyTypography(upcomingCard);
    }

    private void refreshTodayCard() {
        if (todayDate == null) {
            return;
        }
        NepaliDate today = calendar != null ? calendar.getTodayBs() : null;
        if (today == null) {
            today = CalendarLogic.todayBs();
        }
        if (today == null) {
            return;
        }
        boolean ne = nepali;
        todayDate.setText(
            CalendarLogic.monthName(today.month, ne) + " "
                + CalendarLogic.number(today.day, ne) + ", "
                + CalendarLogic.number(today.year, ne)
        );

        LocalDate ad = CalendarLogic.bsToAd(today.year, today.month, today.day);
        String meta = CalendarLogic.dayName(today.weekday, ne);
        if (ad != null && !prefs.hideAdEverywhere()) {
            meta += " \u00b7 " + CalendarLogic.adShort(ad, ne);
        }
        todayMeta.setText(meta);

        List<EventStore.Event> events = EventStore.forDate(
            this,
            today.year,
            today.month,
            today.day
        );
        if (events.isEmpty()) {
            todayStatus.setText(R.string.no_events_today);
            return;
        }
        if (events.size() == 1) {
            todayStatus.setText(R.string.one_event_today);
        } else {
            todayStatus.setText(getString(
                R.string.events_today,
                CalendarLogic.number(events.size(), ne)
            ));
        }
        EventStore.Event next = events.get(0);
        for (EventStore.Event event : events) {
            if (event.hour < next.hour
                || (event.hour == next.hour && event.minute < next.minute)) {
                next = event;
            }
        }
        todayStatus.setText(
            todayStatus.getText() + " \u00b7 "
                + NotificationScheduler.timeLabel(this, next.hour, next.minute)
        );
    }

    private void refreshMonthStats() {
        if (monthStats == null || calendar == null) {
            return;
        }
        boolean ne = nepali;
        int year = calendar.getViewYear();
        if (calendar.getMode() == CalendarView.MODE_YEAR) {
            statDaysValue.setText(CalendarLogic.number(12, ne));
            statDaysLabel.setText(R.string.stat_months);
            statWeekValue.setText(
                CalendarLogic.number(CalendarLogic.yearTotalDays(year), ne)
            );
            statWeekLabel.setText(R.string.stat_days);
            statLeftValue.setText(
                CalendarLogic.number(CalendarLogic.weeksInYear(year), ne)
            );
            statLeftLabel.setText(R.string.stat_weeks);
            return;
        }

        int month = calendar.getViewMonth();
        int days = CalendarLogic.daysInMonth(year, month);
        int start = CalendarLogic.monthStartWeekday(year, month);
        int rows = start < 0 ? 0 : (start + days + 6) / 7;
        NepaliDate today = calendar.getTodayBs();
        boolean current = today != null
            && today.year == year
            && today.month == month;
        int week = current ? weekOfMonth(year, month, today.day) : 1;

        statDaysValue.setText(CalendarLogic.number(days, ne));
        statDaysLabel.setText(R.string.stat_days);
        statWeekValue.setText(weekOrdinal(week));
        statWeekLabel.setText(R.string.stat_week);
        if (current) {
            statLeftValue.setText(
                CalendarLogic.number(Math.max(0, days - today.day), ne)
            );
            statLeftLabel.setText(R.string.stat_left);
        } else {
            statLeftValue.setText(CalendarLogic.number(rows, ne));
            statLeftLabel.setText(R.string.stat_weeks);
        }
    }

    private static int weekOfMonth(int year, int month, int day) {
        int start = CalendarLogic.monthStartWeekday(year, month);
        return start < 0 ? 0 : (start + day - 1) / 7 + 1;
    }

    private String weekOrdinal(int week) {
        if (nepali) {
            switch (week) {
                case 1: return "पहिलो";
                case 2: return "दोस्रो";
                case 3: return "तेस्रो";
                case 4: return "चौथो";
                case 5: return "पाँचौँ";
                case 6: return "छैटौँ";
                default: return CalendarLogic.number(week, true) + "औँ";
            }
        }
        switch (week) {
            case 1: return "1st";
            case 2: return "2nd";
            case 3: return "3rd";
            default: return week + "th";
        }
    }

    private void refreshUpcoming() {
        if (upcomingDaysList == null || specialDatesList == null) {
            return;
        }
        NepaliDate today = calendar != null ? calendar.getTodayBs() : null;
        if (today == null) {
            today = CalendarLogic.todayBs();
        }
        if (today == null) {
            return;
        }
        boolean ne = nepali;
        upcomingLabel.setText(R.string.upcoming);
        upcomingLabel.setLetterSpacing(ne ? 0f : 0.12f);
        upcomingDaysLabel.setText(R.string.upcoming_days);
        upcomingDaysLabel.setLetterSpacing(ne ? 0f : 0.08f);
        specialDatesLabel.setText(R.string.special_dates);
        specialDatesLabel.setLetterSpacing(ne ? 0f : 0.08f);

        LayoutInflater inflater = LayoutInflater.from(this);
        upcomingDaysList.removeAllViews();
        for (int offset = 1; offset <= 3; offset++) {
            NepaliDate day = addDays(today, offset);
            if (day == null) {
                continue;
            }
            String label;
            if (offset == 1) {
                label = getString(R.string.tomorrow);
            } else if (offset == 2) {
                label = getString(R.string.day_after_tomorrow);
            } else {
                label = getString(
                    R.string.in_days,
                    CalendarLogic.number(offset, ne)
                );
            }
            List<EventStore.Event> events = EventStore.forDate(
                this,
                day.year,
                day.month,
                day.day
            );
            String meta;
            if (events.isEmpty()) {
                meta = getString(R.string.no_events);
            } else if (events.size() == 1) {
                EventStore.Event event = events.get(0);
                meta = event.title + " \u00b7 "
                    + NotificationScheduler.timeLabel(this, event.hour, event.minute);
            } else {
                meta = getString(
                    R.string.event_count_many,
                    CalendarLogic.number(events.size(), ne)
                );
            }
            addUpcomingRow(inflater, upcomingDaysList, day, label, meta);
        }

        List<UpcomingItem> specials = buildSpecialDates(today);
        specialDatesList.removeAllViews();
        for (UpcomingItem item : specials) {
            addUpcomingRow(
                inflater,
                specialDatesList,
                new NepaliDate(item.year, item.month, item.day,
                    CalendarLogic.weekdayOfBs(item.year, item.month, item.day)),
                item.title,
                item.meta
            );
        }
        int specialVisibility = specials.isEmpty() ? View.GONE : View.VISIBLE;
        specialDatesLabel.setVisibility(specialVisibility);
        specialDatesList.setVisibility(specialVisibility);
    }

    private void addUpcomingRow(LayoutInflater inflater, LinearLayout parent,
                                NepaliDate day, String title, String meta) {
        View row = inflater.inflate(R.layout.item_upcoming, parent, false);
        ((TextView) row.findViewById(R.id.item_upcoming_title)).setText(title);
        ((TextView) row.findViewById(R.id.item_upcoming_meta)).setText(meta);
        ((TextView) row.findViewById(R.id.item_upcoming_date)).setText(
            CalendarLogic.monthName(day.month, nepali) + " "
                + CalendarLogic.number(day.day, nepali)
        );
        row.setOnClickListener(
            view -> showDaySheet(day.year, day.month, day.day)
        );
        parent.addView(row);
        Ui.applyTypography(row);
    }

    private NepaliDate addDays(NepaliDate date, int days) {
        LocalDate ad = CalendarLogic.bsToAd(date.year, date.month, date.day);
        return ad == null ? null : CalendarLogic.adToBs(ad.plusDays(days));
    }

    private List<UpcomingItem> buildSpecialDates(NepaliDate today) {
        List<UpcomingItem> items = new ArrayList<>();
        boolean ne = nepali;

        addUpcoming(items, today.year + 1, CalendarLogic.NEW_YEAR_MONTH,
            CalendarLogic.NEW_YEAR_DAY, getString(R.string.special_new_year), ne);

        LocalDate adNewYear = LocalDate.of(LocalDate.now().getYear() + 1, 1, 1);
        NepaliDate adNewYearBs = CalendarLogic.adToBs(adNewYear);
        if (adNewYearBs != null) {
            addUpcoming(items, adNewYearBs.year, adNewYearBs.month, adNewYearBs.day,
                getString(R.string.special_ad_new_year), ne);
        }

        Collections.sort(items, (a, b) -> {
            int value = Integer.compare(a.year, b.year);
            if (value != 0) {
                return value;
            }
            value = Integer.compare(a.month, b.month);
            if (value != 0) {
                return value;
            }
            value = Integer.compare(a.day, b.day);
            if (value != 0) {
                return value;
            }
            return a.title.compareToIgnoreCase(b.title);
        });
        while (items.size() > 3) {
            items.remove(items.size() - 1);
        }
        return items;
    }

    private void addUpcoming(List<UpcomingItem> items, int year, int month, int day,
                             String title, boolean ne) {
        if (year < CalendarLogic.BS_EPOCH_YEAR || year > CalendarLogic.BS_MAX_YEAR) {
            return;
        }
        LocalDate ad = CalendarLogic.bsToAd(year, month, day);
        String meta = CalendarLogic.dayName(
            CalendarLogic.weekdayOfBs(year, month, day),
            ne
        );
        if (ad != null && !prefs.hideAdEverywhere()) {
            meta += " \u00b7 " + CalendarLogic.adShort(ad, ne);
        }
        items.add(new UpcomingItem(year, month, day, title, meta));
    }

    private static final class UpcomingItem {
        final int year;
        final int month;
        final int day;
        final String title;
        final String meta;

        UpcomingItem(int year, int month, int day, String title, String meta) {
            this.year = year;
            this.month = month;
            this.day = day;
            this.title = title;
            this.meta = meta;
        }
    }

    private void refreshSummaries() {
        if (subtitleTheme != null) {
            subtitleTheme.setText(theme.displayName);
        }
        if (subtitleIcon != null) {
            subtitleIcon.setText(getString(AppIcon.byKey(prefs.getAppIcon()).nameRes));
        }
        if (subtitleTextSize != null) {
            subtitleTextSize.setText(textScaleLabel(prefs.getTextScale()));
        }
        if (subtitleLanguage != null) {
            subtitleLanguage.setText(
                nepali ? "नेपाली (देवनागरी)" : "English (US)"
            );
        }
        if (subtitleAd != null) {
            subtitleAd.setText(hideAdSummary());
        }
        if (subtitleName != null) {
            subtitleName.setText(displayName(prefs.getGreetingName(this)));
        }
        if (subtitleEvents != null) {
            subtitleEvents.setText(eventsSummary());
        }
        if (subtitleReminder != null) {
            subtitleReminder.setText(reminderSummary());
        }
        refreshBackupSummary();
        if (backupOverlay != null) {
            refreshBackupScreen();
        }
        refreshUpdateSubtitle();
        refreshAutostartRow();
        if (settingsFooter != null) {
            settingsFooter.setText("Npltz for Android \u00b7 " + appVersion());
        }
    }

    private void refreshBackupSummary() {
        if (subtitleBackup == null) {
            return;
        }
        if (!Prefs.supportsAutoBackup()) {
            subtitleBackup.setText(R.string.backup_summary_legacy);
        } else if (prefs.isAutoBackupEnabled()) {
            subtitleBackup.setText(getString(
                R.string.backup_summary_auto,
                NotificationScheduler.timeLabel(
                    this,
                    prefs.getBackupHour(),
                    prefs.getBackupMinute()
                )
            ));
        } else {
            subtitleBackup.setText(R.string.backup_summary_off);
        }
    }

    // miui autostart appop, not a public android constant.
    private static final int MIUI_OP_AUTO_START = 10008;

    private Integer miuiAutostartMode() {
        AppOpsManager ops = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        if (ops == null) {
            return null;
        }
        try {
            // the int op overload is hidden on newer sdk stubs, so call it
            // reflectively; miui devices still ship it.
            Method check = AppOpsManager.class.getMethod(
                "checkOpNoThrow",
                int.class,
                int.class,
                String.class
            );
            Object mode = check.invoke(
                ops,
                MIUI_OP_AUTO_START,
                Process.myUid(),
                getPackageName()
            );
            return (Integer) mode;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private void refreshAutostartRow() {
        if (subtitleAutostart == null || autostartHeader == null
            || autostartCard == null) {
            return;
        }
        Integer mode = miuiAutostartMode();
        settingsAutostartAvailable = mode != null;
        if (mode == null) {
            autostartHeader.setVisibility(View.GONE);
            autostartCard.setVisibility(View.GONE);
            if (settingsSearchOpen) {
                applySettingsFilter(settingsSearchInput.getText().toString());
            }
            return;
        }
        boolean allowed = mode == AppOpsManager.MODE_ALLOWED;
        subtitleAutostart.setText(
            getString(allowed ? R.string.autostart_on : R.string.autostart_off)
        );
    }

    private void openAutostartSettings() {
        Intent miui = new Intent();
        miui.setComponent(new ComponentName(
            "com.miui.securitycenter",
            "com.miui.permcenter.autostart.AutoStartManagementActivity"
        ));
        try {
            startActivity(miui);
            return;
        } catch (RuntimeException e) {
            // fall through to the app details page, it has the same toggle.
        }
        try {
            startActivity(new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName())
            ));
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.settings_not_found, Toast.LENGTH_SHORT).show();
        }
    }

    private void openToday() {
        suppressChromeAnimation = true;
        calendar.jumpToToday(false);
        NepaliDate today = calendar.getTodayBs();
        if (today != null) {
            showDaySheet(today.year, today.month, today.day);
        }
    }

    // ---------------------------------------------------------------- sheets

    private static final class Sheet {
        final BottomSheetDialog dialog;
        final View content;

        Sheet(BottomSheetDialog dialog, View content) {
            this.dialog = dialog;
            this.content = content;
        }
    }

    private Sheet sheet(int layoutRes) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View content = getLayoutInflater().inflate(layoutRes, null);
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        View handle = new View(this);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
            dp(36),
            dp(4)
        );
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.topMargin = dp(8);
        handleParams.bottomMargin = dp(2);
        handle.setLayoutParams(handleParams);
        handle.setBackgroundResource(R.drawable.bg_sheet_handle);
        wrapper.addView(handle);
        wrapper.addView(content, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dialog.setContentView(wrapper);
        Ui.applyTypography(wrapper);
        return new Sheet(dialog, wrapper);
    }

    private void applyDialogTypography(android.app.Dialog dialog) {
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        Ui.applyTypography(dialog.getWindow().getDecorView());
    }

    private android.app.Dialog showDialog(
        com.google.android.material.dialog.MaterialAlertDialogBuilder builder
    ) {
        android.app.Dialog dialog = builder.show();
        applyDialogTypography(dialog);
        return dialog;
    }

    private void showTimePicker(MaterialTimePicker picker, String tag) {
        picker.show(getSupportFragmentManager(), tag);
        getSupportFragmentManager().executePendingTransactions();
        android.app.Dialog dialog = picker.getDialog();
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        View decor = dialog.getWindow().getDecorView();
        Ui.applyTypography(decor);
        decor.post(() -> Ui.applyTypography(decor));
    }

    private void showSheet(Sheet sheet) {
        // expand before show() so the sheet does not slide twice (peek, then top).
        View parent = (View) sheet.content.getParent();
        if (parent != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(parent);
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
        sheet.dialog.show();
    }

    private void showKeyboard(Sheet sheet, EditText input) {
        Window window = sheet.dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            );
        }
        input.requestFocus();
    }

    private void showDaySheet(int year, int month, int day) {
        int days = CalendarLogic.daysInMonth(year, month);
        if (day < 1 || day > days) {
            day = 1;
        }
        NepaliDate selected = new NepaliDate(
            year,
            month,
            day,
            CalendarLogic.weekdayOfBs(year, month, day)
        );
        LocalDate ad = CalendarLogic.bsToAd(year, month, day);
        NepaliDate today = calendar.getTodayBs();
        boolean isToday = today != null
            && today.year == year && today.month == month && today.day == day;
        boolean isPast = ad != null && ad.isBefore(LocalDate.now());
        boolean ne = nepali;

        Sheet sheet = sheet(R.layout.sheet_day);
        TextView overline = sheet.content.findViewById(R.id.day_overline);
        TextView title = sheet.content.findViewById(R.id.day_title);
        TextView subtitle = sheet.content.findViewById(R.id.day_subtitle);

        overline.setText(isToday
            ? (ne ? "आज" : "TODAY")
            : (ne ? "छानिएको मिति" : "SELECTED DATE"));
        if (ne) {
            overline.setLetterSpacing(0f);
        }

        String titleText = CalendarLogic.monthName(month, ne) + " "
            + CalendarLogic.number(day, ne) + ", "
            + CalendarLogic.number(year, ne);
        title.setText(titleText);

        String weekday = CalendarLogic.dayName(selected.weekday, ne);
        String subtitleText = weekday;
        if (ad != null && !prefs.hideAdEverywhere()) {
            String adWeekday = ne ? null : CalendarLogic.adDayName(ad);
            subtitleText += " \u00b7 "
                + (adWeekday != null ? adWeekday + ", " : "")
                + CalendarLogic.adShort(ad, ne);
        }
        subtitle.setText(subtitleText);

        bindSpecialDay(sheet.content, month, day, ad, ne);

        final int eventYear = year;
        final int eventMonth = month;
        final int eventDay = day;
        List<EventStore.Event> dayEvents = EventStore.forDate(this, year, month, day);

        TextView eventsLabel = sheet.content.findViewById(R.id.day_events_label);
        TextView eventCount = sheet.content.findViewById(R.id.day_event_count);
        LinearLayout events = sheet.content.findViewById(R.id.day_events);
        MaterialCardView empty = sheet.content.findViewById(R.id.day_events_empty);
        TextView emptyText = sheet.content.findViewById(R.id.day_events_empty_text);
        MaterialButton addEvent = sheet.content.findViewById(R.id.day_add_event);

        eventsLabel.setText(ne ? "घटना र टिप्पणी" : "EVENTS & NOTES");
        if (ne) {
            eventsLabel.setLetterSpacing(0f);
        }
        eventCount.setText(dayEventCountLabel(dayEvents.size(), ne));

        addEvent.setOnClickListener(view -> {
            if (isPast) {
                showPastDateWarning();
                return;
            }
            sheet.dialog.dismiss();
            openEventEditor(eventYear, eventMonth, eventDay, null, false);
        });

        if (dayEvents.isEmpty()) {
            empty.setVisibility(View.VISIBLE);
            events.setVisibility(View.GONE);
            emptyText.setText(ne
                ? "त्यो दिनको लागि घटना वा टिप्पणी थप्न + थिच्नुहोस्।"
                : "Tap + to add an event or a note for this date.");
        } else {
            empty.setVisibility(View.GONE);
            events.setVisibility(View.VISIBLE);
            LayoutInflater inflater = LayoutInflater.from(this);
            for (EventStore.Event event : dayEvents) {
                View row = inflater.inflate(R.layout.item_day_event_row, events, false);
                ((TextView) row.findViewById(R.id.item_event_title)).setText(event.title);

                String meta = NotificationScheduler.timeLabel(this, event.hour, event.minute);
                if (!event.note.isEmpty()) {
                    meta += " \u00b7 " + event.note;
                }
                ((TextView) row.findViewById(R.id.item_event_meta)).setText(meta);
                row.findViewById(R.id.item_event_notified).setVisibility(
                    event.notified ? View.VISIBLE : View.GONE
                );

                row.setOnClickListener(view -> {
                    sheet.dialog.dismiss();
                    openEventEditor(eventYear, eventMonth, eventDay, event, false);
                });

                MaterialButton delete = row.findViewById(R.id.item_event_delete);
                delete.setOnClickListener(view -> {
                    EventNotifier.cancel(this, event);
                    EventStore.delete(this, event.id);
                    refreshEventCalendar();
                    Toast.makeText(
                        this,
                        ne ? "घटना मेटियो" : "Event deleted",
                        Toast.LENGTH_SHORT
                    ).show();

                    List<EventStore.Event> left = EventStore.forDate(
                        this,
                        eventYear,
                        eventMonth,
                        eventDay
                    );
                    eventCount.setText(dayEventCountLabel(left.size(), ne));
                    removeEventRow(events, row, () -> {
                        if (left.isEmpty()) {
                            emptyText.setText(ne
                                ? "त्यो दिनको लागि घटना वा टिप्पणी थप्न + थिच्नुहोस्।"
                                : "Tap + to add an event or a note for this date.");
                            events.setVisibility(View.GONE);
                            empty.setVisibility(View.VISIBLE);
                        }
                    });
                });

                events.addView(row);
            }
        }

        int daysLeft = days - day;
        int dayOfYear = CalendarLogic.dayOfYear(year, month, day);
        int yearDays = CalendarLogic.yearTotalDays(year);
        float fraction = yearDays > 0
            ? Math.min(1f, dayOfYear / (float) yearDays)
            : 0f;
        int percent = Math.round(fraction * 100);

        TextView meta = sheet.content.findViewById(R.id.day_meta);
        TextView percentView = sheet.content.findViewById(R.id.day_percent);
        LinearProgressIndicator progress = sheet.content.findViewById(R.id.day_progress);
        TextView footer = sheet.content.findViewById(R.id.day_footer);

        meta.setText(ne
            ? CalendarLogic.number(daysLeft, true) + " दिन बाँकी \u00b7 "
                + CalendarLogic.monthName(month, true)
            : daysLeft + (daysLeft == 1 ? " day" : " days")
                + " left in " + CalendarLogic.monthName(month));
        percentView.setText(ne
            ? CalendarLogic.number(0, true) + "%"
            : "0%");
        progress.setMax(1000);
        progress.setProgressCompat(0, false);

        int week = CalendarLogic.weekOfYear(year, month, day);
        int weeks = CalendarLogic.weeksInYear(year);
        footer.setText(ne
            ? "दिन " + CalendarLogic.number(dayOfYear, true)
                + " / " + CalendarLogic.number(yearDays, true)
                + " \u00b7 हप्ता " + CalendarLogic.number(week, true)
                + "/" + CalendarLogic.number(weeks, true)
            : "Day " + dayOfYear + " of " + yearDays
                + " \u00b7 Week " + week + "/" + weeks);

        MaterialButton goToday = sheet.content.findViewById(R.id.day_go_today);
        goToday.setVisibility(isToday ? View.GONE : View.VISIBLE);
        goToday.setOnClickListener(view -> {
            sheet.dialog.dismiss();
            suppressChromeAnimation = true;
            calendar.jumpToToday(false);
        });

        MaterialButton done = sheet.content.findViewById(R.id.day_done);
        done.setOnClickListener(view -> sheet.dialog.dismiss());

        showSheet(sheet);
        animateDayProgress(progress, percentView, percent, ne);
    }

    private void animateDayProgress(LinearProgressIndicator progress,
                                    TextView percentView, int targetPercent,
                                    boolean nepaliDigits) {
        progress.postOnAnimation(() -> {
            ValueAnimator animator = ValueAnimator.ofInt(0, targetPercent * 10);
            animator.setDuration(900L);
            animator.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
            animator.addUpdateListener(animation -> {
                int value = (int) animation.getAnimatedValue();
                progress.setProgressCompat(value, false);
                int shown = Math.round(value / 10f);
                percentView.setText(nepaliDigits
                    ? CalendarLogic.number(shown, true) + "%"
                    : shown + "%");
            });
            animator.start();
        });
    }

    private void bindSpecialDay(View content, int month, int day,
                                LocalDate ad, boolean ne) {
        MaterialCardView card = content.findViewById(R.id.day_special_card);
        ImageView icon = content.findViewById(R.id.day_special_icon);
        TextView overline = content.findViewById(R.id.day_special_overline);
        TextView title = content.findViewById(R.id.day_special_title);
        TextView date = content.findViewById(R.id.day_special_date);
        TextView greeting = content.findViewById(R.id.day_special_greeting);

        int iconRes;
        int accent;
        if (CalendarLogic.isNewYear(month, day)) {
            iconRes = R.drawable.ic_star;
            accent = theme.warning;
            overline.setText(ne ? "उत्सव" : "CELEBRATION");
            title.setText(ne ? "नयाँ वर्ष" : "Nepali New Year");
            greeting.setText(ne
                ? "शुभ नयाँ वर्ष!"
                : "Wishing you a bright new year.");
        } else if (ad != null && ad.getMonthValue() == 1 && ad.getDayOfMonth() == 1) {
            iconRes = R.drawable.ic_sparkles;
            accent = theme.secondary;
            overline.setText(ne ? "उत्सव" : "CELEBRATION");
            boolean hideAd = prefs.hideAdEverywhere();
            title.setText(ne
                ? hideAd
                    ? "नयाँ वर्ष"
                    : "नयाँ वर्ष " + CalendarLogic.number(ad.getYear(), true)
                : hideAd
                    ? "New Year"
                    : "New Year " + ad.getYear());
            greeting.setText(ne
                ? "नयाँ वर्षको हार्दिक शुभकामना!"
                : "A brand new year begins. Happy New Year!");
        } else if (CalendarLogic.isBirthday(month, day)) {
            iconRes = R.drawable.ic_cake;
            accent = theme.error;
            overline.setText(ne ? "उत्सव" : "CELEBRATION");
            title.setText(ne ? "डेभलपरको जन्मदिन" : "Developer's birthday");
            greeting.setText(ne
                ? "जन्मदिनको शुभकामना, हरि!"
                : "Happy birthday, Hari! Have a wonderful year.");
        } else {
            card.setVisibility(View.GONE);
            return;
        }

        if (ne) {
            overline.setLetterSpacing(0f);
        }
        String specialDate = CalendarLogic.monthName(month, ne) + " "
            + CalendarLogic.number(day, ne);
        if (ad != null && !prefs.hideAdEverywhere()) {
            specialDate += " \u00b7 " + CalendarLogic.adShort(ad, ne);
        }

        card.setVisibility(View.VISIBLE);
        icon.setImageResource(iconRes);
        icon.setImageTintList(ColorStateList.valueOf(accent));
        overline.setTextColor(accent);
        date.setText(specialDate);
        greeting.setTextColor(accent);
    }

    private void showPastDateWarning() {
        boolean ne = nepali;
        showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(ne ? "यहाँ घटना थप्न सकिँदैन" : "Can't add events here")
            .setMessage(ne
                ? "बितिसकेका दिनहरूमा घटना थप्न सकिँदैन। यो आज र आउँदो दिनहरूको "
                    + "लागि मात्र काम गर्छ।"
                : "Events can't be added to a day that has already passed. "
                    + "They work only for today and upcoming days.")
            .setPositiveButton(ne ? "ठीक छ" : "OK", null));
    }

    private void removeEventRow(LinearLayout container, View row, Runnable afterRemoved) {
        if (row.getParent() != container) {
            return;
        }
        View delete = row.findViewById(R.id.item_event_delete);
        if (delete != null) {
            delete.setEnabled(false);
        }
        row.setEnabled(false);
        row.setClickable(false);
        row.animate()
            .alpha(0f)
            .setDuration(160L)
            .setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f))
            .withEndAction(() -> collapseEventRow(container, row, afterRemoved))
            .start();
    }

    private void collapseEventRow(LinearLayout container, View row, Runnable afterRemoved) {
        ViewGroup.LayoutParams current = row.getLayoutParams();
        if (!(current instanceof LinearLayout.LayoutParams) || row.getHeight() <= 0) {
            finishEventRowRemoval(container, row, afterRemoved);
            return;
        }
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) current;
        int startHeight = row.getHeight();
        int startTop = params.topMargin;
        int startBottom = params.bottomMargin;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(220L);
        animator.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
        animator.addUpdateListener(animation -> {
            float remain = 1f - (float) animation.getAnimatedValue();
            params.height = Math.round(startHeight * remain);
            params.topMargin = Math.round(startTop * remain);
            params.bottomMargin = Math.round(startBottom * remain);
            row.setLayoutParams(params);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                finishEventRowRemoval(container, row, afterRemoved);
            }
        });
        animator.start();
    }

    private void finishEventRowRemoval(LinearLayout container, View row, Runnable afterRemoved) {
        container.removeView(row);
        if (afterRemoved != null) {
            afterRemoved.run();
        }
    }

    private String dayEventCountLabel(int count, boolean ne) {
        if (count == 0) {
            return ne ? "अझै केही थप्नुहोस्" : "Nothing planned yet";
        }
        if (ne) {
            return CalendarLogic.number(count, true) + " सञ्चित";
        }
        return count + (count == 1 ? " saved item" : " saved items");
    }

    private void openEventEditor(int year, int month, int day, EventStore.Event existing,
                                 boolean returnToSettings) {
        boolean editing = existing != null;
        boolean ne = nepali;
        LocalDate ad = CalendarLogic.bsToAd(year, month, day);
        if (!editing && ad != null && ad.isBefore(LocalDate.now())) {
            showPastDateWarning();
            return;
        }

        Sheet sheet = sheet(R.layout.sheet_event);
        TextView overline = sheet.content.findViewById(R.id.event_overline);
        TextView title = sheet.content.findViewById(R.id.event_title);
        TextView subtitle = sheet.content.findViewById(R.id.event_subtitle);
        TextInputLayout titleLayout = sheet.content.findViewById(R.id.event_title_input);
        EditText titleInput = sheet.content.findViewById(R.id.event_title_edit);
        TextInputLayout noteLayout = sheet.content.findViewById(R.id.event_note_input);
        EditText noteInput = sheet.content.findViewById(R.id.event_note_edit);
        TextView timeLabel = sheet.content.findViewById(R.id.event_time_label);
        MaterialCardView timeRow = sheet.content.findViewById(R.id.event_time_row);
        TextView timeValue = sheet.content.findViewById(R.id.event_time_value);
        MaterialCardView dateRow = sheet.content.findViewById(R.id.event_date_row);
        TextView dateValue = sheet.content.findViewById(R.id.event_date_value);
        MaterialButton delete = sheet.content.findViewById(R.id.event_delete);
        MaterialButton cancel = sheet.content.findViewById(R.id.event_cancel);
        MaterialButton save = sheet.content.findViewById(R.id.event_save);

        overline.setText(editing
            ? (ne ? "घटना सम्पादन" : "EDIT EVENT")
            : (ne ? "नयाँ घटना" : "NEW EVENT"));
        if (ne) {
            overline.setLetterSpacing(0f);
        }
        title.setText(editing
            ? (ne ? "घटना सम्पादन गर्नुहोस्" : "Edit event")
            : (ne ? "घटना थप्नुहोस्" : "New event"));

        final int[] date = new int[] { year, month, day };
        Runnable renderDate = () -> {
            String dateTitle = CalendarLogic.monthName(date[1], ne) + " "
                + CalendarLogic.number(date[2], ne) + ", "
                + CalendarLogic.number(date[0], ne);
            String dateSubtitle = dateTitle;
            LocalDate selectedAd = CalendarLogic.bsToAd(date[0], date[1], date[2]);
            if (selectedAd != null && !prefs.hideAdEverywhere()) {
                dateSubtitle += " \u00b7 " + CalendarLogic.adShort(selectedAd, ne);
            }
            subtitle.setText(dateSubtitle);
            dateValue.setText(dateTitle);
        };
        renderDate.run();
        dateRow.setOnClickListener(view -> pickEventDate(
            date[0],
            date[1],
            date[2],
            (pickedYear, pickedMonth, pickedDay) -> {
                date[0] = pickedYear;
                date[1] = pickedMonth;
                date[2] = pickedDay;
                renderDate.run();
            }
        ));
        timeLabel.setText(ne ? "समय" : "TIME");

        titleLayout.setHint(ne ? "शीर्षक" : "Title");
        noteLayout.setHint(ne ? "टिप्पणी (वैकल्पिक)" : "Note (optional)");
        titleInput.setFilters(new InputFilter[] {
            new InputFilter.LengthFilter(EventStore.MAX_TITLE)
        });
        noteInput.setFilters(new InputFilter[] {
            new InputFilter.LengthFilter(EventStore.MAX_NOTE)
        });

        if (editing) {
            titleInput.setText(existing.title);
            titleInput.setSelection(titleInput.getText().length());
            noteInput.setText(existing.note);
        }

        final int[] when = new int[] {
            editing ? existing.hour : defaultEventHour(year, month, day),
            editing ? existing.minute : defaultEventMinute(year, month, day)
        };
        timeValue.setText(NotificationScheduler.timeLabel(this, when[0], when[1]));

        timeRow.setOnClickListener(view -> {
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(prefs.isClock24Hour()
                    ? TimeFormat.CLOCK_24H
                    : TimeFormat.CLOCK_12H)
                .setHour(when[0])
                .setMinute(when[1])
                .setTitleText(ne ? "घटना समय" : "Event time")
                .build();
            picker.addOnPositiveButtonClickListener(done -> {
                when[0] = picker.getHour();
                when[1] = picker.getMinute();
                timeValue.setText(NotificationScheduler.timeLabel(
                    this,
                    when[0],
                    when[1]
                ));
            });
            showTimePicker(picker, "event-time");
        });

        delete.setVisibility(editing ? View.VISIBLE : View.GONE);
        delete.setOnClickListener(view -> {
            EventNotifier.cancel(this, existing);
            EventStore.delete(this, existing.id);
            refreshEventCalendar();
            Toast.makeText(
                this,
                ne ? "घटना मेटियो" : "Event deleted",
                Toast.LENGTH_SHORT
            ).show();
            sheet.dialog.dismiss();
            postAfterSheet(returnToSettings, year, month, day);
        });

        cancel.setOnClickListener(view -> sheet.dialog.dismiss());
        save.setOnClickListener(view -> {
            LocalDate pickedAd = CalendarLogic.bsToAd(date[0], date[1], date[2]);
            if (!editing && pickedAd != null && pickedAd.isBefore(LocalDate.now())) {
                showPastDateWarning();
                return;
            }
            String eventTitle = titleInput.getText().toString().trim();
            if (eventTitle.isEmpty()) {
                titleLayout.setError(ne
                    ? "शीर्षक लेख्नुहोस्"
                    : "Add a title");
                titleInput.requestFocus();
                return;
            }
            titleLayout.setError(null);
            String note = noteInput.getText().toString().trim();
            boolean timeChanged = existing != null
                && (existing.hour != when[0] || existing.minute != when[1]);
            boolean dateChanged = existing != null
                && (existing.year != date[0]
                    || existing.month != date[1]
                    || existing.day != date[2]);
            EventStore.Event event = existing;
            if (event == null) {
                event = new EventStore.Event(
                    0,
                    date[0],
                    date[1],
                    date[2],
                    when[0],
                    when[1],
                    eventTitle,
                    note
                );
            } else {
                event.title = eventTitle;
                event.note = note;
                event.year = date[0];
                event.month = date[1];
                event.day = date[2];
                event.hour = when[0];
                event.minute = when[1];
            }
            if (timeChanged || dateChanged) {
                event.notified = false;
            }
            EventStore.Event saved = EventStore.save(this, event);
            if (saved == null) {
                Toast.makeText(
                    this,
                    ne ? "घटना सुरक्षित गर्न सकिएन" : "Could not save this event",
                    Toast.LENGTH_SHORT
                ).show();
                return;
            }
            if (editing) {
                EventNotifier.cancel(this, existing);
            }
            boolean armed = EventNotifier.schedule(this, saved);
            if (!EventNotifier.canNotify(this)) {
                requestNotificationPermission();
            }
            refreshEventCalendar();
            Toast.makeText(
                this,
                armed
                    ? (ne
                        ? "घटना सुरक्षित \u00b7 सूचना सेट भयो"
                        : "Event saved \u00b7 reminder set")
                    : (ne ? "घटना सुरक्षित" : "Event saved"),
                Toast.LENGTH_SHORT
            ).show();
            sheet.dialog.dismiss();
            postAfterSheet(returnToSettings, date[0], date[1], date[2]);
        });

        showSheet(sheet);
        showKeyboard(sheet, titleInput);
    }

    private void pickEventDate(int year, int month, int day, DatePicked callback) {
        View content = getLayoutInflater().inflate(R.layout.dialog_date_picker, null);
        NumberPicker yearPicker = content.findViewById(R.id.picker_year);
        NumberPicker monthPicker = content.findViewById(R.id.picker_month);
        NumberPicker dayPicker = content.findViewById(R.id.picker_day);

        yearPicker.setMinValue(CalendarLogic.BS_EPOCH_YEAR);
        yearPicker.setMaxValue(CalendarLogic.BS_MAX_YEAR);
        yearPicker.setValue(year);
        yearPicker.setWrapSelectorWheel(false);
        yearPicker.setFormatter(value -> CalendarLogic.number(value, nepali));

        String[] monthNames = new String[12];
        for (int i = 0; i < monthNames.length; i++) {
            monthNames[i] = CalendarLogic.monthName(i + 1, nepali);
        }
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setDisplayedValues(monthNames);
        monthPicker.setValue(month);
        monthPicker.setWrapSelectorWheel(true);

        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(Math.max(1, CalendarLogic.daysInMonth(year, month)));
        dayPicker.setValue(Math.min(day, dayPicker.getMaxValue()));
        dayPicker.setWrapSelectorWheel(true);
        dayPicker.setFormatter(value -> CalendarLogic.number(value, nepali));

        NumberPicker.OnValueChangeListener listener = (picker, oldValue, newValue) -> {
            int max = CalendarLogic.daysInMonth(
                yearPicker.getValue(),
                monthPicker.getValue()
            );
            max = Math.max(1, max);
            int current = dayPicker.getValue();
            dayPicker.setMaxValue(max);
            if (current > max) {
                dayPicker.setValue(max);
            }
        };
        yearPicker.setOnValueChangedListener(listener);
        monthPicker.setOnValueChangedListener(listener);

        showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.choose_date)
            .setView(content)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.done, (dialog, which) -> callback.onDate(
                yearPicker.getValue(),
                monthPicker.getValue(),
                dayPicker.getValue()
            )));
    }

    private interface DatePicked {
        void onDate(int year, int month, int day);
    }

    private void postAfterSheet(boolean returnToSettings, int year, int month, int day) {
        Runnable action = returnToSettings
            ? this::openEventsSheet
            : () -> showDaySheet(year, month, day);
        if (rootView != null) {
            rootView.post(action);
        } else {
            action.run();
        }
    }

    private int defaultEventHour(int year, int month, int day) {
        NepaliDate today = calendar != null ? calendar.getTodayBs() : CalendarLogic.todayBs();
        if (today != null && today.year == year && today.month == month && today.day == day) {
            int minutes = ZonedDateTime.now().getHour() * 60 + ZonedDateTime.now().getMinute();
            minutes = ((minutes / 30) + 1) * 30;
            if (minutes >= 24 * 60) {
                minutes = 23 * 60 + 59;
            }
            return minutes / 60;
        }
        return 9;
    }

    private int defaultEventMinute(int year, int month, int day) {
        NepaliDate today = calendar != null ? calendar.getTodayBs() : CalendarLogic.todayBs();
        if (today != null && today.year == year && today.month == month && today.day == day) {
            int minutes = ZonedDateTime.now().getHour() * 60 + ZonedDateTime.now().getMinute();
            minutes = ((minutes / 30) + 1) * 30;
            if (minutes >= 24 * 60) {
                minutes = 23 * 60 + 59;
            }
            return minutes % 60;
        }
        return 0;
    }

    private void openEventsSheet() {
        Sheet sheet = sheet(R.layout.sheet_events);
        ((TextView) sheet.content.findViewById(R.id.events_title)).setText(
            nepali ? "घटना र टिप्पणी" : "Events & notes"
        );
        MaterialButton done = sheet.content.findViewById(R.id.events_done);
        done.setOnClickListener(view -> sheet.dialog.dismiss());
        bindEventsSheet(sheet);
        showSheet(sheet);
    }

    private void bindEventsSheet(Sheet sheet) {
        boolean ne = nepali;
        TextView summary = sheet.content.findViewById(R.id.events_summary);
        MaterialCardView empty = sheet.content.findViewById(R.id.events_empty);
        TextView emptyText = sheet.content.findViewById(R.id.events_empty_text);
        LinearLayout list = sheet.content.findViewById(R.id.events_list);

        list.removeAllViews();

        List<EventStore.Event> all = EventStore.all(this);
        long now = System.currentTimeMillis();
        List<EventStore.Event> upcoming = new ArrayList<>();
        List<EventStore.Event> past = new ArrayList<>();
        for (EventStore.Event event : all) {
            if (EventNotifier.triggerMillis(event) > now) {
                upcoming.add(event);
            } else {
                past.add(event);
            }
        }

        summary.setText(all.isEmpty()
            ? (ne ? "अझै केही थपिएको छैन" : "Nothing saved yet")
            : (ne
                ? (upcoming.isEmpty()
                    ? CalendarLogic.number(past.size(), true) + " सम्पन्न"
                    : CalendarLogic.number(upcoming.size(), true) + " आउँदा"
                        + (past.isEmpty()
                            ? ""
                            : " \u00b7 " + CalendarLogic.number(past.size(), true)
                                + " सम्पन्न"))
                : (upcoming.isEmpty()
                    ? past.size() + " done"
                    : upcoming.size() + " upcoming"
                        + (past.isEmpty() ? "" : " \u00b7 " + past.size() + " done"))));

        if (all.isEmpty()) {
            empty.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
            emptyText.setText(ne
                ? "पात्रोबाट दिन छानेर + थिच्नुहोस्।"
                : "Open a date on the calendar and tap + to add one.");
        } else {
            empty.setVisibility(View.GONE);
            list.setVisibility(View.VISIBLE);
            if (!upcoming.isEmpty()) {
                addEventGroup(sheet, ne ? "आउँदा" : "UPCOMING", upcoming);
            }
            if (!past.isEmpty()) {
                Collections.reverse(past);
                addEventGroup(sheet, ne ? "पहिले" : "PAST", past);
            }
        }
    }

    private void addEventGroup(Sheet sheet, String label, List<EventStore.Event> events) {
        boolean ne = nepali;
        LinearLayout list = sheet.content.findViewById(R.id.events_list);

        MaterialTextView section = new MaterialTextView(this);
        section.setText(label);
        androidx.core.widget.TextViewCompat.setTextAppearance(
            section,
            R.style.TextAppearance_Npltz_Overline
        );
        if (ne) {
            section.setLetterSpacing(0f);
        }
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sectionParams.topMargin = dp(18);
        list.addView(section, sectionParams);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (EventStore.Event event : events) {
            View row = inflater.inflate(R.layout.item_event_row, list, false);
            TextView dayView = row.findViewById(R.id.item_event_day);
            dayView.setText(CalendarLogic.number(event.day, ne));
            ((TextView) row.findViewById(R.id.item_event_title)).setText(event.title);

            String date = CalendarLogic.monthName(event.month, ne) + " "
                + CalendarLogic.number(event.day, ne) + ", "
                + CalendarLogic.number(event.year, ne);
            ((TextView) row.findViewById(R.id.item_event_meta)).setText(
                date + " \u00b7 "
                    + NotificationScheduler.timeLabel(this, event.hour, event.minute)
            );

            TextView note = row.findViewById(R.id.item_event_note);
            if (event.note.isEmpty()) {
                note.setVisibility(View.GONE);
            } else {
                note.setVisibility(View.VISIBLE);
                note.setText(event.note);
            }

            row.findViewById(R.id.item_event_notified).setVisibility(
                event.notified ? View.VISIBLE : View.GONE
            );

            row.setOnClickListener(view -> {
                sheet.dialog.dismiss();
                if (rootView != null) {
                    rootView.post(() -> openEventEditor(
                        event.year,
                        event.month,
                        event.day,
                        event,
                        true
                    ));
                }
            });

            MaterialButton delete = row.findViewById(R.id.item_event_delete);
            delete.setOnClickListener(view -> {
                EventNotifier.cancel(this, event);
                EventStore.delete(this, event.id);
                refreshEventCalendar();
                Toast.makeText(
                    this,
                    ne ? "घटना मेटियो" : "Event deleted",
                    Toast.LENGTH_SHORT
                ).show();
                removeEventRow(list, row, () -> bindEventsSheet(sheet));
            });

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowParams.topMargin = dp(10);
            list.addView(row, rowParams);
        }
    }

    private void refreshEventCalendar() {
        eventDays.clear();
        eventDays.addAll(EventStore.dayKeys(this));
        if (calendar != null) {
            calendar.invalidate();
        }
        refreshSummaries();
        refreshHomeDashboard();
    }

    private String eventsSummary() {
        List<EventStore.Event> all = EventStore.all(this);
        if (all.isEmpty()) {
            return nepali ? "अहिलेसम्म कार्यक्रम छैन" : "No events yet";
        }
        long now = System.currentTimeMillis();
        int upcoming = 0;
        for (EventStore.Event event : all) {
            if (EventNotifier.triggerMillis(event) > now) {
                upcoming++;
            }
        }
        if (upcoming > 0) {
            if (nepali) {
                return CalendarLogic.number(upcoming, true) + " आउँदैछ · "
                    + CalendarLogic.number(all.size(), true) + " जम्मा";
            }
            return upcoming + " upcoming \u00b7 " + all.size() + " total";
        }
        return nepali
            ? CalendarLogic.number(all.size(), true) + " सम्पन्न"
            : all.size() + " done";
    }

    // ---------------------------------------------------------- page motion

    private View[] homePageViews() {
        return new View[] { appBar, homeRefresh, addEventButton };
    }

    private View[] settingsUnderlay() {
        if (settingsOverlay != null && settingsOpen) {
            return new View[] { settingsOverlay };
        }
        return homePageViews();
    }

    private View[] introUnderlay() {
        if (introReplay && aboutOverlay != null) {
            return new View[] { aboutOverlay };
        }
        return homePageViews();
    }

    private void showPage(View page, boolean animate, View... underlays) {
        if (page == null) {
            return;
        }
        page.animate().cancel();
        page.animate().withEndAction(null);
        for (View underlay : underlays) {
            if (underlay != null) {
                underlay.animate().cancel();
            }
        }
        page.setVisibility(View.VISIBLE);
        page.bringToFront();
        int width = page.getWidth();
        if (width <= 0 && rootView != null) {
            width = rootView.getWidth();
        }
        if (!animate || width <= 0) {
            page.setTranslationX(0f);
            page.setTranslationY(0f);
            page.setAlpha(1f);
            for (View underlay : underlays) {
                if (underlay != null) {
                    underlay.setTranslationX(0f);
                    underlay.setAlpha(1f);
                }
            }
            return;
        }
        float shift = Math.min(dp(56), width * 0.12f);
        page.setTranslationY(0f);
        page.setTranslationX(width);
        page.setAlpha(1f);
        page.animate()
            .translationX(0f)
            .setDuration(PAGE_ENTER_DURATION)
            .setInterpolator(PAGE_ENTER_INTERPOLATOR)
            .withLayer()
            .start();
        for (View underlay : underlays) {
            if (underlay == null) {
                continue;
            }
            underlay.animate()
                .translationX(-shift)
                .alpha(0.55f)
                .setDuration(PAGE_ENTER_DURATION)
                .setInterpolator(PAGE_ENTER_INTERPOLATOR)
                .withLayer()
                .start();
        }
    }

    private void hidePage(
        View page,
        boolean animate,
        Runnable onHidden,
        View... underlays
    ) {
        if (page == null) {
            if (onHidden != null) {
                onHidden.run();
            }
            return;
        }
        page.animate().cancel();
        page.animate().withEndAction(null);
        for (View underlay : underlays) {
            if (underlay != null) {
                underlay.animate().cancel();
            }
        }
        int width = page.getWidth();
        if (width <= 0 && rootView != null) {
            width = rootView.getWidth();
        }
        if (!animate || width <= 0) {
            page.setVisibility(View.GONE);
            page.setTranslationX(0f);
            page.setTranslationY(0f);
            page.setAlpha(1f);
            for (View underlay : underlays) {
                if (underlay != null) {
                    underlay.setTranslationX(0f);
                    underlay.setAlpha(1f);
                }
            }
            if (onHidden != null) {
                onHidden.run();
            }
            return;
        }
        page.animate()
            .translationX(width)
            .setDuration(PAGE_EXIT_DURATION)
            .setInterpolator(PAGE_EXIT_INTERPOLATOR)
            .withLayer()
            .withEndAction(() -> {
                page.setVisibility(View.GONE);
                page.setTranslationX(0f);
                page.setAlpha(1f);
                if (onHidden != null) {
                    onHidden.run();
                }
            })
            .start();
        for (View underlay : underlays) {
            if (underlay == null) {
                continue;
            }
            underlay.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(PAGE_EXIT_DURATION)
                .setInterpolator(PAGE_ENTER_INTERPOLATOR)
                .withLayer()
                .start();
        }
    }

    // -------------------------------------------------------------- settings

    private void openSettings() {
        openSettings(true);
    }

    private void openSettings(boolean animate) {
        if (settingsHost == null) {
            return;
        }
        ensureSettings();
        if (settingsOverlay == null) {
            return;
        }
        settingsOpen = true;
        refreshSummaries();
        settingsHost.setVisibility(View.VISIBLE);
        showPage(settingsOverlay, animate, homePageViews());
    }

    private void closeSettings() {
        if (settingsOverlay == null) {
            return;
        }
        if (settingsSearchOpen) {
            resetSettingsSearch();
        }
        settingsOpen = false;
        hidePage(settingsOverlay, true, () -> {
            if (!settingsOpen && settingsHost != null) {
                settingsHost.setVisibility(View.GONE);
            }
        }, homePageViews());
    }

    private String reminderSummary() {
        if (!prefs.isNotifyEnabled()) {
            return nepali ? "बन्द" : "Off";
        }
        return (nepali ? "चालु \u00b7 " : "On \u00b7 ") + NotificationScheduler.timeLabel(
            this,
            prefs.getNotifyHour(),
            prefs.getNotifyMinute()
        );
    }

    private void openNameDialog() {
        boolean ne = nepali;
        Sheet sheet = sheet(R.layout.sheet_name);
        TextInputLayout inputLayout = sheet.content.findViewById(R.id.name_input);
        EditText input = sheet.content.findViewById(R.id.name_edit);
        MaterialButton cancel = sheet.content.findViewById(R.id.name_cancel);
        MaterialButton save = sheet.content.findViewById(R.id.name_save);

        inputLayout.setHint(ne ? "तपाईंको नाम" : "Your name");
        input.setText(prefs.getSavedGreetingName());
        input.setHint(displayName(prefs.getSystemGreetingName(this)));
        input.setSelection(input.getText().length());

        cancel.setOnClickListener(view -> sheet.dialog.dismiss());
        save.setOnClickListener(view -> saveGreetingName(input, sheet));
        input.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                saveGreetingName(input, sheet);
                return true;
            }
            return false;
        });

        showSheet(sheet);
        showKeyboard(sheet, input);
    }

    private void saveGreetingName(EditText input, Sheet sheet) {
        prefs.setGreetingName(input.getText().toString());
        refreshSummaries();
        refreshToolbarTitle();
        sheet.dialog.dismiss();
        GreetingWidgetSupport.refreshAll(this);
        Toast.makeText(this, R.string.name_updated, Toast.LENGTH_SHORT).show();
    }

    private void bindSearchBar() {
        if (searchBar == null) {
            return;
        }
        SpannableStringBuilder hint = new SpannableStringBuilder(
            getString(R.string.search_dates)
        );
        hint.append("  ");
        int formatStart = hint.length();
        hint.append(getString(R.string.search_formats));
        hint.setSpan(
            new RelativeSizeSpan(0.68f),
            formatStart,
            hint.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        searchInput.setHint(hint);
        searchBack.setOnClickListener(view -> closeSearch());
        searchClear.setOnClickListener(view -> {
            searchInput.setText("");
            searchInput.requestFocus();
        });
        searchSubmit.setOnClickListener(view -> submitSearch());
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                updateSearchState();
            }
        });
        searchInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                submitSearch();
                return true;
            }
            return false;
        });
    }

    private void openSearch() {
        if (searchBar == null || searchOpen) {
            return;
        }
        searchOpen = true;
        searchBar.animate().cancel();
        toolbar.animate().cancel();
        searchBar.setAlpha(1f);
        searchBar.setScaleX(1f);
        toolbar.setVisibility(View.VISIBLE);
        toolbar.setAlpha(1f);
        searchBar.setVisibility(View.VISIBLE);
        searchBar.setPivotX(0f);
        searchBar.setPivotY(dp(27));
        searchBar.setAlpha(0f);
        searchBar.setScaleX(0.45f);
        searchBar.animate()
            .alpha(1f)
            .scaleX(1f)
            .setDuration(260L)
            .setInterpolator(PAGE_ENTER_INTERPOLATOR)
            .withLayer()
            .start();
        toolbar.animate()
            .alpha(0f)
            .setDuration(120L)
            .withEndAction(() -> {
                if (searchOpen) {
                    toolbar.setVisibility(View.INVISIBLE);
                    toolbar.setAlpha(1f);
                }
            })
            .start();
        updateSearchState();
        searchInput.requestFocus();
        searchInput.setSelection(searchInput.getText().length());
        searchInput.postDelayed(() -> {
            if (!searchOpen) {
                return;
            }
            InputMethodManager manager = (InputMethodManager) getSystemService(
                Context.INPUT_METHOD_SERVICE
            );
            if (manager != null) {
                manager.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
            }
        }, 180L);
    }

    private void closeSearch() {
        if (searchBar == null || !searchOpen) {
            return;
        }
        searchOpen = false;
        InputMethodManager manager = (InputMethodManager) getSystemService(
            Context.INPUT_METHOD_SERVICE
        );
        if (manager != null && searchInput.getWindowToken() != null) {
            manager.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
        searchInput.clearFocus();
        searchBar.animate().cancel();
        toolbar.animate().cancel();
        toolbar.setVisibility(View.VISIBLE);
        toolbar.setAlpha(0f);
        toolbar.animate()
            .alpha(1f)
            .setDuration(220L)
            .setInterpolator(PAGE_ENTER_INTERPOLATOR)
            .start();
        searchBar.animate()
            .alpha(0f)
            .scaleX(0.45f)
            .setDuration(200L)
            .setInterpolator(PAGE_EXIT_INTERPOLATOR)
            .withLayer()
            .withEndAction(() -> {
                if (!searchOpen) {
                    searchBar.setVisibility(View.GONE);
                    searchBar.setAlpha(1f);
                    searchBar.setScaleX(1f);
                }
            })
            .start();
    }

    private void updateSearchState() {
        if (searchInput == null || searchClear == null || searchSubmit == null) {
            return;
        }
        String raw = searchInput.getText().toString();
        boolean empty = raw.trim().isEmpty();
        GotoResult result = resolveGoto(raw);
        boolean ready = !empty && result.valid;
        searchClear.setVisibility(empty ? View.GONE : View.VISIBLE);
        searchSubmit.setEnabled(ready);
        searchSubmit.setAlpha(ready ? 1f : 0.35f);
    }

    private void submitSearch() {
        if (searchInput == null || calendar == null) {
            return;
        }
        String raw = searchInput.getText().toString();
        if (raw.trim().isEmpty()) {
            return;
        }
        GotoResult result = resolveGoto(raw);
        if (!result.valid) {
            Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show();
            return;
        }
        if (result.day > 0) {
            calendar.goTo(result.year, result.month, result.day);
        } else if (result.month > 0) {
            calendar.goTo(result.year, result.month, 1);
        } else {
            calendar.goTo(result.year, 1, 1);
        }
        closeSearch();
    }

    private GotoResult resolveGoto(String raw) {
        String value = raw == null ? "" : raw.trim()
            .replace('/', '-')
            .replace('.', '-')
            .replace(' ', '-');
        if (value.isEmpty()) {
            return GotoResult.invalid(
                nepali ? "वर्षबाट सुरु गर्नुहोस्।" : "Start with a year."
            );
        }

        String[] parts = value.split("-");
        if (parts.length < 1 || parts.length > 3) {
            return GotoResult.invalid(
                nepali
                    ? "YYYY, YYYY-MM वा YYYY-MM-DD प्रयोग गर्नुहोस्।"
                    : "Use YYYY, YYYY-MM or YYYY-MM-DD."
            );
        }

        int year;
        int month = 0;
        int day = 0;
        try {
            year = Integer.parseInt(parts[0]);
            if (parts.length >= 2) {
                month = Integer.parseInt(parts[1]);
            }
            if (parts.length == 3) {
                day = Integer.parseInt(parts[2]);
            }
        } catch (NumberFormatException exception) {
            return GotoResult.invalid(
                nepali
                    ? "अंक मात्र प्रयोग गर्नुहोस्, जस्तै 2083 वा 2083-07।"
                    : "Use numbers only, for example 2083 or 2083-07."
            );
        }

        if (year < CalendarLogic.BS_EPOCH_YEAR || year > CalendarLogic.BS_MAX_YEAR) {
            return GotoResult.invalid(
                nepali
                    ? "वर्ष " + CalendarLogic.BS_EPOCH_YEAR + "-"
                        + CalendarLogic.BS_MAX_YEAR + " वि.सं. हुनुपर्छ।"
                    : "Year must be " + CalendarLogic.BS_EPOCH_YEAR + "-"
                        + CalendarLogic.BS_MAX_YEAR + " BS."
            );
        }

        if (parts.length == 1) {
            return new GotoResult(true, year, 0, 0, null);
        }

        if (month < 1 || month > 12) {
            return GotoResult.invalid(
                nepali
                    ? "महिना 1 (बैशाख) देखि 12 (चैत) सम्म हुनुपर्छ।"
                    : "Month must be 1 (Baisakh) to 12 (Chaitra)."
            );
        }

        if (parts.length == 2) {
            return new GotoResult(true, year, month, 0, null);
        }

        int days = CalendarLogic.daysInMonth(year, month);
        if (day < 1 || day > days) {
            return GotoResult.invalid(
                nepali
                    ? CalendarLogic.monthName(month, true) + " "
                        + CalendarLogic.number(year, true) + " मा "
                        + CalendarLogic.number(days, true) + " दिन छन्।"
                    : CalendarLogic.monthName(month) + " " + year + " has " + days + " days."
            );
        }
        return new GotoResult(true, year, month, day, null);
    }

    private static final class GotoResult {
        final boolean valid;
        final int year;
        final int month;
        final int day;
        final String error;

        GotoResult(boolean valid, int year, int month, int day, String error) {
            this.valid = valid;
            this.year = year;
            this.month = month;
            this.day = day;
            this.error = error;
        }

        static GotoResult invalid(String error) {
            return new GotoResult(false, 0, 0, 0, error);
        }
    }

    // ---------------------------------------------------- theme / size

    private Sheet openOptionsSheet(String overline, String title, String subtitle) {
        Sheet sheet = sheet(R.layout.sheet_options);
        ((TextView) sheet.content.findViewById(R.id.options_overline)).setText(overline);
        ((TextView) sheet.content.findViewById(R.id.options_title)).setText(title);
        ((TextView) sheet.content.findViewById(R.id.options_subtitle)).setText(subtitle);
        return sheet;
    }

    private void openThemeSheet() {
        Sheet sheet = openOptionsSheet(
            getString(R.string.appearance),
            getString(R.string.theme),
            getString(R.string.appearance_subtitle)
        );
        LinearLayout list = sheet.content.findViewById(R.id.options_list);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Theme option : Theme.ALL) {
            View row = inflater.inflate(R.layout.item_theme_row, list, false);
            boolean active = option.key.equals(theme.key);

            tintSwatch(row.findViewById(R.id.swatch_primary), option.primary);
            tintSwatch(row.findViewById(R.id.swatch_secondary), option.secondary);
            tintSwatch(row.findViewById(R.id.swatch_warning), option.warning);
            tintSwatch(row.findViewById(R.id.swatch_error), option.error);

            ((TextView) row.findViewById(R.id.option_name)).setText(option.displayName);
            TextView subtitle = row.findViewById(R.id.option_subtitle);
            if (option.key.equals(Theme.LIGHT.key)) {
                subtitle.setVisibility(View.VISIBLE);
                subtitle.setText(R.string.not_recommended);
            } else {
                subtitle.setVisibility(View.GONE);
            }
            row.findViewById(R.id.option_check).setVisibility(
                active ? View.VISIBLE : View.GONE
            );

            row.setOnClickListener(view -> {
                sheet.dialog.dismiss();
                applyTheme(option);
            });
            list.addView(row);
        }

        showSheet(sheet);
    }

    private void tintSwatch(View view, int color) {
        ViewCompat.setBackgroundTintList(view, ColorStateList.valueOf(color));
    }

    private void openIconSheet() {
        Sheet sheet = openOptionsSheet(
            getString(R.string.appearance),
            getString(R.string.app_icon),
            getString(R.string.app_icon_subtitle)
        );
        LinearLayout list = sheet.content.findViewById(R.id.options_list);
        LayoutInflater inflater = LayoutInflater.from(this);
        AppIcon current = AppIcon.byKey(prefs.getAppIcon());

        for (AppIcon option : AppIcon.ALL) {
            View row = inflater.inflate(R.layout.item_icon_row, list, false);
            ImageView preview = row.findViewById(R.id.option_icon);
            preview.setImageResource(option.previewRes);
            ((TextView) row.findViewById(R.id.option_name)).setText(option.nameRes);
            ((TextView) row.findViewById(R.id.option_subtitle)).setText(option.subtitleRes);
            row.findViewById(R.id.option_check).setVisibility(
                option.key.equals(current.key) ? View.VISIBLE : View.GONE
            );
            row.setOnClickListener(view -> {
                sheet.dialog.dismiss();
                applyIcon(option);
            });
            list.addView(row);
            Ui.applyTypography(row);
        }

        showSheet(sheet);
    }

    private void applyIcon(AppIcon option) {
        if (option.key.equals(prefs.getAppIcon())) {
            return;
        }
        prefs.setAppIcon(option.key);
        AppIcon.apply(this, option);
        Toast.makeText(
            getApplicationContext(),
            R.string.app_icon_changed,
            Toast.LENGTH_SHORT
        ).show();
        relaunchForIcon(option);
    }

    private void relaunchForIcon(AppIcon option) {
        Intent relaunch = new Intent().setClassName(this, option.component);
        relaunch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(relaunch);
        finish();
    }

    private void openTextSizeSheet() {
        Sheet sheet = openOptionsSheet(
            getString(R.string.appearance),
            getString(R.string.text_size),
            getString(R.string.text_size_subtitle)
        );
        LinearLayout list = sheet.content.findViewById(R.id.options_list);
        float current = prefs.getTextScale();

        addOptionRow(list, "Aa", getString(R.string.size_small), "90%",
            Math.abs(current - 0.90f) < 0.001f,
            18f * 0.90f,
            () -> applyTextScale(0.90f));
        addOptionRow(list, "Aa", getString(R.string.size_default), "100%",
            Math.abs(current - 1.00f) < 0.001f,
            18f,
            () -> applyTextScale(1.00f));
        addOptionRow(list, "Aa", getString(R.string.size_large), "110%",
            Math.abs(current - 1.10f) < 0.001f,
            18f * 1.10f,
            () -> applyTextScale(1.10f));
        addOptionRow(list, "Aa", getString(R.string.size_extra_large), "120%",
            Math.abs(current - 1.20f) < 0.001f,
            18f * 1.20f,
            () -> applyTextScale(1.20f));

        showSheet(sheet);
    }

    private void openLanguageSheet() {
        Sheet sheet = openOptionsSheet(
            getString(R.string.appearance),
            getString(R.string.language),
            getString(R.string.language_subtitle)
        );
        LinearLayout list = sheet.content.findViewById(R.id.options_list);
        String current = prefs.getScript();

        addOptionRow(list, "A", "English (US)", null,
            "en".equals(current),
            17f,
            () -> applyScript("en"));
        addOptionRow(list, "\u0905", "नेपाली (देवनागरी)", null,
            "ne".equals(current),
            17f,
            () -> applyScript("ne"));

        showSheet(sheet);
    }

    private String hideAdSummary() {
        String mode = prefs.getHideAdMode();
        if (Prefs.AD_CALENDAR.equals(mode)) {
            return getString(R.string.ad_summary_calendar);
        }
        if (Prefs.AD_ALL.equals(mode)) {
            return getString(R.string.ad_summary_all);
        }
        return getString(R.string.ad_summary_show);
    }

    private void ensureHideAd() {
        if (hideAdOverlay != null || hideAdHost == null) {
            return;
        }
        hideAdOverlay = getLayoutInflater().inflate(
            R.layout.view_hide_ad, (ViewGroup) hideAdHost, false
        );
        ((ViewGroup) hideAdHost).addView(hideAdOverlay);
        hideAdToolbar = hideAdOverlay.findViewById(R.id.hide_ad_toolbar);
        hideAdScroll = hideAdOverlay.findViewById(R.id.hide_ad_scroll);
        hideAdList = hideAdOverlay.findViewById(R.id.hide_ad_list);
        hideAdCalendarRow = hideAdOverlay.findViewById(R.id.row_hide_ad_calendar);
        switchHideAdCalendar = hideAdOverlay.findViewById(R.id.switch_hide_ad_calendar);
        switchHideAdAll = hideAdOverlay.findViewById(R.id.switch_hide_ad_all);
        Ui.applyTypography(hideAdOverlay);
        hideAdToolbar.setNavigationOnClickListener(view -> closeHideAd());
        row(hideAdOverlay, R.id.row_hide_ad_calendar, view -> {
            if (switchHideAdCalendar.isEnabled()) {
                switchHideAdCalendar.toggle();
            }
        });
        row(hideAdOverlay, R.id.row_hide_ad_all,
            view -> switchHideAdAll.toggle());
        switchHideAdCalendar.setOnCheckedChangeListener((button, checked) -> {
            if (syncingHideAd) {
                return;
            }
            applyHideAdMode(checked ? Prefs.AD_CALENDAR : Prefs.AD_SHOW);
        });
        switchHideAdAll.setOnCheckedChangeListener((button, checked) -> {
            if (syncingHideAd) {
                return;
            }
            applyHideAdMode(checked ? Prefs.AD_ALL : Prefs.AD_SHOW);
        });
        refreshHideAdScreen();
        if (lastBars != null) {
            applyHideAdInsets(lastBars);
        }
    }

    private void refreshHideAdScreen() {
        if (hideAdOverlay == null
            || switchHideAdCalendar == null
            || switchHideAdAll == null) {
            return;
        }
        boolean all = prefs.hideAdEverywhere();
        syncingHideAd = true;
        switchHideAdAll.setChecked(all);
        switchHideAdCalendar.setChecked(
            !all && Prefs.AD_CALENDAR.equals(prefs.getHideAdMode())
        );
        switchHideAdCalendar.setEnabled(!all);
        syncingHideAd = false;
        if (hideAdCalendarRow != null) {
            hideAdCalendarRow.setAlpha(all ? 0.55f : 1f);
        }
    }

    private void openHideAd() {
        openHideAd(true);
    }

    private void openHideAd(boolean animate) {
        if (hideAdHost == null) {
            return;
        }
        ensureHideAd();
        if (hideAdOverlay == null) {
            return;
        }
        hideAdOpen = true;
        refreshHideAdScreen();
        hideAdHost.setVisibility(View.VISIBLE);
        showPage(hideAdOverlay, animate, settingsUnderlay());
    }

    private void closeHideAd() {
        if (hideAdOverlay == null) {
            return;
        }
        hideAdOpen = false;
        hidePage(hideAdOverlay, true, () -> {
            if (!hideAdOpen && hideAdHost != null) {
                hideAdHost.setVisibility(View.GONE);
            }
        }, settingsUnderlay());
    }

    private void applyHideAdInsets(androidx.core.graphics.Insets bars) {
        if (hideAdToolbar == null) {
            return;
        }
        applyPillToolbarInsets(hideAdToolbar, bars);
        hideAdList.setPadding(
            dp(20) + bars.left,
            dp(8),
            dp(20) + bars.right,
            0
        );
        hideAdScroll.setPadding(
            0,
            0,
            0,
            dp(32) + bars.bottom
        );
    }

    private void applyHideAdMode(String mode) {
        String normalized = Prefs.normalizeHideAdMode(mode);
        if (normalized.equals(prefs.getHideAdMode())) {
            return;
        }
        prefs.setHideAdMode(normalized);
        if (calendar != null) {
            calendar.setHideAd(prefs.hideAdInCalendar());
        }
        refreshChrome();
        refreshHomeDashboard();
        if (introOverlay != null) {
            populateIntroPreview();
        }
        refreshSummaries();
        refreshHideAdScreen();
        NotificationScheduler.refresh(this);
        WidgetSupport.refreshAll(this);
    }

    private void addOptionRow(LinearLayout list, CharSequence preview, String name,
                              String subtitle, boolean active,
                              float previewSizeSp, Runnable pick) {
        View row = LayoutInflater.from(this)
            .inflate(R.layout.item_option_row, list, false);
        TextView previewView = row.findViewById(R.id.option_preview);
        previewView.setText(preview);
        if (previewSizeSp > 0f) {
            previewView.setTextSize(TypedValue.COMPLEX_UNIT_SP, previewSizeSp);
        }
        ((TextView) row.findViewById(R.id.option_name)).setText(name);
        TextView subtitleView = row.findViewById(R.id.option_subtitle);
        if (subtitle == null || subtitle.isEmpty()) {
            subtitleView.setVisibility(View.GONE);
        } else {
            subtitleView.setVisibility(View.VISIBLE);
            subtitleView.setText(subtitle);
        }
        row.findViewById(R.id.option_check).setVisibility(
            active ? View.VISIBLE : View.GONE
        );
        row.setOnClickListener(view -> pick.run());
        list.addView(row);
        Ui.applyTypography(row);
    }

    private String textScaleLabel(float scale) {
        if (Math.abs(scale - 0.90f) < 0.01f) {
            return getString(R.string.size_small);
        }
        if (Math.abs(scale - 1.10f) < 0.01f) {
            return getString(R.string.size_large);
        }
        if (Math.abs(scale - 1.20f) < 0.01f) {
            return getString(R.string.size_extra_large);
        }
        return getString(R.string.size_default);
    }

    private void applyTheme(Theme option) {
        if (option.key.equals(theme.key)) {
            return;
        }
        prefs.setTheme(option.key);
        NotificationScheduler.refresh(this);
        WidgetSupport.refreshAll(this);
        recreate();
    }

    private void applyTextScale(float scale) {
        float clamped = Math.max(0.85f, Math.min(1.25f, scale));
        if (Math.abs(clamped - prefs.getTextScale()) < 0.001f) {
            return;
        }
        prefs.setTextScale(clamped);
        recreate();
    }

    private void applyScript(String key) {
        String normalized = "ne".equals(key) ? "ne" : "en";
        if (normalized.equals(prefs.getScript())) {
            return;
        }
        prefs.setScript(normalized);
        nepali = "ne".equals(normalized);
        NotificationScheduler.refresh(this);
        WidgetSupport.refreshAll(this);
        recreate();
    }

    // ------------------------------------------------------- notifications

    private void openReminderDialog() {
        boolean ne = nepali;
        Sheet sheet = sheet(R.layout.sheet_reminder);
        MaterialSwitch toggle = sheet.content.findViewById(R.id.switch_reminder);
        MaterialSwitch permanent = sheet.content.findViewById(R.id.switch_permanent);
        MaterialCardView timeCard = sheet.content.findViewById(R.id.reminder_time_card);
        TextView timeValue = sheet.content.findViewById(R.id.reminder_time_value);
        MaterialButton change = sheet.content.findViewById(R.id.reminder_change);
        TextView status = sheet.content.findViewById(R.id.reminder_status);
        MaterialButton test = sheet.content.findViewById(R.id.reminder_test);
        MaterialButton done = sheet.content.findViewById(R.id.reminder_done);

        toggle.setChecked(prefs.isNotifyEnabled());
        permanent.setChecked(prefs.isPersistentNotifyEnabled());
        timeValue.setText(NotificationScheduler.timeLabel(
            this,
            prefs.getNotifyHour(),
            prefs.getNotifyMinute()
        ));
        status.setText(reminderStatus());

        toggle.setOnCheckedChangeListener((buttonView, checked) -> {
            prefs.setNotifyEnabled(checked);
            if (checked) {
                if (!NotificationScheduler.canNotify(this)) {
                    requestNotificationPermission();
                }
                NotificationScheduler.scheduleDaily(
                    this,
                    prefs.getNotifyHour(),
                    prefs.getNotifyMinute()
                );
                Toast.makeText(this, R.string.daily_reminder_on, Toast.LENGTH_SHORT).show();
            } else {
                NotificationScheduler.cancel(this);
                Toast.makeText(this, R.string.daily_reminder_off, Toast.LENGTH_SHORT).show();
            }
            status.setText(reminderStatus());
            refreshSummaries();
        });

        View.OnClickListener pickTime = view -> {
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(prefs.isClock24Hour()
                    ? TimeFormat.CLOCK_24H
                    : TimeFormat.CLOCK_12H)
                .setHour(prefs.getNotifyHour())
                .setMinute(prefs.getNotifyMinute())
                .setTitleText(ne ? "सम्झना समय" : "Reminder time")
                .build();
            picker.addOnPositiveButtonClickListener(selected -> {
                int hour = picker.getHour();
                int minute = picker.getMinute();
                prefs.setNotifyTime(hour, minute);
                timeValue.setText(NotificationScheduler.timeLabel(this, hour, minute));
                if (prefs.isNotifyEnabled()) {
                    NotificationScheduler.scheduleDaily(this, hour, minute);
                }
                status.setText(reminderStatus());
                refreshSummaries();
            });
            showTimePicker(picker, "reminder-time");
        };
        change.setOnClickListener(pickTime);
        timeCard.setOnClickListener(pickTime);

        permanent.setOnCheckedChangeListener((buttonView, checked) -> {
            prefs.setPersistentNotifyEnabled(checked);
            if (checked) {
                boolean allowed = NotificationScheduler.canNotify(this);
                if (!allowed) {
                    requestNotificationPermission();
                }
                NotificationScheduler.showPersistent(this);
                NotificationScheduler.schedulePersistentRefresh(this);
                if (allowed) {
                    AlertPlayer.play(this);
                }
                Toast.makeText(
                    this,
                    R.string.permanent_notification_on,
                    Toast.LENGTH_SHORT
                ).show();
            } else {
                NotificationScheduler.cancelPersistent(this);
                Toast.makeText(
                    this,
                    R.string.permanent_notification_off,
                    Toast.LENGTH_SHORT
                ).show();
            }
        });

        test.setOnClickListener(view -> {
            if (!NotificationScheduler.canNotify(this)) {
                requestNotificationPermission();
                Toast.makeText(
                    this,
                    R.string.allow_notifications_first,
                    Toast.LENGTH_SHORT
                ).show();
                return;
            }
            boolean sent = NotificationScheduler.showToday(this);
            if (sent) {
                AlertPlayer.play(this);
            }
            Toast.makeText(
                this,
                getString(sent ? R.string.notification_sent : R.string.notifications_disabled),
                Toast.LENGTH_SHORT
            ).show();
        });
        done.setOnClickListener(view -> sheet.dialog.dismiss());

        showSheet(sheet);
    }

    private String reminderStatus() {
        if (!prefs.isNotifyEnabled()) {
            return nepali ? "बन्द" : "Off";
        }
        return (nepali ? "अर्को: " : "Next: ") + NotificationScheduler.nextTriggerLabel(
            this,
            prefs.getNotifyHour(),
            prefs.getNotifyMinute()
        );
    }

    // --------------------------------------------------------------- backup & restore

    private void ensureBackup() {
        if (backupOverlay != null || backupHost == null) {
            return;
        }
        backupOverlay = getLayoutInflater().inflate(
            R.layout.view_backup, (ViewGroup) backupHost, false
        );
        ((ViewGroup) backupHost).addView(backupOverlay);
        backupToolbar = backupOverlay.findViewById(R.id.backup_toolbar);
        backupScroll = backupOverlay.findViewById(R.id.backup_scroll);
        backupList = backupOverlay.findViewById(R.id.backup_list);
        backupFolderPath = backupOverlay.findViewById(R.id.backup_folder_path);
        backupFolderNote = backupOverlay.findViewById(R.id.backup_folder_note);
        backupFolderPath.setText(BackupManager.folderLabel());
        backupLastText = backupOverlay.findViewById(R.id.backup_last_text);
        backupAutoSubtitle = backupOverlay.findViewById(R.id.backup_auto_subtitle);
        backupTimeValue = backupOverlay.findViewById(R.id.backup_time_value);
        backupTimeStatus = backupOverlay.findViewById(R.id.backup_time_status);
        backupTimeCard = backupOverlay.findViewById(R.id.backup_time_card);
        backupTimeChange = backupOverlay.findViewById(R.id.backup_time_change);
        switchAutoBackup = backupOverlay.findViewById(R.id.switch_auto_backup);
        backupRefresh = backupOverlay.findViewById(R.id.backup_refresh);
        bindRefresh(backupRefresh, this::refreshBackup);
        Ui.applyTypography(backupOverlay);
        backupToolbar.setNavigationOnClickListener(view -> closeBackup());
        row(backupOverlay, R.id.row_export, view -> startBackup());
        row(backupOverlay, R.id.row_import, view -> startRestore());

        switchAutoBackup.setOnCheckedChangeListener((button, checked) -> {
            if (syncingAutoBackup || !Prefs.supportsAutoBackup()) {
                return;
            }
            prefs.setAutoBackupEnabled(checked);
            if (checked) {
                BackupManager.scheduleDailyBackup(
                    this,
                    prefs.getBackupHour(),
                    prefs.getBackupMinute()
                );
            } else {
                BackupManager.cancelScheduledBackup(this);
            }
            Toast.makeText(
                this,
                checked ? R.string.auto_backup_on : R.string.auto_backup_off,
                Toast.LENGTH_SHORT
            ).show();
            refreshBackupScreen();
            refreshBackupSummary();
        });

        View.OnClickListener pickTime = view -> {
            if (!Prefs.supportsAutoBackup()) {
                return;
            }
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(prefs.isClock24Hour()
                    ? TimeFormat.CLOCK_24H
                    : TimeFormat.CLOCK_12H)
                .setHour(prefs.getBackupHour())
                .setMinute(prefs.getBackupMinute())
                .setTitleText(nepali ? "ब्याकअप समय" : "Backup time")
                .build();
            picker.addOnPositiveButtonClickListener(selected -> {
                int hour = picker.getHour();
                int minute = picker.getMinute();
                prefs.setBackupTime(hour, minute);
                if (prefs.isAutoBackupEnabled()) {
                    BackupManager.scheduleDailyBackup(this, hour, minute);
                }
                refreshBackupScreen();
                refreshBackupSummary();
            });
            showTimePicker(picker, "backup-time");
        };
        backupTimeChange.setOnClickListener(pickTime);
        backupTimeCard.setOnClickListener(pickTime);
        refreshBackupScreen();
        if (lastBars != null) {
            applyBackupInsets(lastBars);
        }
    }

    private void refreshBackup() {
        refreshHome();
        if (backupFolderPath != null) {
            backupFolderPath.setText(BackupManager.folderLabel());
        }
        refreshBackupSummary();
        refreshBackupScreen();
    }

    private void refreshBackupScreen() {
        if (backupOverlay == null
            || switchAutoBackup == null
            || backupTimeValue == null) {
            return;
        }
        boolean supported = Prefs.supportsAutoBackup();
        boolean enabled = prefs.isAutoBackupEnabled();
        int hour = prefs.getBackupHour();
        int minute = prefs.getBackupMinute();

        backupFolderNote.setText(supported
            ? R.string.backup_folder_note
            : R.string.backup_folder_legacy_note);
        long last = BackupManager.lastBackupAt(this);
        if (supported && last > 0L) {
            backupLastText.setVisibility(View.VISIBLE);
            backupLastText.setText(getString(
                R.string.backup_last,
                formatBackupTime(last)
            ));
        } else if (supported) {
            backupLastText.setVisibility(View.VISIBLE);
            backupLastText.setText(R.string.backup_never);
        } else {
            backupLastText.setVisibility(View.GONE);
        }

        syncingAutoBackup = true;
        switchAutoBackup.setEnabled(supported);
        switchAutoBackup.setChecked(supported && enabled);
        syncingAutoBackup = false;

        if (backupAutoSubtitle != null) {
            if (!supported) {
                backupAutoSubtitle.setText(R.string.backup_auto_unavailable);
            } else {
                backupAutoSubtitle.setText(enabled
                    ? R.string.backup_auto_subtitle_on
                    : R.string.backup_auto_subtitle_off);
            }
        }

        backupTimeValue.setText(NotificationScheduler.timeLabel(this, hour, minute));
        int timeVisibility = supported ? View.VISIBLE : View.GONE;
        backupTimeCard.setVisibility(timeVisibility);
        backupTimeChange.setEnabled(supported);
        if (backupTimeStatus != null) {
            backupTimeStatus.setVisibility(timeVisibility);
            if (supported) {
                backupTimeStatus.setText(enabled
                    ? getString(
                        R.string.backup_next,
                        NotificationScheduler.nextTriggerLabel(this, hour, minute)
                    )
                    : getString(R.string.backup_auto_off_hint));
            }
        }
    }

    private String formatBackupTime(long millis) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
            prefs.isClock24Hour() ? "MMM d, HH:mm" : "MMM d, h:mm a",
            nepali ? Locale.forLanguageTag("ne") : Locale.ENGLISH
        );
        return formatter.format(
            Instant.ofEpochMilli(millis).atZone(ZonedDateTime.now().getZone())
        );
    }

    private void openBackup() {
        openBackup(true);
    }

    private void openBackup(boolean animate) {
        if (backupHost == null) {
            return;
        }
        ensureBackup();
        if (backupOverlay == null) {
            return;
        }
        backupOpen = true;
        refreshBackupSummary();
        refreshBackupScreen();
        backupHost.setVisibility(View.VISIBLE);
        showPage(backupOverlay, animate, settingsUnderlay());
    }

    private void closeBackup() {
        if (backupOverlay == null) {
            return;
        }
        backupOpen = false;
        hidePage(backupOverlay, true, () -> {
            if (!backupOpen && backupHost != null) {
                backupHost.setVisibility(View.GONE);
            }
        }, settingsUnderlay());
    }

    private void applyBackupInsets(androidx.core.graphics.Insets bars) {
        if (backupToolbar == null) {
            return;
        }
        applyPillToolbarInsets(backupToolbar, bars);
        backupList.setPadding(
            dp(20) + bars.left,
            dp(8),
            dp(20) + bars.right,
            0
        );
        backupScroll.setPadding(
            0,
            0,
            0,
            dp(32) + bars.bottom
        );
    }

    // --------------------------------------------------------------- updates

    private void startBackup() {
        backupLauncher.launch(BackupManager.suggestedFileName());
    }

    private void writeBackup(Uri uri) {
        try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) {
                throw new java.io.IOException("No output stream");
            }
            BackupManager.write(this, out);
            Toast.makeText(this, R.string.backup_saved, Toast.LENGTH_SHORT).show();
        } catch (Exception exception) {
            Toast.makeText(this, R.string.backup_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void startRestore() {
        restoreLauncher.launch(new String[]{"*/*"});
    }

    private void readBackupForRestore(Uri uri) {
        final BackupManager.Backup backup;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new java.io.IOException("No input stream");
            }
            backup = BackupManager.read(in);
        } catch (Exception exception) {
            Toast.makeText(this, R.string.restore_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        String message = getString(
            R.string.restore_confirm_message,
            CalendarLogic.number(backup.eventCount, nepali),
            CalendarLogic.number(backup.settingCount, nepali)
        );
        showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.restore_confirm_title)
            .setMessage(message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(
                R.string.restore_confirm_action,
                (dialog, which) -> applyRestoredBackup(backup)
            ));
    }

    private void applyRestoredBackup(BackupManager.Backup backup) {
        AppIcon previousIcon = AppIcon.byKey(prefs.getAppIcon());
        EventNotifier.cancelAll(this);
        try {
            BackupManager.apply(this, backup);
        } catch (Exception exception) {
            EventNotifier.rescheduleAll(this);
            Toast.makeText(this, R.string.restore_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        prefs.setIntroSeen(true);
        if (prefs.isNotifyEnabled()) {
            NotificationScheduler.scheduleDaily(
                this,
                prefs.getNotifyHour(),
                prefs.getNotifyMinute()
            );
        } else {
            NotificationScheduler.cancel(this);
        }
        if (prefs.isPersistentNotifyEnabled()) {
            NotificationScheduler.showPersistent(this);
            NotificationScheduler.schedulePersistentRefresh(this);
        } else {
            NotificationScheduler.cancelPersistent(this);
        }
        NotificationScheduler.scheduleSpecialDays(this);
        NotificationScheduler.refresh(this);
        EventNotifier.rescheduleAll(this);
        WidgetSupport.refreshAll(this);
        GreetingWidgetSupport.refreshAll(this);
        AppIcon restoredIcon = AppIcon.byKey(prefs.getAppIcon());
        AppIcon.apply(this, restoredIcon);
        Toast.makeText(
            getApplicationContext(),
            R.string.restore_done,
            Toast.LENGTH_SHORT
        ).show();
        if (restoredIcon != previousIcon) {
            relaunchForIcon(restoredIcon);
        } else {
            recreate();
        }
    }

    private SharedPreferences updatePrefs() {
        return getSharedPreferences(UPDATE_PREFS, MODE_PRIVATE);
    }

    private String downloadedTag() {
        SharedPreferences prefs = updatePrefs();
        String tag = prefs.getString(KEY_DOWNLOADED_TAG, null);
        if (tag == null) {
            return null;
        }
        if (!UpdateInstaller.updateFile(this, tag).isFile()) {
            prefs.edit().remove(KEY_DOWNLOADED_TAG).apply();
            return null;
        }
        if (!UpdateChecker.isNewer(tag, appVersion())) {
            UpdateInstaller.updateFile(this, tag).delete();
            prefs.edit().remove(KEY_DOWNLOADED_TAG).apply();
            return null;
        }
        return tag;
    }

    private static boolean isDownloadActive(int status) {
        return status == DownloadManager.STATUS_RUNNING
            || status == DownloadManager.STATUS_PENDING
            || status == DownloadManager.STATUS_PAUSED;
    }

    private void applyDownloadProgress(UpdateInstaller.Progress progress) {
        if (updateProgress != null) {
            updateProgress.setVisibility(View.VISIBLE);
        }
        boolean showText = !checkingUpdate && updateSubtitle == null;
        if (progress.total > 0) {
            int percent = (int) Math.max(0L, Math.min(100L,
                Math.round(progress.downloaded * 100.0 / progress.total)
            ));
            if (updateProgress != null) {
                updateProgress.setIndeterminate(false);
                updateProgress.setProgressCompat(percent, true);
            }
            if (showText && subtitleUpdate != null) {
                subtitleUpdate.setText(getString(
                    R.string.update_downloading_percent,
                    percent
                ));
            }
        } else {
            if (updateProgress != null) {
                updateProgress.setIndeterminate(true);
            }
            if (showText && subtitleUpdate != null) {
                subtitleUpdate.setText(R.string.update_downloading_subtitle);
            }
        }
    }

    private void setUpdateProgressVisible(boolean visible) {
        if (updateProgress == null) {
            return;
        }
        updateProgress.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            updateProgress.setIndeterminate(false);
        }
    }

    private void startUpdateProgressPolling() {
        if (updatePrefs().getLong(KEY_DOWNLOAD_ID, NO_DOWNLOAD) <= 0) {
            setUpdateProgressVisible(false);
            return;
        }
        if (updateProgressPolling) {
            return;
        }
        updateProgressPolling = true;
        updateProgressHandler.removeCallbacks(updateProgressTicker);
        updateProgressHandler.post(updateProgressTicker);
    }

    private void stopUpdateProgressPolling() {
        updateProgressPolling = false;
        updateProgressHandler.removeCallbacks(updateProgressTicker);
    }

    private void refreshUpdateSubtitle() {
        if (subtitleUpdate == null) {
            return;
        }
        if (checkingUpdate) {
            subtitleUpdate.setText(R.string.update_checking);
            setUpdateProgressVisible(false);
            return;
        }
        if (updateSubtitle != null) {
            subtitleUpdate.setText(updateSubtitle);
            setUpdateProgressVisible(false);
            return;
        }
        SharedPreferences prefs = updatePrefs();
        long id = prefs.getLong(KEY_DOWNLOAD_ID, NO_DOWNLOAD);
        if (id > 0) {
            UpdateInstaller.Progress progress = UpdateInstaller.progress(this, id);
            if (isDownloadActive(progress.status)) {
                applyDownloadProgress(progress);
            } else {
                setUpdateProgressVisible(false);
                subtitleUpdate.setText(R.string.update_downloading_subtitle);
            }
            return;
        }
        setUpdateProgressVisible(false);
        if (downloadedTag() != null) {
            subtitleUpdate.setText(R.string.update_ready_subtitle);
            return;
        }
        subtitleUpdate.setText(getString(R.string.update_version_subtitle, appVersion()));
    }

    private void syncUpdateState() {
        if (pendingInstallPermission != null
            && UpdateInstaller.canInstall(this)) {
            UpdateChecker.Release release = pendingInstallPermission;
            pendingInstallPermission = null;
            startUpdateDownload(release);
        }
        if (awaitingInstallPermission && UpdateInstaller.canInstall(this)) {
            awaitingInstallPermission = false;
            String tag = downloadedTag();
            if (tag != null) {
                launchInstaller(tag);
            }
        }
        SharedPreferences prefs = updatePrefs();
        long id = prefs.getLong(KEY_DOWNLOAD_ID, NO_DOWNLOAD);
        if (id > 0) {
            int status = UpdateInstaller.status(this, id);
            if (status == DownloadManager.STATUS_SUCCESSFUL
                || status == DownloadManager.STATUS_FAILED
                || status == -1) {
                handleDownloadResult(id, status);
            }
        }
        refreshUpdateSubtitle();
        startUpdateProgressPolling();
    }

    private void checkForUpdates() {
        if (checkingUpdate) {
            return;
        }
        checkingUpdate = true;
        updateSubtitle = null;
        refreshUpdateSubtitle();
        final String current = appVersion();
        new Thread(() -> {
            UpdateChecker.Release release = null;
            boolean failed = false;
            try {
                release = UpdateChecker.fetchLatest(current);
            } catch (Exception exception) {
                failed = true;
            }
            final UpdateChecker.Release found = release;
            final boolean error = failed;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                checkingUpdate = false;
                if (error || found == null) {
                    refreshUpdateSubtitle();
                    showUpdateError(
                        R.string.update_check_failed_title,
                        R.string.update_check_failed_message
                    );
                    return;
                }
                showUpdateResult(found, current);
            });
        }, "update-check").start();
    }

    private void showUpdateResult(UpdateChecker.Release release, String current) {
        if (!UpdateChecker.isNewer(release.version, current)) {
            updateSubtitle = getString(R.string.update_up_to_date_subtitle, current);
            refreshUpdateSubtitle();
            showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.update_up_to_date_title)
                .setMessage(getString(R.string.update_up_to_date_message, current))
                .setPositiveButton(R.string.ok, null));
            return;
        }
        updateSubtitle = getString(R.string.update_available_subtitle, release.version);
        refreshUpdateSubtitle();
        final boolean downloaded = UpdateInstaller.updateFile(this, release.tag).isFile();
        if (downloaded) {
            updatePrefs().edit().putString(KEY_DOWNLOADED_TAG, release.tag).apply();
        }
        showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.update_available_title)
            .setMessage(getString(
                R.string.update_available_message,
                release.version,
                current
            ))
            .setNegativeButton(R.string.later, null)
            .setPositiveButton(
                downloaded ? R.string.update_install : R.string.update_now,
                (dialog, which) -> {
                    if (downloaded) {
                        installDownloadedUpdate(release.tag);
                    } else {
                        beginUpdate(release);
                    }
                }
            ));
    }

    private void beginUpdate(UpdateChecker.Release release) {
        if (!UpdateInstaller.canInstall(this)) {
            pendingInstallPermission = release;
            showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.update_permission_title)
                .setMessage(R.string.update_permission_message)
                .setNegativeButton(R.string.cancel, (dialog, which) ->
                    pendingInstallPermission = null
                )
                .setPositiveButton(R.string.update_open_settings, (dialog, which) -> {
                    if (!UpdateInstaller.openInstallPermissionSettings(this)) {
                        pendingInstallPermission = null;
                        Toast.makeText(
                            this,
                            R.string.settings_not_found,
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setOnCancelListener(dialog -> pendingInstallPermission = null));
            return;
        }
        startUpdateDownload(release);
    }

    private void startUpdateDownload(UpdateChecker.Release release) {
        SharedPreferences prefs = updatePrefs();
        long pendingId = prefs.getLong(KEY_DOWNLOAD_ID, NO_DOWNLOAD);
        if (pendingId > 0) {
            int status = UpdateInstaller.status(this, pendingId);
            if (status == DownloadManager.STATUS_RUNNING
                || status == DownloadManager.STATUS_PENDING
                || status == DownloadManager.STATUS_PAUSED) {
                Toast.makeText(this, R.string.update_downloading, Toast.LENGTH_SHORT).show();
                refreshUpdateSubtitle();
                startUpdateProgressPolling();
                return;
            }
        }
        try {
            long id = UpdateInstaller.enqueue(
                this,
                release,
                getString(R.string.update_download_title, release.version),
                getString(R.string.update_download_description)
            );
            prefs.edit()
                .putLong(KEY_DOWNLOAD_ID, id)
                .putString(KEY_DOWNLOAD_TAG, release.tag)
                .remove(KEY_DOWNLOADED_TAG)
                .apply();
            UpdateInstaller.cleanupOtherUpdates(this, release.tag);
            updateSubtitle = null;
            refreshUpdateSubtitle();
            startUpdateProgressPolling();
            Toast.makeText(this, R.string.update_downloading, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException exception) {
            Toast.makeText(
                this,
                R.string.update_download_start_failed,
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void handleDownloadResult(long id, int status) {
        SharedPreferences prefs = updatePrefs();
        long pendingId = prefs.getLong(KEY_DOWNLOAD_ID, NO_DOWNLOAD);
        if (id != pendingId) {
            return;
        }
        stopUpdateProgressPolling();
        setUpdateProgressVisible(false);
        String tag = prefs.getString(KEY_DOWNLOAD_TAG, null);
        if (status == DownloadManager.STATUS_SUCCESSFUL) {
            // removing from downloadmanager deletes the completed apk
            UpdateInstaller.forgetDownload(id);
            SharedPreferences.Editor editor = prefs.edit()
                .remove(KEY_DOWNLOAD_ID)
                .remove(KEY_DOWNLOAD_TAG);
            boolean present = tag != null
                && UpdateInstaller.updateFile(this, tag).isFile();
            if (present) {
                editor.putString(KEY_DOWNLOADED_TAG, tag);
            }
            editor.apply();
            updateSubtitle = null;
            refreshUpdateSubtitle();
            if (present) {
                Toast.makeText(this, R.string.update_downloaded, Toast.LENGTH_SHORT).show();
                installDownloadedUpdate(tag);
            } else {
                showUpdateError(
                    R.string.update_download_failed_title,
                    R.string.update_download_failed_message
                );
            }
            return;
        }
        if (status == DownloadManager.STATUS_FAILED || status == -1) {
            prefs.edit()
                .remove(KEY_DOWNLOAD_ID)
                .remove(KEY_DOWNLOAD_TAG)
                .apply();
            UpdateInstaller.removeDownload(this, id);
            updateSubtitle = null;
            refreshUpdateSubtitle();
            showUpdateError(
                R.string.update_download_failed_title,
                R.string.update_download_failed_message
            );
        }
    }

    private void installDownloadedUpdate(String tag) {
        if (tag == null) {
            return;
        }
        if (!UpdateInstaller.updateFile(this, tag).isFile()) {
            if (tag.equals(updatePrefs().getString(KEY_DOWNLOADED_TAG, null))) {
                updatePrefs().edit().remove(KEY_DOWNLOADED_TAG).apply();
            }
            refreshUpdateSubtitle();
            Toast.makeText(this, R.string.update_file_missing, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!UpdateInstaller.canInstall(this)) {
            awaitingInstallPermission = true;
            showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.update_permission_title)
                .setMessage(R.string.update_permission_message)
                .setNegativeButton(R.string.cancel, (dialog, which) ->
                    awaitingInstallPermission = false
                )
                .setPositiveButton(R.string.update_open_settings, (dialog, which) -> {
                    if (!UpdateInstaller.openInstallPermissionSettings(this)) {
                        awaitingInstallPermission = false;
                        Toast.makeText(
                            this,
                            R.string.settings_not_found,
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setOnCancelListener(dialog -> awaitingInstallPermission = false));
            return;
        }
        launchInstaller(tag);
    }

    private void launchInstaller(String tag) {
        try {
            UpdateInstaller.install(this, tag);
        } catch (RuntimeException exception) {
            Toast.makeText(this, R.string.update_installer_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void showUpdateError(int title, int message) {
        showDialog(new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.ok, null));
    }

    // ----------------------------------------------------------------- intro

    private void ensureIntro() {
        if (introOverlay != null || introHost == null) {
            return;
        }
        introOverlay = getLayoutInflater().inflate(
            R.layout.view_intro, (ViewGroup) introHost, false
        );
        ((ViewGroup) introHost).addView(introOverlay);
        introHeader = introOverlay.findViewById(R.id.intro_header);
        introBottom = introOverlay.findViewById(R.id.intro_bottom);
        introDots = introOverlay.findViewById(R.id.intro_dots);
        introContent = introOverlay.findViewById(R.id.intro_content);
        introTitle = introOverlay.findViewById(R.id.intro_title);
        introBody = introOverlay.findViewById(R.id.intro_body);
        introSkip = introOverlay.findViewById(R.id.intro_skip);
        introBack = introOverlay.findViewById(R.id.intro_back);
        introNext = introOverlay.findViewById(R.id.intro_next);
        introPreviews = new View[] {
            introOverlay.findViewById(R.id.intro_preview_welcome),
            introOverlay.findViewById(R.id.intro_preview_calendar),
            introOverlay.findViewById(R.id.intro_preview_events),
            introOverlay.findViewById(R.id.intro_preview_personalize),
        };
        introDotViews.clear();
        int[] dotIds = {
            R.id.intro_dot_0,
            R.id.intro_dot_1,
            R.id.intro_dot_2,
            R.id.intro_dot_3,
        };
        for (int id : dotIds) {
            introDotViews.add(introOverlay.findViewById(id));
        }
        Ui.applyTypography(introOverlay);
        populateIntroPreview();

        FrameLayout langSwitch = introOverlay.findViewById(R.id.intro_lang_switch);
        TextView langEn = introOverlay.findViewById(R.id.intro_lang_en);
        TextView langNe = introOverlay.findViewById(R.id.intro_lang_ne);
        View langThumb = introOverlay.findViewById(R.id.intro_lang_thumb);
        boolean neActive = "ne".equals(prefs.getScript());
        if (langEn != null) {
            langEn.setSelected(!neActive);
        }
        if (langNe != null) {
            langNe.setSelected(neActive);
        }
        if (langSwitch != null && langEn != null && langNe != null
            && langThumb != null) {
            langEn.setOnClickListener(view -> switchIntroLanguage("en"));
            langNe.setOnClickListener(view -> switchIntroLanguage("ne"));
            View target = neActive ? langNe : langEn;
            langSwitch.addOnLayoutChangeListener(
                new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(
                        View v, int left, int top, int right, int bottom,
                        int oldLeft, int oldTop, int oldRight, int oldBottom
                    ) {
                        if (v.getWidth() <= 0) {
                            return;
                        }
                        v.removeOnLayoutChangeListener(this);
                        positionIntroLangThumb(langThumb, target, false);
                    }
                }
            );
        }
        introSkip.setOnClickListener(view -> finishIntro());
        introBack.setOnClickListener(view -> {
            if (introPage > 0) {
                showIntroPage(introPage - 1, true);
            }
        });
        introNext.setOnClickListener(view -> {
            if (introPage < INTRO_PAGE_COUNT - 1) {
                showIntroPage(introPage + 1, true);
            } else {
                finishIntro();
            }
        });
        if (lastBars != null) {
            applyIntroInsets(lastBars);
        }
    }

    private void switchIntroLanguage(String key) {
        if (introLanguageSwitching || introOverlay == null) {
            return;
        }
        String normalized = "ne".equals(key) ? "ne" : "en";
        if (normalized.equals(prefs.getScript())) {
            return;
        }
        View langEn = introOverlay.findViewById(R.id.intro_lang_en);
        View langNe = introOverlay.findViewById(R.id.intro_lang_ne);
        View langThumb = introOverlay.findViewById(R.id.intro_lang_thumb);
        if (langEn == null || langNe == null || langThumb == null) {
            return;
        }
        introLanguageSwitching = true;
        boolean neActive = "ne".equals(normalized);
        langEn.setSelected(!neActive);
        langNe.setSelected(neActive);
        positionIntroLangThumb(langThumb, neActive ? langNe : langEn, true);
        introOverlay.postDelayed(() -> applyScript(normalized), 220);
    }

    private void positionIntroLangThumb(View thumb, View target, boolean animate) {
        if (thumb == null || target == null) {
            return;
        }
        int width = target.getWidth();
        if (width <= 0) {
            return;
        }
        ViewGroup.LayoutParams params = thumb.getLayoutParams();
        if (params != null && params.width != width) {
            params.width = width;
            thumb.setLayoutParams(params);
        }
        float targetX = target.getLeft();
        thumb.animate().cancel();
        if (animate) {
            thumb.animate()
                .translationX(targetX)
                .setDuration(220)
                .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                .start();
        } else {
            thumb.setTranslationX(targetX);
        }
    }

    private void populateIntroPreview() {
        NepaliDate today = calendar != null ? calendar.getTodayBs() : null;
        if (today == null) {
            today = CalendarLogic.todayBs();
        }
        if (today == null || introOverlay == null) {
            return;
        }
        boolean ne = nepali;

        TextView todayDate = introOverlay.findViewById(R.id.intro_today_date);
        if (todayDate != null) {
            todayDate.setText(
                CalendarLogic.monthName(today.month, ne) + " "
                    + CalendarLogic.number(today.day, ne) + ", "
                    + CalendarLogic.number(today.year, ne)
            );
        }
        TextView todayMeta = introOverlay.findViewById(R.id.intro_today_meta);
        if (todayMeta != null) {
            String meta = CalendarLogic.dayName(today.weekday, ne);
            LocalDate ad = CalendarLogic.bsToAd(today.year, today.month, today.day);
            if (ad != null && !prefs.hideAdEverywhere()) {
                meta += " \u00b7 " + CalendarLogic.adShort(ad, ne);
            }
            todayMeta.setText(meta);
        }

        TextView monthLabel = introOverlay.findViewById(R.id.intro_calendar_month);
        if (monthLabel != null) {
            monthLabel.setText(
                CalendarLogic.monthName(today.month, ne) + " "
                    + CalendarLogic.number(today.year, ne)
            );
        }
        TextView rangeLabel = introOverlay.findViewById(R.id.intro_calendar_range);
        if (rangeLabel != null) {
            boolean hideRange = prefs.hideAdInCalendar();
            rangeLabel.setVisibility(hideRange ? View.GONE : View.VISIBLE);
            if (!hideRange) {
                rangeLabel.setText(
                    CalendarLogic.monthAdRangeLabel(today.year, today.month, ne)
                );
            }
        }

        FrameLayout calendarHost = introOverlay.findViewById(
            R.id.intro_calendar_host
        );
        if (calendarHost != null && calendarHost.getChildCount() == 0) {
            CalendarView preview = new CalendarView(this, prefs, null);
            preview.setTheme(theme);
            preview.setInteractive(false);
            preview.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO
            );
            calendarHost.addView(
                preview,
                new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            );
        } else if (calendarHost != null
            && calendarHost.getChildAt(0) instanceof CalendarView) {
            ((CalendarView) calendarHost.getChildAt(0))
                .setHideAd(prefs.hideAdInCalendar());
        }
    }

    private void openIntro(boolean animate, boolean replay, int page) {
        if (introHost == null) {
            return;
        }
        ensureIntro();
        if (introOverlay == null) {
            return;
        }
        int iconRes = AppIcon.byKey(prefs.getAppIcon()).splashRes;
        ImageView introLogoTop = introOverlay.findViewById(R.id.intro_logo_top);
        if (introLogoTop != null) {
            introLogoTop.setImageResource(iconRes);
        }
        ImageView introLogoHero = introOverlay.findViewById(R.id.intro_logo_hero);
        if (introLogoHero != null) {
            introLogoHero.setImageResource(iconRes);
        }
        introOpen = true;
        introReplay = replay;
        introHost.setVisibility(View.VISIBLE);
        showPage(introOverlay, animate, introUnderlay());
        showIntroPage(Math.max(0, Math.min(INTRO_PAGE_COUNT - 1, page)), false);
    }

    private void showIntroPage(int page, boolean animate) {
        if (introOverlay == null) {
            return;
        }
        int previous = introPage;
        introPage = page;
        boolean forward = page >= previous;

        if (animate && introContent != null) {
            introContent.animate().cancel();
            introContent.setAlpha(0f);
            introContent.setTranslationX(forward ? dp(18) : -dp(18));
            introContent.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(200)
                .start();
        } else if (introContent != null) {
            introContent.animate().cancel();
            introContent.setAlpha(1f);
            introContent.setTranslationX(0f);
        }

        if (introPreviews != null) {
            for (int i = 0; i < introPreviews.length; i++) {
                introPreviews[i].setVisibility(
                    i == page ? View.VISIBLE : View.GONE
                );
            }
        }
        introTitle.setText(INTRO_TITLES[page]);
        introBody.setText(INTRO_BODIES[page]);
        introBack.setVisibility(page > 0 ? View.VISIBLE : View.INVISIBLE);
        boolean last = page == INTRO_PAGE_COUNT - 1;
        introNext.setText(
            last ? R.string.intro_get_started : R.string.intro_next
        );
        introNext.setIcon(
            last
                ? null
                : androidx.core.content.ContextCompat.getDrawable(
                    this, R.drawable.ic_chevron_right
                )
        );
        introSkip.setVisibility(last ? View.GONE : View.VISIBLE);

        for (int i = 0; i < introDotViews.size(); i++) {
            View dot = introDotViews.get(i);
            dot.setBackgroundResource(
                i == page
                    ? R.drawable.bg_intro_dot_active
                    : R.drawable.bg_intro_dot
            );
            ViewGroup.LayoutParams params = dot.getLayoutParams();
            if (params != null) {
                params.width = dp(i == page ? 22 : 8);
                dot.setLayoutParams(params);
            }
        }
    }

    private void finishIntro() {
        if (introOverlay == null) {
            return;
        }
        prefs.setIntroSeen(true);
        introOpen = false;
        hidePage(introOverlay, true, () -> {
            if (!introOpen && introHost != null) {
                introHost.setVisibility(View.GONE);
            }
        }, introUnderlay());
    }

    private void applyIntroInsets(androidx.core.graphics.Insets bars) {
        if (introOverlay == null) {
            return;
        }
        if (introHeader != null) {
            introHeader.setPadding(
                dp(20) + bars.left,
                bars.top + dp(6),
                dp(12) + bars.right,
                dp(6)
            );
        }
        if (introBottom != null) {
            introBottom.setPadding(
                dp(24) + bars.left,
                dp(8),
                dp(24) + bars.right,
                dp(20) + bars.bottom
            );
        }
        if (introContent != null) {
            introContent.setPadding(
                dp(24) + bars.left,
                dp(20),
                dp(24) + bars.right,
                dp(20)
            );
        }
    }

    // ---------------------------------------------------------------- about

    private void ensureAbout() {
        if (aboutOverlay != null || aboutHost == null) {
            return;
        }
        aboutOverlay = getLayoutInflater().inflate(
            R.layout.view_about, (ViewGroup) aboutHost, false
        );
        ((ViewGroup) aboutHost).addView(aboutOverlay);
        aboutToolbar = aboutOverlay.findViewById(R.id.about_toolbar);
        aboutScroll = aboutOverlay.findViewById(R.id.about_scroll);
        aboutList = aboutOverlay.findViewById(R.id.about_list);
        aboutAppIcon = aboutOverlay.findViewById(R.id.about_app_icon);
        aboutVersion = aboutOverlay.findViewById(R.id.about_version);
        aboutFooter = aboutOverlay.findViewById(R.id.about_footer);
        aboutRefresh = aboutOverlay.findViewById(R.id.about_refresh);
        bindRefresh(aboutRefresh, this::refreshAbout);
        Ui.applyTypography(aboutOverlay);
        aboutToolbar.setNavigationOnClickListener(view -> closeAbout());

        View.OnClickListener link = view -> {
            String url = view.getTag() instanceof String ? (String) view.getTag() : null;
            if (url != null) {
                openUrl(url);
            }
        };
        row(aboutOverlay, R.id.row_replay_intro, view -> openIntro(true, true, 0));
        tagRow(aboutOverlay, R.id.link_github, DEV_GITHUB_URL);
        tagRow(aboutOverlay, R.id.link_x, DEV_X_URL);
        tagRow(aboutOverlay, R.id.link_bluesky, DEV_BLUESKY_URL);
        tagRow(aboutOverlay, R.id.link_mail, DEV_EMAIL_URL);
        tagRow(aboutOverlay, R.id.link_website, DEV_WEBSITE_URL);
        row(aboutOverlay, R.id.link_github, link);
        row(aboutOverlay, R.id.link_x, link);
        row(aboutOverlay, R.id.link_bluesky, link);
        row(aboutOverlay, R.id.link_mail, link);
        row(aboutOverlay, R.id.link_website, link);

        bindAboutHero();
        if (lastBars != null) {
            applyAboutInsets(lastBars);
        }
    }

    private void bindAboutHero() {
        if (aboutAppIcon != null) {
            aboutAppIcon.setImageResource(AppIcon.byKey(prefs.getAppIcon()).previewRes);
        }
        if (aboutVersion != null) {
            aboutVersion.setText(getString(R.string.update_version_subtitle, appVersion()));
        }
        if (aboutFooter != null) {
            aboutFooter.setText("Npltz for Android \u00b7 " + appVersion());
        }
    }

    private void tagRow(View parent, int id, String url) {
        View row = parent.findViewById(id);
        if (row != null) {
            row.setTag(url);
        }
    }

    private void row(View parent, int id, View.OnClickListener listener) {
        View row = parent.findViewById(id);
        if (row != null) {
            row.setOnClickListener(listener);
        }
    }

    private void openAbout() {
        openAbout(true);
    }

    private void openAbout(boolean animate) {
        if (aboutHost == null) {
            return;
        }
        ensureAbout();
        if (aboutOverlay == null) {
            return;
        }
        aboutOpen = true;
        bindAboutHero();
        aboutHost.setVisibility(View.VISIBLE);
        showPage(aboutOverlay, animate, settingsUnderlay());
    }

    private void closeAbout() {
        if (aboutOverlay == null) {
            return;
        }
        aboutOpen = false;
        hidePage(aboutOverlay, true, () -> {
            if (!aboutOpen && aboutHost != null) {
                aboutHost.setVisibility(View.GONE);
            }
        }, settingsUnderlay());
    }

    // ------------------------------------------------------------- changelog

    private void ensureChangelog() {
        if (changelogOverlay != null || changelogHost == null) {
            return;
        }
        changelogOverlay = getLayoutInflater().inflate(
            R.layout.view_changelog, (ViewGroup) changelogHost, false
        );
        ((ViewGroup) changelogHost).addView(changelogOverlay);
        changelogToolbar = changelogOverlay.findViewById(R.id.changelog_toolbar);
        changelogScroll = changelogOverlay.findViewById(R.id.changelog_scroll);
        changelogList = changelogOverlay.findViewById(R.id.changelog_list);
        changelogReleases = changelogOverlay.findViewById(R.id.changelog_releases);
        changelogEmpty = changelogOverlay.findViewById(R.id.changelog_empty);
        changelogRefresh = changelogOverlay.findViewById(R.id.changelog_refresh);
        bindRefresh(changelogRefresh, this::refreshChangelog);
        Ui.applyTypography(changelogOverlay);
        changelogToolbar.setNavigationOnClickListener(view -> closeChangelog());

        renderChangelog();
        if (lastBars != null) {
            applyChangelogInsets(lastBars);
        }
    }

    private void renderChangelog() {
        if (changelogReleases == null) {
            return;
        }
        changelogReleases.removeAllViews();
        List<Changelog.Release> releases = Changelog.load(this);
        if (releases == null || releases.isEmpty()) {
            if (changelogEmpty != null) {
                changelogEmpty.setVisibility(View.VISIBLE);
            }
            return;
        }
        if (changelogEmpty != null) {
            changelogEmpty.setVisibility(View.GONE);
        }
        if (!changelogSeeded) {
            expandedChangelogVersions.add(releases.get(0).version);
            changelogSeeded = true;
        }
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < releases.size(); i++) {
            Changelog.Release release = releases.get(i);
            boolean latest = i == 0;
            MaterialCardView card = (MaterialCardView) inflater.inflate(
                R.layout.item_changelog_release, changelogReleases, false
            );
            TextView version = card.findViewById(R.id.changelog_version);
            version.setText(
                release.version.startsWith("v") ? release.version : "v" + release.version
            );
            TextView date = card.findViewById(R.id.changelog_date);
            date.setText(formatChangelogDate(release.date));
            View latestBadge = card.findViewById(R.id.changelog_latest_badge);
            latestBadge.setVisibility(latest ? View.VISIBLE : View.GONE);
            if (latest) {
                card.setStrokeWidth(dp(1));
                card.setStrokeColor(Theme.soft(theme.primary, 0x66));
            }
            View chevron = card.findViewById(R.id.changelog_chevron);
            View toggle = card.findViewById(R.id.changelog_toggle);
            LinearLayout body = card.findViewById(R.id.changelog_release_body);
            boolean expanded = expandedChangelogVersions.contains(release.version);
            if (expanded) {
                populateChangelogBody(body, release);
                body.setVisibility(View.VISIBLE);
                chevron.setRotation(90f);
            }
            toggle.setContentDescription(getString(
                expanded ? R.string.changelog_collapse : R.string.changelog_expand
            ));
            toggle.setOnClickListener(view -> {
                boolean open = body.getVisibility() != View.VISIBLE;
                if (open && body.getTag() == null) {
                    populateChangelogBody(body, release);
                }
                body.setVisibility(open ? View.VISIBLE : View.GONE);
                chevron.animate().rotation(open ? 90f : 0f).setDuration(180).start();
                toggle.setContentDescription(getString(
                    open ? R.string.changelog_collapse : R.string.changelog_expand
                ));
                if (open) {
                    expandedChangelogVersions.add(release.version);
                } else {
                    expandedChangelogVersions.remove(release.version);
                }
            });
            View releaseLink = card.findViewById(R.id.changelog_release_link);
            TextView releaseLinkText = card.findViewById(R.id.changelog_release_link_text);
            releaseLinkText.setPaintFlags(
                releaseLinkText.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG
            );
            String releaseUrl = changelogReleaseUrl(release);
            releaseLink.setOnClickListener(view -> openUrl(releaseUrl));
            changelogReleases.addView(card);
        }
        Ui.applyTypography(changelogReleases);
    }

    private void populateChangelogBody(LinearLayout body, Changelog.Release release) {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Changelog.Section section : release.sections) {
            if (section.entries.isEmpty()) {
                continue;
            }
            View sectionView = inflater.inflate(R.layout.item_changelog_section, body, false);
            int color = changelogCategoryColor(section.title);
            View badge = sectionView.findViewById(R.id.changelog_section_badge);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.OVAL);
            badgeBg.setColor(Theme.soft(color, 0x26));
            badge.setBackground(badgeBg);
            ImageView icon = sectionView.findViewById(R.id.changelog_section_icon);
            icon.setImageResource(changelogCategoryIcon(section.title));
            icon.setImageTintList(ColorStateList.valueOf(color));
            TextView title = sectionView.findViewById(R.id.changelog_section_title);
            title.setText(section.title);
            LinearLayout entries = sectionView.findViewById(R.id.changelog_section_entries);
            for (Changelog.Entry entry : section.entries) {
                View row = inflater.inflate(R.layout.item_changelog_entry, entries, false);
                TextView scope = row.findViewById(R.id.changelog_entry_scope);
                if (entry.scope != null) {
                    scope.setVisibility(View.VISIBLE);
                    scope.setText("(" + entry.scope + ")");
                    scope.setTextColor(color);
                } else {
                    scope.setVisibility(View.GONE);
                }
                TextView text = row.findViewById(R.id.changelog_entry_text);
                text.setText(entry.text);
                entries.addView(row);
            }
            body.addView(sectionView);
        }
        body.setTag(Boolean.TRUE);
        Ui.applyTypography(body);
    }

    private int changelogCategoryColor(String title) {
        String name = title.toLowerCase(Locale.ROOT);
        if (name.contains("feature")) {
            return theme.primary;
        }
        if (name.contains("bug") || name.contains("fix")) {
            return theme.error;
        }
        if (name.contains("doc")) {
            return theme.yellow;
        }
        if (name.contains("refactor") || name.contains("style")) {
            return theme.secondary;
        }
        if (name.contains("performance")) {
            return theme.warning;
        }
        if (name.contains("test")) {
            return theme.success;
        }
        if (name.contains("misc") || name.contains("chore")
            || name.contains("build") || name.contains("ci")) {
            return theme.onSurfaceVariant;
        }
        return theme.primary;
    }

    private int changelogCategoryIcon(String title) {
        String name = title.toLowerCase(Locale.ROOT);
        if (name.contains("feature")) {
            return R.drawable.ic_rocket;
        }
        if (name.contains("bug") || name.contains("fix")) {
            return R.drawable.ic_bug;
        }
        if (name.contains("doc")) {
            return R.drawable.ic_docs;
        }
        if (name.contains("refactor")) {
            return R.drawable.ic_code;
        }
        if (name.contains("performance")) {
            return R.drawable.ic_speed;
        }
        if (name.contains("style")) {
            return R.drawable.ic_palette;
        }
        if (name.contains("test")) {
            return R.drawable.ic_check_circle;
        }
        if (name.contains("misc") || name.contains("chore")) {
            return R.drawable.ic_settings;
        }
        if (name.contains("build") || name.contains("ci")) {
            return R.drawable.ic_build;
        }
        if (name.contains("other")) {
            return R.drawable.ic_work;
        }
        return R.drawable.ic_info;
    }

    private String changelogReleaseUrl(Changelog.Release release) {
        String raw = release.version + " - " + release.date;
        StringBuilder slug = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = Character.toLowerCase(raw.charAt(i));
            if (Character.isLetterOrDigit(c) || c == '-' || c == ' '
                || c == '_') {
                slug.append(c);
            }
        }
        String anchor = slug.toString().trim().replaceAll("\\s+", "-");
        return ANDROID_REPO_URL + "/blob/main/CHANGELOG.md#" + anchor;
    }

    private String formatChangelogDate(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            parser.setLenient(false);
            Date parsed = parser.parse(value);
            if (parsed == null) {
                return value;
            }
            return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(parsed);
        } catch (Exception ignored) {
            return value;
        }
    }

    private void openChangelog() {
        openChangelog(true);
    }

    private void openChangelog(boolean animate) {
        if (changelogHost == null) {
            return;
        }
        ensureChangelog();
        if (changelogOverlay == null) {
            return;
        }
        changelogOpen = true;
        changelogHost.setVisibility(View.VISIBLE);
        showPage(changelogOverlay, animate, settingsUnderlay());
    }

    private void closeChangelog() {
        if (changelogOverlay == null) {
            return;
        }
        changelogOpen = false;
        hidePage(changelogOverlay, true, () -> {
            if (!changelogOpen && changelogHost != null) {
                changelogHost.setVisibility(View.GONE);
            }
        }, settingsUnderlay());
    }

    private void applyAboutInsets(androidx.core.graphics.Insets bars) {
        if (aboutToolbar == null) {
            return;
        }
        applyPillToolbarInsets(aboutToolbar, bars);
        aboutList.setPadding(
            dp(20) + bars.left,
            dp(8),
            dp(20) + bars.right,
            0
        );
        aboutScroll.setPadding(
            0,
            0,
            0,
            dp(32) + bars.bottom
        );
    }

    private void applyChangelogInsets(androidx.core.graphics.Insets bars) {
        if (changelogToolbar == null) {
            return;
        }
        applyPillToolbarInsets(changelogToolbar, bars);
        changelogList.setPadding(
            dp(20) + bars.left,
            dp(8),
            dp(20) + bars.right,
            0
        );
        changelogScroll.setPadding(
            0,
            0,
            0,
            dp(32) + bars.bottom
        );
    }

    // keep the version in sync with build.gradle automatically, the release
    // workflow bumps it there and the apk reports its own versionName.
    private String appVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException exception) {
            return "";
        }
    }

    private void openUrl(String url) {        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (RuntimeException exception) {
            Toast.makeText(this, R.string.no_browser_available, Toast.LENGTH_SHORT).show();
        }
    }

    private void openBugReportMail() {
        String subject = "[Npltz Android] Bug report";
        String body = "Description:\n(what happened?)\n\n\n"
            + "Steps to reproduce:\n1. \n2. \n\n\n"
            + "Expected behaviour:\n(what did you expect to happen?)\n\n\n"
            + "Actual behaviour:\n(what actually happened?)\n\n\n"
            + "--------------------------------\n"
            + "App version: Npltz for Android " + appVersion() + "\n"
            + "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
            + "Android: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n";
        Uri uri = Uri.parse(DEV_EMAIL_URL)
            .buildUpon()
            .appendQueryParameter("subject", subject)
            .appendQueryParameter("body", body)
            .build();
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (RuntimeException exception) {
            Toast.makeText(this, R.string.no_mail_app_available, Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------- windowing

    private void applyWindowStyle() {
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(theme.bg));
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        WindowCompat.setDecorFitsSystemWindows(window, false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(attributes);
        }

        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
            window,
            window.getDecorView()
        );
        controller.setAppearanceLightStatusBars(theme.light);
        controller.setAppearanceLightNavigationBars(theme.light);
    }

    private androidx.core.graphics.Insets lastBars;
    private androidx.core.graphics.Insets appliedBars;
    private boolean appliedLandscape;

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
            );
            lastBars = bars;
            boolean landscape = isLandscape();
            // insets get re-dispatched whenever a dialog opens or closes, focus
            // changes, etc. re-applying identical values would force the top
            // and bottom bars to relayout and visibly jump, so bail out early.
            if (appliedBars != null
                && appliedBars.equals(bars)
                && appliedLandscape == landscape) {
                return insets;
            }
            appliedBars = bars;
            appliedLandscape = landscape;
            int page = dp(landscape ? 16 : 20);

            applyPillInsets(homeBar, bars);

            homeContent.setPadding(
                page + bars.left,
                0,
                page + bars.right,
                0
            );
            homeScroll.setPadding(0, 0, 0, dp(96) + bars.bottom);
            ViewGroup.LayoutParams scrollParams = homeScroll.getLayoutParams();
            if (scrollParams instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margin = (ViewGroup.MarginLayoutParams) scrollParams;
                margin.bottomMargin = 0;
                homeScroll.setLayoutParams(margin);
            }

            if (settingsOverlay != null) {
                applySettingsInsets(bars);
            }
            if (hideAdOverlay != null) {
                applyHideAdInsets(bars);
            }
            if (backupOverlay != null) {
                applyBackupInsets(bars);
            }
            if (aboutOverlay != null) {
                applyAboutInsets(bars);
            }
            if (changelogOverlay != null) {
                applyChangelogInsets(bars);
            }
            if (introOverlay != null) {
                applyIntroInsets(bars);
            }

            ViewGroup.LayoutParams raw = addEventButton.getLayoutParams();
            if (raw instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) raw;
                params.leftMargin = 0;
                params.rightMargin = dp(20) + bars.right;
                params.bottomMargin = dp(20) + bars.bottom;
                addEventButton.setLayoutParams(params);
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(rootView);
    }

    private void applySettingsInsets(androidx.core.graphics.Insets bars) {
        if (settingsToolbar == null) {
            return;
        }
        applyPillInsets(settingsBar, bars);
        settingsToolbar.setPadding(dp(8), 0, dp(8), 0);
        settingsList.setPadding(
            dp(20) + bars.left,
            dp(8),
            dp(20) + bars.right,
            0
        );
        settingsScroll.setPadding(
            0,
            0,
            0,
            dp(32) + bars.bottom
        );
    }

    private void applyPillInsets(View view, androidx.core.graphics.Insets bars) {
        if (view == null) {
            return;
        }
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) raw;
            params.height = dp(54);
            params.leftMargin = dp(16) + bars.left;
            params.rightMargin = dp(16) + bars.right;
            params.topMargin = dp(8) + bars.top;
            params.bottomMargin = dp(8);
            view.setLayoutParams(params);
        }
    }

    private void applyPillToolbarInsets(MaterialToolbar toolbar, androidx.core.graphics.Insets bars) {
        if (toolbar == null) {
            return;
        }
        applyPillInsets(toolbar, bars);
        toolbar.setPadding(dp(8), 0, dp(8), 0);
    }

    private int actionBarSize() {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(
            androidx.appcompat.R.attr.actionBarSize,
            value,
            true
        );
        return TypedValue.complexToDimensionPixelSize(
            value.data,
            getResources().getDisplayMetrics()
        );
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[] {Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_NOTIFICATIONS) {
            return;
        }
        boolean granted = grantResults.length > 0
            && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted && prefs.isNotifyEnabled()) {
            NotificationScheduler.scheduleDaily(
                this,
                prefs.getNotifyHour(),
                prefs.getNotifyMinute()
            );
        }
        if (granted && prefs.isPersistentNotifyEnabled()) {
            NotificationScheduler.showPersistent(this);
            NotificationScheduler.schedulePersistentRefresh(this);
        }
        if (granted) {
            EventNotifier.rescheduleAll(this);
        }
        Toast.makeText(
            this,
            getString(granted ? R.string.notifications_allowed : R.string.notifications_stay_off),
            Toast.LENGTH_SHORT
        ).show();
    }

    private boolean isLandscape() {
        return getResources().getConfiguration().orientation
            == Configuration.ORIENTATION_LANDSCAPE;
    }

    private int dp(float value) {
        return Ui.dp(this, value);
    }
}
