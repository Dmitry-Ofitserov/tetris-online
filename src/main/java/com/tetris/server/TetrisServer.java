package com.tetris.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class TetrisServer {
    private static TetrisServer instance;
    private ServerSocket serverSocket;
    private Map<ClientHandler, PlayerSession> clients = new HashMap<>();
    private int port = 8888;
    private boolean running;

    private TetrisServer() {}

    public static TetrisServer getInstance() {
        if (instance == null) {
            instance = new TetrisServer();
        }
        return instance;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("Server started on port " + port);
            DatabaseManager.getInstance().init();

            while (running) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
                clients.put(handler, null);
                System.out.println("New client connected. Total: " + clients.size());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        running = false;
        try {
            serverSocket.close();
        } catch (Exception e) {}
    }

    public void removeClient(ClientHandler handler) {
        clients.remove(handler);
        System.out.println("Client disconnected. Remaining: " + clients.size());
    }

    public void setPlayerSession(ClientHandler handler, PlayerSession session) {
        clients.put(handler, session);
    }

    public PlayerSession getPlayerSession(ClientHandler handler) {
        return clients.get(handler);
    }

    public static void main(String[] args) {
        TetrisServer.getInstance().start();
    }
}