package com.tetris.common.messages;

public class StatsUpdateMessage {
    private String type = "stats_update";
    private int highScore;
    private int gamesPlayed;

    public StatsUpdateMessage() {}

    public StatsUpdateMessage(int highScore, int gamesPlayed) {
        this.highScore = highScore;
        this.gamesPlayed = gamesPlayed;
    }

    public String getType() { return type; }
    public int getHighScore() { return highScore; }
    public int getGamesPlayed() { return gamesPlayed; }
}