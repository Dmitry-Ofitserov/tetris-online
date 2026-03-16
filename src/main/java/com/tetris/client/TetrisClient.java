package com.tetris.client;

import javax.swing.*;
import com.tetris.client.ui.*;
import java.awt.CardLayout;

public class TetrisClient {
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private ServerConnector connector;
    private ThemeManager themeManager;
    private ConnectionPanel connectionPanel;
    private LoginPanel loginPanel;
    private MainMenuPanel mainMenuPanel;
    private GameSetupPanel gameSetupPanel;
    private GamePanel gamePanel;
    private LeaderboardPanel leaderboardPanel;
    private OptionsPanel optionsPanel;

    public TetrisClient() {
        themeManager = new ThemeManager();
        connector = new ServerConnector(this);
        initializeUI();
    }

    private void initializeUI() {
        frame = new JFrame("Tetris Online");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        connectionPanel = new ConnectionPanel(this);
        loginPanel = new LoginPanel(this);
        mainMenuPanel = new MainMenuPanel(this);
        gameSetupPanel = new GameSetupPanel(this);
        gamePanel = new GamePanel(this);
        leaderboardPanel = new LeaderboardPanel(this);
        optionsPanel = new OptionsPanel(this);

        mainPanel.add(connectionPanel, "connection");
        mainPanel.add(loginPanel, "login");
        mainPanel.add(mainMenuPanel, "mainMenu");
        mainPanel.add(gameSetupPanel, "gameSetup");
        mainPanel.add(gamePanel, "game");
        mainPanel.add(leaderboardPanel, "leaderboard");
        mainPanel.add(optionsPanel, "options");

        frame.add(mainPanel);
        applyTheme();
        frame.setVisible(true);
        showConnectionScreen();
    }

    public JFrame getFrame() { return frame; }

    public void showConnectionScreen() {
        cardLayout.show(mainPanel, "connection");
    }

    public void showLoginScreen() {
        cardLayout.show(mainPanel, "login");
    }

    public void showMainMenu() {
        mainMenuPanel.refreshStats();
        cardLayout.show(mainPanel, "mainMenu");
    }

    public void showGameSetup() {
        cardLayout.show(mainPanel, "gameSetup");
    }

    public void showGame() {
        cardLayout.show(mainPanel, "game");
        gamePanel.requestFocus();
    }

    public MainMenuPanel getMainMenuPanel() { return mainMenuPanel; }

    public void showLeaderboard() {
        leaderboardPanel.refresh();
        cardLayout.show(mainPanel, "leaderboard");
    }

    public void showOptions() {
        cardLayout.show(mainPanel, "options");
    }

    public void applyTheme() {
        themeManager.applyTheme(frame);
        for (java.awt.Component comp : mainPanel.getComponents()) {
            if (comp instanceof JPanel) {
                themeManager.applyTheme((JPanel)comp);
            }
        }
        frame.repaint();
    }

    public void connectionLost() {
        JOptionPane.showMessageDialog(frame, "Connection to server lost.");
        connector.disconnect();
        showConnectionScreen();
    }

    public ServerConnector getConnector() { return connector; }
    public GamePanel getGamePanel() { return gamePanel; }
    public ThemeManager getThemeManager() { return themeManager; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TetrisClient());
    }
}