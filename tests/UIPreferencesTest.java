import org.junit.jupiter.api.Test;
import util.UIPreferences;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UIPreferencesTest {
    @Test
    void rejectsInvalidFontScaleAndPageSize() {
        UIPreferences.setFontScalePercent(200);
        UIPreferences.setPageSize(3);

        assertEquals(100, UIPreferences.getFontScalePercent());
        assertEquals(20, UIPreferences.getPageSize());
    }
}
