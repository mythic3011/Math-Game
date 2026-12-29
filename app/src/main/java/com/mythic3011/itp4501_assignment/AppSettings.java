package com.mythic3011.itp4501_assignment;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

import java.util.Locale;

/** One preference store and one mapping from settings to application behavior. */
public final class AppSettings {
    private AppSettings() { }

    private static SharedPreferences preferences(Context context) {
        // Activity context attachment reads settings before preferences can be inflated.
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    private static boolean enabled(Context context, int key) {
        return preferences(context).getBoolean(context.getString(key),
                context.getResources().getBoolean(R.bool.default_preference_enabled));
    }

    public static boolean audioEnabled(Context context) {
        return enabled(context, R.string.preference_sound);
    }

    public static boolean vibrationEnabled(Context context) {
        return enabled(context, R.string.preference_vibration);
    }

    public static boolean notificationsEnabled(Context context) {
        return enabled(context, R.string.preference_notifications);
    }

    public static Context localizedContext(Context context) {
        String language = preferences(context).getString(context.getString(R.string.preference_language),
                context.getString(R.string.default_language));
        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(Locale.forLanguageTag(language));
        return context.createConfigurationContext(configuration);
    }

    public static String appearanceToken(Context context) {
        SharedPreferences values = preferences(context);
        return values.getString(context.getString(R.string.preference_theme), context.getString(R.string.default_theme))
                + ":" + values.getString(context.getString(R.string.preference_language), context.getString(R.string.default_language));
    }

    public static void applyTheme(AppCompatActivity activity) {
        String theme = preferences(activity).getString(activity.getString(R.string.preference_theme),
                activity.getString(R.string.default_theme));
        int style;
        int night = AppCompatDelegate.MODE_NIGHT_NO;
        switch (theme) {
            case "light": style = R.style.Theme_MathGame_Light; break;
            case "dark":
                style = R.style.Theme_MathGame_Dark;
                night = AppCompatDelegate.MODE_NIGHT_YES;
                break;
            case "pixel": style = R.style.Theme_MathGame_Pixel; break;
            case "cloudflare": style = R.style.Theme_MathGame_Cloudflare; break;
            case "cloudflare_dark":
                style = R.style.Theme_MathGame_CloudflareDark;
                night = AppCompatDelegate.MODE_NIGHT_YES;
                break;
            case "tailwind": style = R.style.Theme_MathGame_Tailwind; break;
            case "system":
                style = R.style.Theme_MathGame;
                night = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                break;
            default:
                // A stale preference from an older build must not block every screen.
                Log.w("AppSettings", "Unsupported stored theme, using system default");
                style = R.style.Theme_MathGame;
                night = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                break;
        }
        activity.getDelegate().setLocalNightMode(night);
        activity.setTheme(style);
    }
}
