package com.tetris.common.messages;

public class LoginRequest {
    private String type = "login";
    private String username;
    private String password;

    public LoginRequest() {}
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getType() { return type; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}