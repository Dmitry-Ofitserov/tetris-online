package com.tetris.common;

import java.awt.Color;

public class TetrisConstants {
    public static final int BOARD_WIDTH = 10;
    public static final int BOARD_HEIGHT = 20;

    public static final int[] SCORE_TABLE = {0, 40, 100, 300, 1200};

    public static final int BASE_DELAY_MS = 800;
    public static final double SPEED_FACTOR = 0.8;

    public static final Color[] COLORS = {
            new Color(0, 0, 0),
            new Color(0, 255, 255),
            new Color(0, 0, 255),
            new Color(255, 165, 0),
            new Color(255, 255, 0),
            new Color(0, 255, 0),
            new Color(255, 0, 0),
            new Color(128, 0, 128)
    };

    public static final int[][][] PIECES = {
            {{1,1,1,1}},
            {{1,1},{1,1}},
            {{0,1,0},{1,1,1}},
            {{1,0,0},{1,1,1}},
            {{0,0,1},{1,1,1}},
            {{0,1,1},{1,1,0}},
            {{1,1,0},{0,1,1}}
    };
}