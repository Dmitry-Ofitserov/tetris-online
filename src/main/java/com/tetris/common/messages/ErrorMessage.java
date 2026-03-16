package com.tetris.common.messages;

public class ErrorMessage {
    private String type = "error";
    private String message;

    public ErrorMessage() {}
    public ErrorMessage(String message) {
        this.message = message;
    }

    public String getType() { return type; }
    public String getMessage() { return message; }
}