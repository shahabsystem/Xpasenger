package cl.coders.faketraveler;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeUtil {
    private static final String THEME_KEY = "themeMode";
    public static final String SYSTEM = "system";
    public static final String LIGHT = "light";
    public static final String DARK = "dark";

    private ThemeUtil() { }

    public static void applySavedTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(MainActivity.sharedPrefKey, Context.MODE_PRIVATE);
        applyMode(prefs.getString(THEME_KEY, SYSTEM));
    }

    public static void saveAndApply(Context context, String mode) {
        context.getSharedPreferences(MainActivity.sharedPrefKey, Context.MODE_PRIVATE)
                .edit().putString(THEME_KEY, mode).apply();
        applyMode(mode);
    }

    private static void applyMode(String mode) {
        if (DARK.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if (LIGHT.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }
}
