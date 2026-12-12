package com.skillbridge;

import com.skillbridge.db.Database;
import com.skillbridge.ui.LoginFrame;
import com.skillbridge.ui.Theme;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                Theme.applyTheme(Theme.isDark());
                Database.configure();
                new LoginFrame();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not connect to MySQL.\nCheck MySQL is running and src/main/resources/db.properties is correct.\n\n" + e.getMessage(),
                        "Startup error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
