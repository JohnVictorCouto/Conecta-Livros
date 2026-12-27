package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.util.Locale;
import util.Tradutor;
import util.UIPreferences;

/**
 * Define a paleta, tipografia e operações de desenho compartilhadas
 * pelas telas para manter uma apresentação visual uniforme.
 */
public class UITheme {

    // ─── Cores principais ──────────────────────────────────────────────────────
    public static Color BG_APP        = new Color(248, 249, 252);
    public static Color BG_WHITE      = new Color(255, 255, 255);
    public static Color BG_CARD       = new Color(255, 255, 255);

    public static Color NAV_BG        = new Color(255, 255, 255);
    public static Color NAV_BORDER    = new Color(229, 231, 235);

    public static Color ACCENT        = new Color(37, 99, 235);
    public static Color ACCENT_HOVER  = new Color(29, 78, 216);
    public static Color ACCENT_LIGHT  = new Color(239, 246, 255);
    public static Color ACCENT_TEXT   = new Color(37, 99, 235);

    // Cores semânticas para diferenciar disponibilidade, empréstimo e alertas.
    public static final Color SUCCESS       = new Color(22, 163, 74);
    public static final Color SUCCESS_BG    = new Color(220, 252, 231);
    public static final Color DANGER        = new Color(220, 38, 38);
    public static final Color DANGER_BG     = new Color(254, 226, 226);
    public static final Color WARNING       = new Color(217, 119, 6);
    public static final Color WARNING_BG    = new Color(254, 243, 199);

    // Paleta de etiquetas de gênero, escolhida para distingui-las sem perder legibilidade.
    public static final Color BADGE_FANTASIA_BG   = new Color(237, 233, 254);
    public static final Color BADGE_FANTASIA_FG   = new Color(109, 40, 217);
    public static final Color BADGE_ROMANCE_BG    = new Color(252, 231, 243);
    public static final Color BADGE_ROMANCE_FG    = new Color(157, 23, 77);
    public static final Color BADGE_FICCAO_BG     = new Color(220, 252, 231);
    public static final Color BADGE_FICCAO_FG     = new Color(21, 128, 61);
    public static final Color BADGE_DEFAULT_BG    = new Color(243, 244, 246);
    public static final Color BADGE_DEFAULT_FG    = new Color(55, 65, 81);

    // Cores de apoio aos cartões que resumem indicadores do acervo.
    public static final Color STAT_BLUE_BG  = new Color(239, 246, 255);
    public static final Color STAT_GREEN_BG = new Color(220, 252, 231);
    public static final Color STAT_RED_BG   = new Color(254, 226, 226);
    public static final Color STAT_PURPLE_BG= new Color(237, 233, 254);
    public static final Color STAT_BLUE_FG  = new Color(37, 99, 235);
    public static final Color STAT_GREEN_FG = new Color(22, 163, 74);
    public static final Color STAT_RED_FG   = new Color(220, 38, 38);
    public static final Color STAT_PURPLE_FG= new Color(109, 40, 217);

    // Texto
    public static Color TEXT_PRIMARY   = new Color(17, 24, 39);
    public static Color TEXT_SECONDARY = new Color(75, 85, 99);
    public static Color TEXT_MUTED     = new Color(148, 163, 184);
    public static Color TEXT_WHITE     = Color.WHITE;

    // Bordas
    public static Color BORDER        = new Color(229, 231, 235);
    public static Color BORDER_FOCUS  = new Color(37, 99, 235);
    public static Color DIVIDER       = new Color(243, 244, 246);

    // ─── Fontes ────────────────────────────────────────────────────────────────
    public static Font fontAppTitle()    { return font(Font.BOLD, 20); }
    public static Font fontPageTitle()   { return font(Font.BOLD, 24); }
    public static Font fontSubtitle()    { return font(Font.PLAIN, 13); }
    public static Font fontBody()        { return font(Font.PLAIN, 13); }
    public static Font fontBodyBold()    { return font(Font.BOLD, 13); }
    public static Font fontSmall()       { return font(Font.PLAIN, 11); }
    public static Font fontSmallBold()   { return font(Font.BOLD, 11); }
    public static Font fontButton()      { return font(Font.BOLD, 13); }
    public static Font fontNavItem()     { return font(Font.PLAIN, 13); }
    public static Font fontStat()        { return font(Font.BOLD, 28); }
    public static Font fontStatLabel()   { return font(Font.PLAIN, 12); }
    public static Font fontBookTitle()   { return font(Font.BOLD, 14); }
    public static Font fontBookAuthor()  { return font(Font.PLAIN, 12); }
    public static Font fontBadge()       { return font(Font.BOLD, 11); }
    public static Font fontTableHeader() { return font(Font.BOLD, 12); }
    public static Font fontTableCell()   { return font(Font.PLAIN, 13); }

    public static Font fontForLocale(Locale locale, int style, int size) {
        String family = locale != null && "ja".equals(locale.getLanguage())
            ? "Yu Gothic UI" : "Segoe UI";
        return new Font(family, style, size);
    }

    private static Font font(int style, int size) {
        int scale = UIPreferences.getFontScalePercent();
        int scaled = Math.max(8, Math.round(size * scale / 100f));
        return fontForLocale(Tradutor.getIdioma(), style, scaled);
    }

