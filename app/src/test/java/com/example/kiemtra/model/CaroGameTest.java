package com.example.kiemtra.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class CaroGameTest {

    /** Đánh lần lượt các ô {row, col}, X đi trước. */
    private static CaroGame playAll(int[][] moves) {
        CaroGame g = new CaroGame();
        for (int[] m : moves) {
            assertTrue("nước đi phải hợp lệ", g.play(m[0], m[1]) != 0);
        }
        return g;
    }

    @Test
    public void xGoesFirstAndTurnsAlternate() {
        CaroGame g = new CaroGame();
        assertEquals(CaroGame.X, g.getTurn());
        assertEquals(CaroGame.X, g.play(0, 0));
        assertEquals(CaroGame.O, g.getTurn());
    }

    @Test
    public void occupiedCellIsRejectedAndTurnUnchanged() {
        CaroGame g = new CaroGame();
        g.play(4, 4);
        assertEquals(0, g.play(4, 4));
        assertEquals(CaroGame.O, g.getTurn());
    }

    @Test
    public void fiveHorizontalAtRightEdgeWins() {
        CaroGame g = playAll(new int[][]{
                {0, 5}, {1, 0}, {0, 6}, {1, 1}, {0, 7}, {1, 2}, {0, 8}, {1, 3}, {0, 9}});
        assertEquals(CaroGame.X, g.getWinner());
        assertTrue(g.isGameOver());
        assertEquals("ván đã kết thúc thì không đánh tiếp", 0, g.play(5, 5));
    }

    @Test
    public void fourInARowDoesNotWin() {
        CaroGame g = playAll(new int[][]{{0, 0}, {5, 5}, {0, 1}, {5, 7}, {0, 2}, {6, 9}, {0, 3}});
        assertFalse(g.isGameOver());
    }

    @Test
    public void fiveVerticalAtBottomEdgeWinsForO() {
        CaroGame g = playAll(new int[][]{
                {0, 0}, {5, 9}, {0, 2}, {6, 9}, {0, 4}, {7, 9}, {0, 6}, {8, 9}, {2, 2}, {9, 9}});
        assertEquals(CaroGame.O, g.getWinner());
    }

    @Test
    public void mainDiagonalFromCornerWins() {
        CaroGame g = playAll(new int[][]{
                {0, 0}, {0, 9}, {1, 1}, {1, 9}, {2, 2}, {2, 9}, {3, 3}, {4, 9}, {4, 4}});
        assertEquals(CaroGame.X, g.getWinner());
    }

    @Test
    public void antiDiagonalFromBottomLeftCornerWins() {
        // Đánh ô giữa chuỗi sau cùng để kiểm tra đếm cả hai phía
        CaroGame g = playAll(new int[][]{
                {9, 0}, {0, 0}, {8, 1}, {0, 2}, {6, 3}, {0, 4}, {5, 4}, {0, 6}, {7, 2}});
        assertEquals(CaroGame.X, g.getWinner());
    }

    @Test
    public void fullBoardWithoutFiveIsDraw() {
        // Mẫu ((row / 2) + col) % 2: chuỗi dài nhất là 2 theo mọi hướng, mỗi bên 50 ô
        List<int[]> xs = new ArrayList<>();
        List<int[]> os = new ArrayList<>();
        for (int r = 0; r < CaroGame.SIDE; r++) {
            for (int c = 0; c < CaroGame.SIDE; c++) {
                ((r / 2 + c) % 2 == 0 ? xs : os).add(new int[]{r, c});
            }
        }
        CaroGame g = new CaroGame();
        for (int i = 0; i < xs.size(); i++) {
            assertFalse(g.isGameOver());
            g.play(xs.get(i)[0], xs.get(i)[1]);
            g.play(os.get(i)[0], os.get(i)[1]);
        }
        assertEquals(0, g.getWinner());
        assertTrue(g.isDraw());
    }

    @Test
    public void winOnLastCellCountsAsWinNotDraw() {
        // Hàng 0-8 theo mẫu hòa, hàng cuối "XOOOOOXXXX": nước thứ 100 (O ở 9,3) vừa lấp đầy bàn vừa tạo 5 quân
        String lastRow = "XOOOOOXXXX";
        List<int[]> xs = new ArrayList<>();
        List<int[]> os = new ArrayList<>();
        for (int r = 0; r < CaroGame.SIDE; r++) {
            for (int c = 0; c < CaroGame.SIDE; c++) {
                if (r == 9 && c == 3) {
                    continue; // để dành làm nước cuối
                }
                boolean isX = r == 9 ? lastRow.charAt(c) == 'X' : (r / 2 + c) % 2 == 0;
                (isX ? xs : os).add(new int[]{r, c});
            }
        }
        os.add(new int[]{9, 3});
        CaroGame g = new CaroGame();
        for (int i = 0; i < xs.size(); i++) {
            // play trả về 0 nếu ván kết thúc sớm, nên 2 dòng này cũng bắt lỗi kết thúc trước nước 100
            assertEquals(CaroGame.X, g.play(xs.get(i)[0], xs.get(i)[1]));
            assertEquals(CaroGame.O, g.play(os.get(i)[0], os.get(i)[1]));
        }
        assertEquals(CaroGame.O, g.getWinner());
        assertFalse("bàn đầy nhưng có 5 quân thì phải là thắng, không phải hòa", g.isDraw());
    }

    @Test
    public void resetStartsNewGameWithX() {
        CaroGame g = playAll(new int[][]{
                {0, 5}, {1, 0}, {0, 6}, {1, 1}, {0, 7}, {1, 2}, {0, 8}, {1, 3}, {0, 9}});
        g.resetGame();
        assertFalse(g.isGameOver());
        assertEquals(CaroGame.X, g.getTurn());
        assertEquals(CaroGame.X, g.play(0, 5));
    }
}
