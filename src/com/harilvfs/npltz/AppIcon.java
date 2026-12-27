// launcher icon choices and the launcher activities behind them.
package com.harilvfs.npltz;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

public final class AppIcon {
    public final String key;
    public final String component;
    public final int nameRes;
    public final int subtitleRes;
    public final int previewRes;
    public final int splashRes;

    private AppIcon(
        String key, String component, int nameRes, int subtitleRes,
        int previewRes, int splashRes
    ) {
        this.key = key;
        this.component = component;
        this.nameRes = nameRes;
        this.subtitleRes = subtitleRes;
        this.previewRes = previewRes;
        this.splashRes = splashRes;
    }

    public static final AppIcon MOCHA = new AppIcon(
        "mocha", "com.harilvfs.npltz.MainActivityMocha",
        R.string.icon_mocha, R.string.icon_mocha_subtitle,
        R.drawable.ic_icon_preview_mocha,
        R.drawable.ic_splash_logo
    );

    public static final AppIcon LATTE = new AppIcon(
        "latte", "com.harilvfs.npltz.MainActivityLatte",
        R.string.icon_latte, R.string.icon_latte_subtitle,
        R.drawable.ic_icon_preview_latte,
        R.drawable.ic_splash_logo_latte
    );

    public static final AppIcon MONO = new AppIcon(
        "mono", "com.harilvfs.npltz.MainActivityMono",
        R.string.icon_mono, R.string.icon_mono_subtitle,
        R.drawable.ic_icon_preview_mono,
        R.drawable.ic_splash_logo_mono
    );

    public static final AppIcon CLASSIC = new AppIcon(
        "classic", "com.harilvfs.npltz.MainActivityClassic",
        R.string.icon_classic, R.string.icon_classic_subtitle,
        R.drawable.ic_icon_preview_classic,
        R.drawable.ic_splash_logo_classic
    );

    public static final AppIcon[] ALL = {MOCHA, LATTE, MONO, CLASSIC};

    public static AppIcon byKey(String key) {
        if (key != null) {
            for (AppIcon option : ALL) {
                if (option.key.equals(key)) {
                    return option;
                }
            }
        }
        return MOCHA;
    }

    public static void apply(Context context, AppIcon selected) {
        PackageManager manager = context.getPackageManager();
        if (manager == null || selected == null) {
            return;
        }
        String pkg = context.getPackageName();
        ComponentName active = new ComponentName(pkg, selected.component);
        if (manager.getComponentEnabledSetting(active)
            != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
            manager.setComponentEnabledSetting(
                active,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            );
        }
        for (AppIcon option : ALL) {
            if (option == selected) {
                continue;
            }
            ComponentName alias = new ComponentName(pkg, option.component);
            if (manager.getComponentEnabledSetting(alias)
                != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                manager.setComponentEnabledSetting(
                    alias,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                );
            }
        }
    }
}
