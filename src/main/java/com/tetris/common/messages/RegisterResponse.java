package com.tetris.common.messages;

public class RegisterResponse {
    private String type = "register_response";
    private boolean success;
    private int userId;
    private String error;

    public RegisterResponse() {}

    public String getType() { return type; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}