package com.tetris.common.messages;

public class StartGameRequest {
    private String type = "start_game";
    private int level;
    private long seed;

    public StartGameRequest() {}
    public StartGameRequest(int level, long seed) {
        this.level = level;
        this.seed = seed;
    }

    public String getType() { return type; }
    public int getLevel() { return level; }
    public long getSeed() { return seed; }
}