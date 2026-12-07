package com.example.kiemtra.model;

/** Luật chơi Caro: bàn SIDE x SIDE, thắng khi có ít nhất WIN quân liên tiếp. */
public class CaroGame {
    public static final int SIDE = 10;
    public static final int WIN = 5;
    public static final int X = 1;
    public static final int O = 2;

    // 4 hướng: ngang, dọc, chéo chính, chéo phụ
    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

    private final int[][] game = new int[SIDE][SIDE];
    private int turn;
    private int moves;
    private int winner;

    public CaroGame() {
        resetGame();
    }

    public void resetGame() {
        for (int row = 0; row < SIDE; row++) {
            for (int col = 0; col < SIDE; col++) {
                game[row][col] = 0;
            }
        }
        turn = X;
        moves = 0;
        winner = 0;
    }

    /** Đánh vào ô (row, col). Trả về người vừa đánh, hoặc 0 nếu nước đi không hợp lệ (lượt giữ nguyên). */
    public int play(int row, int col) {
        if (isGameOver() || row < 0 || col < 0 || row >= SIDE || col >= SIDE || game[row][col] != 0) {
            return 0;
        }
        int player = turn;
        game[row][col] = player;
        moves++;
        // Kiểm tra thắng trước, hòa sau (isDraw dựa vào winner == 0)
        if (isWinningMove(row, col)) {
            winner = player;
        }
        turn = (player == X) ? O : X;
        return player;
    }

    private boolean isWinningMove(int row, int col) {
        int player = game[row][col];
        for (int[] d : DIRECTIONS) {
            int count = 1 + count(row, col, d[0], d[1], player) + count(row, col, -d[0], -d[1], player);
            if (count >= WIN) {
                return true;
            }
        }
        return false;
    }

    private int count(int row, int col, int dRow, int dCol, int player) {
        int n = 0;
        int r = row + dRow;
        int c = col + dCol;
        while (r >= 0 && c >= 0 && r < SIDE && c < SIDE && game[r][c] == player) {
            n++;
            r += dRow;
            c += dCol;
        }
        return n;
    }

    public int getTurn() {
        return turn;
    }

    public int getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return winner == 0 && moves == SIDE * SIDE;
    }

    public boolean isGameOver() {
        return winner != 0 || isDraw();
    }
}
