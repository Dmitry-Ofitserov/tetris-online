package com.tetris.client.ui;

import javax.swing.*;
import java.awt.*;
import com.tetris.client.TetrisClient;

public class OptionsPanel extends JPanel {
    private TetrisClient client;
    private JCheckBox darkModeCheckBox;
    private JCheckBox fullscreenCheckBox;
    private JComboBox<String> resolutionCombo;
    private JButton saveButton;
    private JButton backButton;

    public OptionsPanel(TetrisClient client) {
        this.client = client;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Options");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(new JLabel("Dark Mode:"), gbc);
        darkModeCheckBox = new JCheckBox();
        darkModeCheckBox.setSelected(client.getThemeManager().isDarkMode());
        gbc.gridx = 1;
        add(darkModeCheckBox, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        add(new JLabel("Fullscreen:"), gbc);
        fullscreenCheckBox = new JCheckBox();
        gbc.gridx = 1;
        add(fullscreenCheckBox, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        add(new JLabel("Resolution:"), gbc);
        resolutionCombo = new JComboBox<>(new String[]{"800x600", "1024x768", "1280x720"});
        gbc.gridx = 1;
        add(resolutionCombo, gbc);

        saveButton = new JButton("Save");
        backButton = new JButton("Back");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);

        saveButton.addActionListener(e -> saveOptions());
        backButton.addActionListener(e -> client.showMainMenu());
    }

    private void saveOptions() {
        client.getThemeManager().setDarkMode(darkModeCheckBox.isSelected());
        client.applyTheme();

        if (fullscreenCheckBox.isSelected()) {
            GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(client.getFrame());
        } else {
            GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(null);
            String res = (String) resolutionCombo.getSelectedItem();
            String[] parts = res.split("x");
            int width = Integer.parseInt(parts[0]);
            int height = Integer.parseInt(parts[1]);
            client.getFrame().setSize(width, height);
            client.getFrame().setLocationRelativeTo(null);
        }
        JOptionPane.showMessageDialog(this, "Options saved");
    }
}