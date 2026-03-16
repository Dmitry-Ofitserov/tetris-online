package com.tetris.common.messages;

public class GameOverMessage {
    private String type = "game_over";
    private int finalScore;
    private int linesCleared;

    public GameOverMessage() {}
    public GameOverMessage(int finalScore, int linesCleared) {
        this.finalScore = finalScore;
        this.linesCleared = linesCleared;
    }

    public String getType() { return type; }
    public int getFinalScore() { return finalScore; }
    public int getLinesCleared() { return linesCleared; }
}