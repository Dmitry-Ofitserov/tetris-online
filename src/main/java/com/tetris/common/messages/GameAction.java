package com.tetris.common.messages;

public class GameAction {
    private String type = "game_action";
    private String action;

    public GameAction() {}
    public GameAction(String action) {
        this.action = action;
    }

    public String getType() { return type; }
    public String getAction() { return action; }
}