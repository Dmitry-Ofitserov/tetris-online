package com.tetris.common;

public class GameState {
    private int[][] grid;
    private int[][] currentPiece;
    private int currentX;
    private int currentY;
    private int[][] nextPiece;
    private int score;
    private int lines;
    private int level;
    private boolean gameOver;

    public GameState() {}

    public int[][] getGrid() { return grid; }
    public void setGrid(int[][] grid) { this.grid = grid; }

    public int[][] getCurrentPiece() { return currentPiece; }
    public void setCurrentPiece(int[][] currentPiece) { this.currentPiece = currentPiece; }

    public int getCurrentX() { return currentX; }
    public void setCurrentX(int currentX) { this.currentX = currentX; }

    public int getCurrentY() { return currentY; }
    public void setCurrentY(int currentY) { this.currentY = currentY; }

    public int[][] getNextPiece() { return nextPiece; }
    public void setNextPiece(int[][] nextPiece) { this.nextPiece = nextPiece; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getLines() { return lines; }
    public void setLines(int lines) { this.lines = lines; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    private int nextLevelProgress;

    public int getNextLevelProgress() { return nextLevelProgress; }
    public void setNextLevelProgress(int nextLevelProgress) { this.nextLevelProgress = nextLevelProgress; }

    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }
}