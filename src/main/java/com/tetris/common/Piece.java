package com.tetris.common;

import java.util.Random;

public class Piece {
    private int[][] shape;

    public Piece(int[][] shape) {
        this.shape = shape;
    }

    public static Piece randomPiece(Random rng) {
        int type = rng.nextInt(TetrisConstants.PIECES.length);
        int[][] shape = TetrisConstants.PIECES[type];
        int[][] copy = new int[shape.length][shape[0].length];
        for (int i = 0; i < shape.length; i++)
            System.arraycopy(shape[i], 0, copy[i], 0, shape[i].length);
        return new Piece(copy);
    }

    public int[][] getShape() { return shape; }

    public Piece rotate() {
        int rows = shape.length, cols = shape[0].length;
        int[][] rotated = new int[cols][rows];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                rotated[j][rows - 1 - i] = shape[i][j];
        return new Piece(rotated);
    }
}