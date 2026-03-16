package com.tetris.server;

import java.util.Random;
import com.tetris.common.TetrisConstants;
import com.tetris.common.Piece;
import com.tetris.common.GameState;

public class GameEngine {
    private int[][] board;
    private Piece currentPiece;
    private int currentX, currentY;
    private Piece nextPiece;
    private Random rng;
    private int score;
    private int lines;
    private int level;
    private boolean gameOver;
    private int previousDelayMs;
    private int piecesPlaced;
    private static final int PIECES_PER_LEVEL = 10;

    public GameEngine(int startLevel, long seed) {
        this.board = new int[TetrisConstants.BOARD_HEIGHT][TetrisConstants.BOARD_WIDTH];
        this.level = startLevel;
        this.rng = new Random(seed);
        this.score = 0;
        this.lines = 0;
        this.gameOver = false;
        this.nextPiece = Piece.randomPiece(rng);
        spawnNewPiece();
    }

    private void spawnNewPiece() {
        currentPiece = nextPiece;
        nextPiece = Piece.randomPiece(rng);
        currentX = TetrisConstants.BOARD_WIDTH / 2 - currentPiece.getShape()[0].length / 2;
        currentY = 0;
        if (collision()) {
            gameOver = true;
        }
    }

    private boolean collision() {
        int[][] shape = currentPiece.getShape();
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[0].length; col++) {
                if (shape[row][col] != 0) {
                    int boardRow = currentY + row;
                    int boardCol = currentX + col;
                    if (boardRow >= TetrisConstants.BOARD_HEIGHT || boardCol < 0 ||
                            boardCol >= TetrisConstants.BOARD_WIDTH || boardRow < 0) {
                        return true;
                    }
                    if (boardRow >= 0 && board[boardRow][boardCol] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void mergePiece() {
        int[][] shape = currentPiece.getShape();
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[0].length; col++) {
                if (shape[row][col] != 0) {
                    int boardRow = currentY + row;
                    int boardCol = currentX + col;
                    if (boardRow >= 0 && boardRow < TetrisConstants.BOARD_HEIGHT &&
                            boardCol >= 0 && boardCol < TetrisConstants.BOARD_WIDTH) {
                        board[boardRow][boardCol] = shape[row][col];
                    }
                }
            }
        }
        clearLines();
        piecesPlaced++;
        if (piecesPlaced >= PIECES_PER_LEVEL) {
            piecesPlaced = 0;
            level++;
        }
        spawnNewPiece();
    }

    private void clearLines() {
        int linesCleared = 0;
        for (int row = TetrisConstants.BOARD_HEIGHT - 1; row >= 0; ) {
            boolean full = true;
            for (int col = 0; col < TetrisConstants.BOARD_WIDTH; col++) {
                if (board[row][col] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                for (int r = row; r > 0; r--) {
                    System.arraycopy(board[r-1], 0, board[r], 0, TetrisConstants.BOARD_WIDTH);
                }
                for (int col = 0; col < TetrisConstants.BOARD_WIDTH; col++) {
                    board[0][col] = 0;
                }
                linesCleared++;
            } else {
                row--;
            }
        }
        if (linesCleared > 0) {
            lines += linesCleared;
            int points = TetrisConstants.SCORE_TABLE[linesCleared] * (level + 1);
            score += points;
            int newLevel = lines / 10;
            if (newLevel > level) {
                level = newLevel;
            }
        }
    }

    public void moveLeft() {
        currentX--;
        if (collision()) {
            currentX++;
        }
    }

    public void moveRight() {
        currentX++;
        if (collision()) {
            currentX--;
        }
    }

    public void moveDown() {
        currentY++;
        if (collision()) {
            currentY--;
            mergePiece();
        }
    }

    public void rotate() {
        Piece rotated = currentPiece.rotate();
        int[][] originalShape = currentPiece.getShape();
        currentPiece = rotated;
        if (collision()) {
            currentPiece = new Piece(originalShape);
        }
    }

    public void hardDrop() {
        while (!collision()) {
            currentY++;
        }
        currentY--;
        mergePiece();
    }

    public void applyGravity() {
        if (!gameOver) {
            moveDown();
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getScore() {
        return score;
    }

    public int getLines() {
        return lines;
    }

    public int getLevel() {
        return level;
    }

    public int getCurrentDelayMs() {
        return (int)(TetrisConstants.BASE_DELAY_MS * Math.pow(TetrisConstants.SPEED_FACTOR, level));
    }

    public int getPreviousDelayMs() {
        return previousDelayMs;
    }

    public GameState getGameState() {
        GameState state = new GameState();
        int[][] gridCopy = new int[TetrisConstants.BOARD_HEIGHT][TetrisConstants.BOARD_WIDTH];
        for (int i = 0; i < TetrisConstants.BOARD_HEIGHT; i++) {
            System.arraycopy(board[i], 0, gridCopy[i], 0, TetrisConstants.BOARD_WIDTH);
        }
        int[][] pieceShape = currentPiece.getShape();
        for (int row = 0; row < pieceShape.length; row++) {
            for (int col = 0; col < pieceShape[0].length; col++) {
                if (pieceShape[row][col] != 0) {
                    int boardRow = currentY + row;
                    int boardCol = currentX + col;
                    if (boardRow >= 0 && boardRow < TetrisConstants.BOARD_HEIGHT &&
                            boardCol >= 0 && boardCol < TetrisConstants.BOARD_WIDTH) {
                        gridCopy[boardRow][boardCol] = pieceShape[row][col];
                    }
                }
            }
        }
        state.setGrid(gridCopy);
        state.setCurrentPiece(currentPiece.getShape());
        state.setCurrentX(currentX);
        state.setCurrentY(currentY);
        state.setNextPiece(nextPiece.getShape());
        state.setScore(score);
        state.setLines(lines);
        state.setLevel(level);
        state.setGameOver(gameOver);
        int progress = (piecesPlaced * 100) / PIECES_PER_LEVEL;
        state.setNextLevelProgress(progress);
        return state;
    }
}