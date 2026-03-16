package com.tetris.common.messages;

public class LoginResponse {
    private String type = "login_response";
    private boolean success;
    private int userId;
    private String username;
    private int highScore;
    private int gamesPlayed;
    private String error;

    public LoginResponse() {}

    public String getType() { return type; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getHighScore() { return highScore; }
    public void setHighScore(int highScore) { this.highScore = highScore; }
    public int getGamesPlayed() { return gamesPlayed; }
    public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = gamesPlayed; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}