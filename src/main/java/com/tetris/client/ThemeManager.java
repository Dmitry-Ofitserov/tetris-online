package com.tetris.client;

import java.awt.Color;
import java.util.prefs.Preferences;
import javax.swing.*;

public class ThemeManager {
    private Preferences prefs;
    private boolean darkMode;

    public ThemeManager() {
        prefs = Preferences.userNodeForPackage(ThemeManager.class);
        darkMode = prefs.getBoolean("darkMode", false);
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        prefs.putBoolean("darkMode", darkMode);
    }

    public void applyTheme(JFrame frame) {
        if (darkMode) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                UIManager.put("control", new Color(43, 43, 43));
                UIManager.put("info", new Color(43, 43, 43));
                UIManager.put("nimbusBase", new Color(18, 30, 49));
                UIManager.put("nimbusAlertYellow", new Color(248, 187, 0));
                UIManager.put("nimbusDisabledText", new Color(128, 128, 128));
                UIManager.put("nimbusFocus", new Color(115, 164, 209));
                UIManager.put("nimbusGreen", new Color(176, 179, 50));
                UIManager.put("nimbusInfoBlue", new Color(66, 139, 221));
                UIManager.put("nimbusLightBackground", new Color(18, 30, 49));
                UIManager.put("nimbusOrange", new Color(191, 98, 4));
                UIManager.put("nimbusRed", new Color(169, 46, 34));
                UIManager.put("nimbusSelectedText", new Color(255, 255, 255));
                UIManager.put("nimbusSelectionBackground", new Color(57, 105, 138));
                UIManager.put("text", new Color(255, 255, 255));
                UIManager.put("background", new Color(43, 43, 43));
                SwingUtilities.updateComponentTreeUI(frame);
            } catch (Exception e) {}
        } else {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                SwingUtilities.updateComponentTreeUI(frame);
            } catch (Exception e) {}
        }
    }

    public void applyTheme(JPanel panel) {
        if (darkMode) {
            panel.setBackground(new Color(43, 43, 43));
            panel.setForeground(Color.WHITE);
        } else {
            panel.setBackground(null);
            panel.setForeground(null);
        }
        for (java.awt.Component comp : panel.getComponents()) {
            if (comp instanceof JPanel) {
                applyTheme((JPanel)comp);
            } else if (comp instanceof JLabel) {
                if (darkMode) comp.setForeground(Color.WHITE);
                else comp.setForeground(null);
            }
        }
    }
}