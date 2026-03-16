package com.tetris.client.ui;

import javax.swing.*;
import java.awt.*;
import com.tetris.client.TetrisClient;

public class MainMenuPanel extends JPanel {
    private TetrisClient client;
    private JLabel statsLabel;

    public MainMenuPanel(TetrisClient client) {
        this.client = client;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Main Menu");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(title, gbc);

        statsLabel = new JLabel();
        gbc.gridy = 1;
        add(statsLabel, gbc);

        JButton playButton = new JButton("PLAY");
        playButton.setFont(new Font("Arial", Font.BOLD, 18));
        playButton.setPreferredSize(new Dimension(200, 50));
        gbc.gridy = 2;
        add(playButton, gbc);

        JButton leaderboardButton = new JButton("Leaderboard");
        leaderboardButton.setPreferredSize(new Dimension(200, 40));
        gbc.gridy = 3;
        add(leaderboardButton, gbc);

        JButton optionsButton = new JButton("Options");
        optionsButton.setPreferredSize(new Dimension(200, 40));
        gbc.gridy = 4;
        add(optionsButton, gbc);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setPreferredSize(new Dimension(200, 40));
        gbc.gridy = 5;
        add(logoutButton, gbc);

        playButton.addActionListener(e -> client.showGameSetup());
        leaderboardButton.addActionListener(e -> client.showLeaderboard());
        optionsButton.addActionListener(e -> client.showOptions());
        logoutButton.addActionListener(e -> logout());

        refreshStats();
    }

    public void refreshStats() {
        int highScore = client.getConnector().getHighScore();
        int gamesPlayed = client.getConnector().getGamesPlayed();
        statsLabel.setText("High Score: " + highScore + "   Games Played: " + gamesPlayed);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            client.getConnector().disconnect();
            client.showConnectionScreen();
        }
    }
}