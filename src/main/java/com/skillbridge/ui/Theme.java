package com.skillbridge.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class Theme {
    private static boolean darkMode = false;
    private static final List<Runnable> listeners = new ArrayList<>();

    // Brand & Accent Tokens
    public static final Color NAVY = new Color(0x11, 0x18, 0x27);          // #111827
    public static final Color INDIGO = new Color(0x63, 0x66, 0xF1);        // #6366F1
    public static final Color INDIGO_HOVER = new Color(0x4F, 0x46, 0xE5);  // #4F46E5
    public static final Color VIOLET = new Color(0x8B, 0x5C, 0xF6);        // #8B5CF6
    public static final Color CYAN = new Color(0x06, 0xB6, 0xD4);          // #06B6D4
    public static final Color SUCCESS = new Color(0x10, 0xB9, 0x81);       // #10B981
    public static final Color WARNING = new Color(0xF5, 0x9E, 0x0B);       // #F59E0B
    public static final Color DANGER = new Color(0xEF, 0x44, 0x44);        // #EF4444
    public static final Color WHITE = Color.WHITE;

    // Legacy aliases preserved for compatibility
    public static final Color BG = new Color(0xF8, 0xFA, 0xFC);
    public static final Color BLUE = INDIGO;
    public static final Color TEXT = new Color(0x1E, 0x29, 0x3B);
    public static final Color MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color GREEN = SUCCESS;

    private static final String FONT_FAMILY = resolveFontFamily();

    private Theme() {}

    private static String resolveFontFamily() {
        String[] preferred = {"Inter", "Segoe UI", "SF Pro Display", "Roboto", "SansSerif"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String p : preferred) {
            for (String a : available) {
                if (a.equalsIgnoreCase(p)) return a;
            }
        }
        return Font.SANS_SERIF;
    }

    public static boolean isDark() {
        return darkMode;
    }

    public static void addThemeListener(Runnable r) {
        listeners.add(r);
    }

    public static void removeThemeListener(Runnable r) {
        listeners.remove(r);
    }

    public static void applyTheme(boolean dark) {
        darkMode = dark;
        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.trackArc", 999);
            UIManager.put("ScrollBar.thumb", dark ? new Color(0x33, 0x41, 0x55) : new Color(0xCB, 0xD5, 0xE1));
            UIManager.put("ScrollBar.hoverThumbColor", dark ? new Color(0x47, 0x55, 0x69) : new Color(0x94, 0xA3, 0xB8));
            UIManager.put("ScrollBar.track", bg());
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.focusColor", INDIGO);
            UIManager.put("Panel.background", bg());
            UIManager.put("OptionPane.background", card());
            UIManager.put("OptionPane.messageForeground", text());
            UIManager.put("ComboBox.background", card());
            UIManager.put("ComboBox.foreground", text());
            UIManager.put("ComboBox.selectionBackground", indigoSoft());
            UIManager.put("ComboBox.selectionForeground", indigoText());
            UIManager.put("PopupMenu.background", card());
            UIManager.put("PopupMenu.borderColor", border());
            UIManager.put("ToolTip.background", dark ? new Color(0x0F, 0x17, 0x2A) : NAVY);
            UIManager.put("ToolTip.foreground", WHITE);
        } catch (Exception ignored) {
        }
        for (Window w : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(w);
        }
        for (Runnable r : new ArrayList<>(listeners)) {
            r.run();
        }
    }

    // Dynamic Color Tokens
    public static Color bg() {
        return darkMode ? new Color(0x0B, 0x11, 0x20) : new Color(0xF8, 0xFA, 0xFC); // #0B1120 / #F8FAFC
    }

    public static Color sidebar() {
        return darkMode ? new Color(0x0F, 0x17, 0x2A) : WHITE; // #0F172A / #FFFFFF
    }

    public static Color topbar() {
        return darkMode ? new Color(0x0F, 0x17, 0x2A) : WHITE;
    }

    public static Color card() {
        return darkMode ? new Color(0x1E, 0x29, 0x3B) : WHITE; // #1E293B / #FFFFFF
    }

    public static Color cardHover() {
        return darkMode ? new Color(0x25, 0x33, 0x49) : new Color(0xFA, 0xFB, 0xFF);
    }

    public static Color surfaceSubtle() {
        return darkMode ? new Color(0x16, 0x20, 0x32) : new Color(0xF1, 0xF5, 0xF9);
    }

    public static Color inputBg() {
        return darkMode ? new Color(0x0F, 0x17, 0x2A) : new Color(0xFF, 0xFF, 0xFF);
    }

    public static Color border() {
        return darkMode ? new Color(0x33, 0x41, 0x55) : new Color(0xE2, 0xE8, 0xF0); // #334155 / #E2E8F0
    }

    public static Color borderHover() {
        return darkMode ? new Color(0x4F, 0x46, 0xE5) : new Color(0xC7, 0xD2, 0xFE);
    }

    public static Color text() {
        return darkMode ? new Color(0xF8, 0xFA, 0xFC) : new Color(0x1E, 0x29, 0x3B); // #F8FAFC / #1E293B
    }

    public static Color textMuted() {
        return darkMode ? new Color(0x94, 0xA3, 0xB8) : new Color(0x64, 0x74, 0x8B); // #94A3B8 / #64748B
    }

    public static Color indigoSoft() {
        return darkMode ? new Color(0x1E, 0x1B, 0x4B) : new Color(0xEE, 0xF2, 0xFF);
    }

    public static Color indigoText() {
        return darkMode ? new Color(0xA5, 0xB4, 0xFC) : new Color(0x43, 0x38, 0xCA);
    }

    public static Color successSoft() {
        return darkMode ? new Color(0x06, 0x4E, 0x3B) : new Color(0xEC, 0xFD, 0xF5);
    }

    public static Color successText() {
        return darkMode ? new Color(0x6E, 0xE7, 0xB7) : new Color(0x04, 0x78, 0x57);
    }

    public static Color warningSoft() {
        return darkMode ? new Color(0x45, 0x1A, 0x03) : new Color(0xFF, 0xFB, 0xEB);
    }

    public static Color warningText() {
        return darkMode ? new Color(0xFC, 0xD3, 0x4D) : new Color(0xB4, 0x53, 0x09);
    }

    public static Color dangerSoft() {
        return darkMode ? new Color(0x45, 0x0A, 0x0A) : new Color(0xFE, 0xF2, 0xF2);
    }

    public static Color dangerText() {
        return darkMode ? new Color(0xFC, 0xA5, 0xA5) : new Color(0xB9, 0x1C, 0x1C);
    }

    public static Color shadowColor() {
        return darkMode ? new Color(0, 0, 0, 55) : new Color(15, 23, 42, 14);
    }

    // Typography Helpers
    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static Font displayFont() { return font(Font.BOLD, 28); }
    public static Font h1Font() { return font(Font.BOLD, 22); }
    public static Font h2Font() { return font(Font.BOLD, 17); }
    public static Font h3Font() { return font(Font.BOLD, 15); }
    public static Font bodyFont() { return font(Font.PLAIN, 14); }
    public static Font bodyMediumFont() { return font(Font.BOLD, 14); }
    public static Font smallFont() { return font(Font.PLAIN, 13); }
    public static Font captionFont() { return font(Font.BOLD, 11); }

    // Legacy compatibility helpers
    public static void styleButton(JButton b, boolean primary) {
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(primary ? WHITE : text());
        b.setBackground(primary ? INDIGO : surfaceSubtle());
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JLabel title(String s) {
        JLabel l = new JLabel(s);
        l.setFont(h1Font());
        l.setForeground(text());
        return l;
    }

    public static JLabel muted(String s) {
        JLabel l = new JLabel(s);
        l.setFont(smallFont());
        l.setForeground(textMuted());
        return l;
    }

    public static Color blend(Color a, Color b, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio));
        int r = Math.round(a.getRed() * (1 - t) + b.getRed() * t);
        int g = Math.round(a.getGreen() * (1 - t) + b.getGreen() * t);
        int bl = Math.round(a.getBlue() * (1 - t) + b.getBlue() * t);
        int al = Math.round(a.getAlpha() * (1 - t) + b.getAlpha() * t);
        return new Color(r, g, bl, al);
    }
}
