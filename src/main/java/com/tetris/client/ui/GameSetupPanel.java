package com.tetris.client.ui;

import javax.swing.*;
import java.awt.*;
import com.tetris.client.TetrisClient;

public class GameSetupPanel extends JPanel {
    private TetrisClient client;
    private JSlider levelSlider;
    private JLabel levelValueLabel;
    private JTextField seedField;
    private JButton startButton;
    private JButton backButton;

    public GameSetupPanel(TetrisClient client) {
        this.client = client;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Game Setup");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(new JLabel("Starting Level:"), gbc);

        levelSlider = new JSlider(1, 20, 5);
        levelSlider.setMajorTickSpacing(5);
        levelSlider.setPaintTicks(true);
        levelSlider.setPaintLabels(true);
        gbc.gridx = 1;
        add(levelSlider, gbc);

        levelValueLabel = new JLabel("Current level: 5");
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(levelValueLabel, gbc);
        levelSlider.addChangeListener(e -> {
            int val = levelSlider.getValue();
            levelValueLabel.setText("Current level: " + val);
        });

        gbc.gridwidth = 1;
        gbc.gridy = 3;
        gbc.gridx = 0;
        add(new JLabel("Seed (optional):"), gbc);
        seedField = new JTextField(10);
        gbc.gridx = 1;
        add(seedField, gbc);

        startButton = new JButton("Start Game");
        backButton = new JButton("Back");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(startButton);
        buttonPanel.add(backButton);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);

        startButton.addActionListener(e -> startGame());
        backButton.addActionListener(e -> client.showMainMenu());
    }

    private void startGame() {
        int level = levelSlider.getValue();
        long seed;
        String seedText = seedField.getText().trim();
        if (seedText.isEmpty()) {
            seed = System.currentTimeMillis();
        } else {
            try {
                seed = Long.parseLong(seedText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid seed, using random");
                seed = System.currentTimeMillis();
            }
        }
        client.getConnector().sendStartGame(level, seed);
        client.showGame();
    }
}