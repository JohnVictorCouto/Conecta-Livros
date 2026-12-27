package util;

import java.util.prefs.Preferences;

public final class UIPreferences {
    private static final Preferences PREFERENCES =
        Preferences.userNodeForPackage(UIPreferences.class);

    private UIPreferences() {}

    public static int getFontScalePercent() {
        try {
            int value = PREFERENCES.getInt("ui.font_scale", 100);
            return value < 90 || value > 130 ? 100 : value;
        } catch (RuntimeException ex) {
            return 100;
        }
    }

    public static void setFontScalePercent(int percent) {
        int normalized = percent < 90 || percent > 130 ? 100 : percent;
        try {
            PREFERENCES.putInt("ui.font_scale", normalized);
        } catch (RuntimeException ex) {
            System.err.println("Não foi possível salvar o tamanho da fonte: " + ex.getMessage());
        }
    }

    public static int getPageSize() {
        try {
            int value = PREFERENCES.getInt("ui.page_size", 20);
            return value < 10 || value > 100 ? 20 : value;
        } catch (RuntimeException ex) {
            return 20;
        }
    }

    public static void setPageSize(int size) {
        int normalized = size < 10 || size > 100 ? 20 : size;
        try {
            PREFERENCES.putInt("ui.page_size", normalized);
        } catch (RuntimeException ex) {
            System.err.println("Não foi possível salvar o tamanho da página: " + ex.getMessage());
        }
    }
}
