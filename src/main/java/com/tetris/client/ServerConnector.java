package com.tetris.client;

import java.io.*;
import java.net.Socket;
import com.google.gson.Gson;
import com.tetris.common.messages.*;
import com.tetris.common.GameState;
import javax.swing.SwingUtilities;

public class ServerConnector {
    private TetrisClient client;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Thread listenerThread;
    private Gson gson;
    private boolean connected;
    private int userId;
    private String username;
    private int highScore;
    private int gamesPlayed;

    public ServerConnector(TetrisClient client) {
        this.client = client;
        this.gson = new Gson();
    }

    public void connect(String host, int port, ConnectionCallback callback) {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;

            listenerThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        final String msg = line;
                        SwingUtilities.invokeLater(() -> handleIncomingMessage(msg));
                    }
                    SwingUtilities.invokeLater(() -> client.connectionLost());
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> client.connectionLost());
                }
            });
            listenerThread.start();
            callback.onSuccess();
        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }

    private void handleIncomingMessage(String json) {
        try {
            BaseMessage base = gson.fromJson(json, BaseMessage.class);
            if (base == null) return;

            switch (base.getType()) {
                case "login_response":
                    LoginResponse loginResp = gson.fromJson(json, LoginResponse.class);
                    if (loginResp.isSuccess()) {
                        this.userId = loginResp.getUserId();
                        this.username = loginResp.getUsername();
                        this.highScore = loginResp.getHighScore();
                        this.gamesPlayed = loginResp.getGamesPlayed();
                        client.showMainMenu();
                    } else {
                        client.showLoginScreen();
                        javax.swing.JOptionPane.showMessageDialog(null, loginResp.getError());
                    }
                    break;
                case "register_response":
                    RegisterResponse regResp = gson.fromJson(json, RegisterResponse.class);
                    if (regResp.isSuccess()) {
                        javax.swing.JOptionPane.showMessageDialog(null, "Registration successful! Please login.");
                        client.showLoginScreen();
                    } else {
                        javax.swing.JOptionPane.showMessageDialog(null, regResp.getError());
                    }
                    break;
                case "game_state":
                    GameStateMessage stateMsg = gson.fromJson(json, GameStateMessage.class);
                    client.getGamePanel().updateGameState(stateMsg.getGameState());
                    break;
                case "game_over":
                    GameOverMessage gameOverMsg = gson.fromJson(json, GameOverMessage.class);
                    client.getGamePanel().gameOver(gameOverMsg.getFinalScore(), gameOverMsg.getLinesCleared());
                    break;
                case "stats_update":
                    StatsUpdateMessage statsMsg = gson.fromJson(json, StatsUpdateMessage.class);
                    this.highScore = statsMsg.getHighScore();
                    this.gamesPlayed = statsMsg.getGamesPlayed();
                    if (client.getMainMenuPanel() != null) {
                        client.getMainMenuPanel().refreshStats();
                    }
                    break;
                case "leaderboard_response":
                    LeaderboardResponse lbResp = gson.fromJson(json, LeaderboardResponse.class);
                    client.getGamePanel().setLeaderboardData(lbResp.getEntries());
                    break;
                case "error":
                    ErrorMessage err = gson.fromJson(json, ErrorMessage.class);
                    javax.swing.JOptionPane.showMessageDialog(null, err.getMessage());
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendLogin(String username, String password) {
        sendMessage(new LoginRequest(username, password));
    }

    public void sendRegister(String username, String password) {
        sendMessage(new RegisterRequest(username, password));
    }

    public void sendStartGame(int level, long seed) {
        sendMessage(new StartGameRequest(level, seed));
    }

    public void sendGameAction(String action) {
        sendMessage(new GameAction(action));
    }

    public void sendLeaderboardRequest() {
        sendMessage(new LeaderboardRequest());
    }

    private void sendMessage(Object obj) {
        if (out != null) {
            out.println(gson.toJson(obj));
        }
    }

    public void disconnect() {
        connected = false;
        try {
            if (socket != null) socket.close();
        } catch (Exception e) {}
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public int getHighScore() { return highScore; }
    public int getGamesPlayed() { return gamesPlayed; }

    public interface ConnectionCallback {
        void onSuccess();
        void onError(String error);
    }

    private static class BaseMessage {
        private String type;
        public String getType() { return type; }
    }
}