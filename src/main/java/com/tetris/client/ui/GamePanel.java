package com.tetris.client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import com.tetris.client.TetrisClient;
import com.tetris.common.TetrisConstants;
import com.tetris.common.GameState;
import com.tetris.common.messages.LeaderboardResponse.LeaderboardEntry;
import java.util.List;

public class GamePanel extends JPanel {
    private TetrisClient client;
    private GameState currentState;
    private int boardWidth = TetrisConstants.BOARD_WIDTH;
    private int boardHeight = TetrisConstants.BOARD_HEIGHT;
    private boolean gameActive;
    private int finalScore;
    private int finalLines;
    private List<LeaderboardEntry> leaderboardData;

    public GamePanel(TetrisClient client) {
        this.client = client;
        setFocusable(true);
        setBackground(Color.BLACK);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!gameActive) return;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT: client.getConnector().sendGameAction("LEFT"); break;
                    case KeyEvent.VK_RIGHT: client.getConnector().sendGameAction("RIGHT"); break;
                    case KeyEvent.VK_DOWN: client.getConnector().sendGameAction("DOWN"); break;
                    case KeyEvent.VK_UP: client.getConnector().sendGameAction("ROTATE"); break;
                    case KeyEvent.VK_SPACE: client.getConnector().sendGameAction("DROP"); break;
                }
            }
        });
    }

    private Color getLevelColor(int level) {
        float ratio = Math.min(3.0f, level / 15.0f);
        int r = (int)(255 * ratio);
        int g = (int)(255 * (1 - ratio * 0.7f));
        int b = (int)(255 * (1 - ratio));
        return new Color(r, g, b);
    }

    private void drawTile(Graphics g, int x, int y, int size, Color baseColor, int level) {
        Color tileColor = getLevelColor(level);

        g.setColor(tileColor);
        g.fillRect(x, y, size - 1, size - 1);

        int innerSize = size - 4;
        int innerX = x + 4;
        int innerY = y + 4;
        g.setColor(tileColor.brighter());
        g.fillRect(innerX, innerY, innerSize - 7, innerSize - 7);

        g.setColor(tileColor.darker());
        g.drawRect(x, y, size - 3, size - 3);
        g.setColor(tileColor.brighter().brighter());
        g.drawRect(innerX, innerY, innerSize - 7, innerSize - 7);
    }

    public void updateGameState(GameState state) {
        this.currentState = state;
        this.gameActive = !state.isGameOver();
        repaint();
    }

    public void gameOver(int finalScore, int linesCleared) {
        this.gameActive = false;
        this.finalScore = finalScore;
        this.finalLines = linesCleared;
        repaint();
        int result = JOptionPane.showConfirmDialog(this,
                "Game Over!\nScore: " + finalScore + "\nLines: " + linesCleared + "\nPlay again?",
                "Game Over", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            client.showGameSetup();
        } else {
            client.showMainMenu();
        }
    }

    public void setLeaderboardData(List<LeaderboardEntry> data) {
        this.leaderboardData = data;
    }

    public List<LeaderboardEntry> getLeaderboardData() {
        return leaderboardData;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentState == null) {
            g.setColor(Color.WHITE);
            g.drawString("Waiting for game to start...", 50, 200);
            return;
        }

        int panelWidth = getWidth();
        int panelHeight = getHeight();
        int currentLevel = currentState.getLevel();

        int infoWidth = 150;
        int availableWidth = panelWidth - infoWidth;
        int availableHeight = panelHeight;

        int cellSizeByWidth = availableWidth / boardWidth;
        int cellSizeByHeight = availableHeight / boardHeight;
        int cellSize = Math.min(cellSizeByWidth, cellSizeByHeight);
        if (cellSize < 1) cellSize = 1;

        int boardPixelWidth = boardWidth * cellSize;
        int boardPixelHeight = boardHeight * cellSize;

        int boardX = (availableWidth - boardPixelWidth) / 2;
        if (boardX < 0) boardX = 0;

        int boardY = (availableHeight - boardPixelHeight) / 2;
        if (boardY < 0) boardY = 0;

        int[][] grid = currentState.getGrid();
        for (int row = 0; row < boardHeight; row++) {
            for (int col = 0; col < boardWidth; col++) {
                int val = grid[row][col];
                if (val != 0) {
                    int x = boardX + col * cellSize;
                    int y = boardY + row * cellSize;
                    drawTile(g, x, y, cellSize, TetrisConstants.COLORS[val % TetrisConstants.COLORS.length], currentLevel);
                } else {
                    int x = boardX + col * cellSize;
                    int y = boardY + row * cellSize;
                    g.setColor(Color.DARK_GRAY);
                    g.fillRect(x, y, cellSize - 3, cellSize - 3);
                    g.setColor(Color.BLACK);
                    g.drawRect(x, y, cellSize - 3, cellSize - 3);
                }
            }
        }

        int infoX = panelWidth - infoWidth + 40;
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Score: " + currentState.getScore(), infoX, 30);
        g.drawString("Lines: " + currentState.getLines(), infoX, 55);
        g.drawString("Level: " + currentState.getLevel(), infoX, 80);

        int progress = currentState.getNextLevelProgress();
        g.setColor(Color.GRAY);
        g.fillRect(infoX, 95, 100, 12);

        Color levelColor = getLevelColor(currentLevel);
        g.setColor(levelColor);
        g.fillRect(infoX, 95, progress, 12);

        g.setColor(Color.WHITE);
        g.drawRect(infoX, 95, 100, 12);
        g.drawString("Next level: " + progress + "%", infoX, 130);

        g.drawString("Next:", infoX, 160);
        int[][] next = currentState.getNextPiece();
        if (next != null) {
            int previewSize = 20;
            int startX = infoX;
            int startY = 180;
            for (int row = 0; row < next.length; row++) {
                for (int col = 0; col < next[0].length; col++) {
                    if (next[row][col] != 0) {
                        int colorIdx = next[row][col];
                        g.setColor(getLevelColor(currentLevel));
                        g.fillRect(startX + col * previewSize, startY + row * previewSize, previewSize - 1, previewSize - 1);
                        g.setColor(getLevelColor(currentLevel).darker());
                        g.drawRect(startX + col * previewSize, startY + row * previewSize, previewSize - 1, previewSize - 1);
                    }
                }
            }
        }

        if (currentState.isGameOver()) {
            g.setColor(new Color(0,0,0,180));
            g.fillRect(0, 0, panelWidth, panelHeight);
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            String gameOverText = "GAME OVER";
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(gameOverText);
            g.drawString(gameOverText, (panelWidth - textWidth) / 2, panelHeight / 2);
        }
    }
}