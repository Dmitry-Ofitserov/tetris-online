package com.tetris.server;

public class PlayerSession {
    private int userId;
    private String username;

    public PlayerSession(int userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
}