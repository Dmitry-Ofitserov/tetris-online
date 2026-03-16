package com.tetris.server;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import com.tetris.common.GameState;
import com.tetris.common.messages.GameStateMessage;
import com.tetris.common.messages.GameOverMessage;

public class GameRoom {
    private ClientHandler client;
    private PlayerSession session;
    private GameEngine engine;
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> tickTask;
    private int level;
    private long seed;
    private boolean running;

    public GameRoom(ClientHandler client, PlayerSession session, int level, long seed) {
        this.client = client;
        this.session = session;
        this.level = level;
        this.seed = seed;
        this.engine = new GameEngine(level, seed);
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public GameEngine getEngine() { return engine; }

    public void start() {
        running = true;
        scheduleTick();
        sendFullState();
    }

    private void scheduleTick() {
        int delayMs = engine.getCurrentDelayMs();
        if (tickTask != null) {
            tickTask.cancel(false);
        }
        tickTask = scheduler.scheduleAtFixedRate(() -> {
            if (running) {
                tick();
            }
        }, delayMs, delayMs, TimeUnit.MILLISECONDS);
    }

    private void tick() {
        synchronized (engine) {
            if (engine.isGameOver()) {
                endGame();
                return;
            }
            engine.applyGravity();
            sendFullState();
            int newDelay = engine.getCurrentDelayMs();
            if (newDelay != engine.getPreviousDelayMs()) {
                scheduleTick();
            }
        }
    }

    public void handleAction(String action) {
        synchronized (engine) {
            if (engine.isGameOver()) return;
            switch (action) {
                case "LEFT": engine.moveLeft(); break;
                case "RIGHT": engine.moveRight(); break;
                case "DOWN": engine.moveDown(); break;
                case "ROTATE": engine.rotate(); break;
                case "DROP": engine.hardDrop(); break;
            }
            sendFullState();
        }
    }

    private void sendFullState() {
        GameState state = engine.getGameState();
        GameStateMessage msg = new GameStateMessage(state);
        client.sendMessage(msg);
    }

    private void endGame() {
        System.out.println("[DEBUG] GameRoom.endGame() called");
        running = false;
        if (tickTask != null) {
            tickTask.cancel(false);
        }
        scheduler.shutdown();
        int finalScore = engine.getScore();
        int lines = engine.getLines();
        System.out.println("[DEBUG] Final score: " + finalScore + ", lines: " + lines);
        GameOverMessage msg = new GameOverMessage(finalScore, lines);
        client.sendMessage(msg);
        client.gameFinished(this, finalScore, lines);
    }

    public void stop() {
        running = false;
        if (tickTask != null) {
            tickTask.cancel(false);
        }
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }

    public int getLevel() { return level; }
    public long getSeed() { return seed; }
}