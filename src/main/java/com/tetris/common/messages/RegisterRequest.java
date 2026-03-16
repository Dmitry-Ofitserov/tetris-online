package com.tetris.common.messages;

public class RegisterRequest {
    private String type = "register";
    private String username;
    private String password;

    public RegisterRequest() {}
    public RegisterRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getType() { return type; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}