    public static void applyLightTheme() {
        BG_APP = new Color(248, 249, 252);
        BG_WHITE = Color.WHITE;
        BG_CARD = Color.WHITE;
        NAV_BG = Color.WHITE;
        NAV_BORDER = new Color(229, 231, 235);
        ACCENT = new Color(37, 99, 235);
        ACCENT_HOVER = new Color(29, 78, 216);
        ACCENT_LIGHT = new Color(239, 246, 255);
        ACCENT_TEXT = new Color(37, 99, 235);
        TEXT_PRIMARY = new Color(17, 24, 39);
        TEXT_SECONDARY = new Color(75, 85, 99);
        TEXT_MUTED = new Color(156, 163, 175);
        BORDER = new Color(229, 231, 235);
        BORDER_FOCUS = new Color(37, 99, 235);
        DIVIDER = new Color(243, 244, 246);
        aplicarDefaultsSwing();
    }

    private static void aplicarDefaultsSwing() {
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Label.disabledForeground", TEXT_MUTED);
        UIManager.put("Panel.background", BG_APP);
        UIManager.put("Panel.foreground", TEXT_PRIMARY);
        UIManager.put("CheckBox.foreground", TEXT_PRIMARY);
        UIManager.put("RadioButton.foreground", TEXT_PRIMARY);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("ToggleButton.foreground", TEXT_PRIMARY);
        UIManager.put("Menu.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.disabledForeground", TEXT_MUTED);
        UIManager.put("MenuItem.selectionForeground", TEXT_PRIMARY);
        UIManager.put("MenuItem.selectionBackground", ACCENT_LIGHT);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
        UIManager.put("List.foreground", TEXT_PRIMARY);
        UIManager.put("Spinner.foreground", TEXT_PRIMARY);
        UIManager.put("Slider.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_WHITE);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
        UIManager.put("PasswordField.background", BG_WHITE);
        UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", TEXT_PRIMARY);
        UIManager.put("TextArea.background", BG_WHITE);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", BG_WHITE);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("Table.background", BG_WHITE);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", ACCENT_LIGHT);
        UIManager.put("Table.selectionForeground", ACCENT_TEXT);
        UIManager.put("TableHeader.background", BG_APP);
        UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
        UIManager.put("OptionPane.background", BG_APP);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("TitledBorder.titleColor", TEXT_SECONDARY);
        UIManager.put("ToolTip.background", BG_CARD);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
    }

    public static void aplicarContrasteRecursivo(Component component) {
        if (component == null) return;
        if (component instanceof JTextArea area) {
            area.setForeground(TEXT_PRIMARY);
            area.setBackground(BG_WHITE);
            area.setCaretColor(TEXT_PRIMARY);
        } else if (component instanceof JTextField field) {
            field.setForeground(TEXT_PRIMARY);
            field.setBackground(BG_WHITE);
            field.setCaretColor(TEXT_PRIMARY);
        } else if (component instanceof JCheckBox check) {
            check.setForeground(TEXT_PRIMARY);
        } else if (component instanceof JRadioButton radio) {
            radio.setForeground(TEXT_PRIMARY);
        } else if (component instanceof JComponent jc && jc.getBorder() instanceof javax.swing.border.TitledBorder border) {
            border.setTitleColor(TEXT_SECONDARY);
        } else if (component instanceof JComboBox<?> combo) {
            combo.setForeground(TEXT_PRIMARY);
            combo.setBackground(BG_WHITE);
        } else if (component instanceof JTable table) {
            table.setForeground(TEXT_PRIMARY);
            table.setBackground(BG_WHITE);
            table.setSelectionBackground(ACCENT_LIGHT);
            table.setSelectionForeground(ACCENT_TEXT);
            if (table.getTableHeader() != null) {
                table.getTableHeader().setForeground(TEXT_SECONDARY);
                table.getTableHeader().setBackground(BG_APP);
            }
        }

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                aplicarContrasteRecursivo(child);
            }
        }
    }

    // ─── Desenho compartilhado de elementos visuais ───────────────────────────
    public static void enableAA(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static void fillRounded(Graphics2D g2, Color c, int x, int y, int w, int h, int r) {
        g2.setColor(c);
        g2.fillRoundRect(x, y, w, h, r, r);
    }

    public static void drawRounded(Graphics2D g2, Color c, float stroke, int x, int y, int w, int h, int r) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(stroke));
        g2.drawRoundRect(x, y, w - 1, h - 1, r, r);
    }

    public static Color badgeBg(String genero) {
        if (genero == null) return BADGE_DEFAULT_BG;
        String g = genero.toLowerCase();
        if (g.contains("fanta"))  return BADGE_FANTASIA_BG;
        if (g.contains("roman"))  return BADGE_ROMANCE_BG;
        if (g.contains("fic"))    return BADGE_FICCAO_BG;
        return BADGE_DEFAULT_BG;
    }

    public static Color badgeFg(String genero) {
        if (genero == null) return BADGE_DEFAULT_FG;
        String g = genero.toLowerCase();
        if (g.contains("fanta"))  return BADGE_FANTASIA_FG;
        if (g.contains("roman"))  return BADGE_ROMANCE_FG;
        if (g.contains("fic"))    return BADGE_FICCAO_FG;
        return BADGE_DEFAULT_FG;
    }
}
