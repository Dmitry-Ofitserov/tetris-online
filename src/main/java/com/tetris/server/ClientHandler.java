package com.tetris.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import com.google.gson.Gson;
import com.tetris.common.messages.*;
import java.io.IOException;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Gson gson;
    private PlayerSession session;
    private GameRoom currentGame;
    private boolean authenticated;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.gson = new Gson();
        this.authenticated = false;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String line;
            while ((line = in.readLine()) != null) {
                handleMessage(line);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected");
        } finally {
            cleanup();
        }
    }

    private void handleMessage(String json) {
        try {
            BaseMessage base = gson.fromJson(json, BaseMessage.class);
            if (base == null) return;

            switch (base.getType()) {
                case "login":
                    LoginRequest loginReq = gson.fromJson(json, LoginRequest.class);
                    handleLogin(loginReq);
                    break;
                case "register":
                    RegisterRequest regReq = gson.fromJson(json, RegisterRequest.class);
                    handleRegister(regReq);
                    break;
                case "start_game":
                    if (authenticated) {
                        StartGameRequest startReq = gson.fromJson(json, StartGameRequest.class);
                        handleStartGame(startReq);
                    }
                    break;
                case "game_action":
                    if (authenticated && currentGame != null) {
                        GameAction action = gson.fromJson(json, GameAction.class);
                        handleGameAction(action);
                    }
                    break;
                case "leaderboard":
                    if (authenticated) {
                        handleLeaderboard();
                    }
                    break;
                default:
                    sendError("Unknown message type");
            }
        } catch (Exception e) {
            sendError("Invalid message format");
        }
    }

    private void handleLogin(LoginRequest req) {
        DatabaseManager db = DatabaseManager.getInstance();
        int userId = db.authenticateUser(req.getUsername(), req.getPassword());
        if (userId > 0) {
            authenticated = true;
            session = new PlayerSession(userId, req.getUsername());
            TetrisServer.getInstance().setPlayerSession(this, session);

            int highScore = db.getHighScore(userId);
            int gamesPlayed = db.getGamesPlayed(userId);

            LoginResponse resp = new LoginResponse();
            resp.setSuccess(true);
            resp.setUserId(userId);
            resp.setUsername(req.getUsername());
            resp.setHighScore(highScore);
            resp.setGamesPlayed(gamesPlayed);
            sendMessage(resp);
        } else {
            LoginResponse resp = new LoginResponse();
            resp.setSuccess(false);
            resp.setError("Invalid username or password");
            sendMessage(resp);
        }
    }

    private void handleRegister(RegisterRequest req) {
        DatabaseManager db = DatabaseManager.getInstance();
        int userId = db.createUser(req.getUsername(), req.getPassword());
        if (userId > 0) {
            RegisterResponse resp = new RegisterResponse();
            resp.setSuccess(true);
            resp.setUserId(userId);
            sendMessage(resp);
        } else {
            RegisterResponse resp = new RegisterResponse();
            resp.setSuccess(false);
            resp.setError("Username already exists");
            sendMessage(resp);
        }
    }

    private void handleStartGame(StartGameRequest req) {
        if (currentGame != null) {
            currentGame.stop();
        }
        currentGame = new GameRoom(this, session, req.getLevel(), req.getSeed());
        currentGame.start();
    }

    private void handleGameAction(GameAction action) {
        if (currentGame != null) {
            currentGame.handleAction(action.getAction());
        }
    }

    private void handleLeaderboard() {
        DatabaseManager db = DatabaseManager.getInstance();
        var entries = db.getLeaderboard();
        LeaderboardResponse resp = new LeaderboardResponse(entries);
        sendMessage(resp);
    }

    public void sendMessage(Object obj) {
        out.println(gson.toJson(obj));
    }

    private void sendError(String message) {
        ErrorMessage err = new ErrorMessage(message);
        sendMessage(err);
    }

    public void gameFinished(GameRoom game, int finalScore, int linesCleared) {
        System.out.println("[DEBUG] gameFinished called: score=" + finalScore + ", lines=" + linesCleared);
        if (currentGame == game) {
            currentGame = null;
            DatabaseManager db = DatabaseManager.getInstance();
            db.saveGame(session.getUserId(), finalScore, linesCleared, game.getLevel(), game.getSeed());

            int[] stats = db.getUserStats(session.getUserId());
            StatsUpdateMessage statsMsg = new StatsUpdateMessage(stats[0], stats[1]);
            sendMessage(statsMsg);
        } else {
            System.out.println("[DEBUG] gameFinished ignored - currentGame mismatch");
        }
    }

    private void cleanup() {
        if (currentGame != null) {
            int finalScore = currentGame.getEngine().getScore();
            int lines = currentGame.getEngine().getLines();
            DatabaseManager.getInstance().saveGame(session.getUserId(), finalScore, lines, currentGame.getLevel(), currentGame.getSeed());
            currentGame.stop();
            currentGame = null;
        }
        try {
            if (currentGame != null) {
                currentGame.stop();
            }
            TetrisServer.getInstance().removeClient(this);
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (Exception e) {}
    }

    private static class BaseMessage {
        private String type;
        public String getType() { return type; }
    }
}