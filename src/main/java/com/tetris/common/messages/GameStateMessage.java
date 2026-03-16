package com.tetris.common.messages;

import com.tetris.common.GameState;

public class GameStateMessage {
    private String type = "game_state";
    private GameState gameState;

    public GameStateMessage() {}
    public GameStateMessage(GameState gameState) {
        this.gameState = gameState;
    }

    public String getType() { return type; }
    public GameState getGameState() { return gameState; }
    public void setGameState(GameState gameState) { this.gameState = gameState; }
}