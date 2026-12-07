package com.example.kiemtra.caro;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ScrollView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kiemtra.R;

public class CaroActivity extends AppCompatActivity {
    private static final int COLOR_X = Color.parseColor("#2980B9");
    private static final int COLOR_O = Color.parseColor("#E67E22");
    private static final int COLOR_PLAYING = Color.parseColor("#2ECC71");

    private CaroGame caroGame;
    private CaroBoardView view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        caroGame = new CaroGame();

        int screen = Math.min(getResources().getDisplayMetrics().widthPixels,
                getResources().getDisplayMetrics().heightPixels);
        int cellSize = screen / CaroGame.SIDE;

        view = new CaroBoardView(this, cellSize, CaroGame.SIDE,
                v -> {
                    int index = (Integer) v.getTag();
                    update(index / CaroGame.SIDE, index % CaroGame.SIDE);
                },
                v -> newGame());

        // ScrollView để khi xoay ngang vẫn kéo xuống được tới nút Ván mới
        ScrollView root = new ScrollView(this);
        root.setClipToPadding(false);
        root.addView(view);
        // targetSdk 35+ luôn vẽ tràn viền: nội dung nằm sau cả ActionBar, inset trên đã gồm thanh trạng thái + ActionBar
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        setContentView(root);
        showTurn();
    }

    private static String symbol(int player) {
        return player == CaroGame.X ? "X" : "O";
    }

    private void showTurn() {
        view.setStatus(getString(R.string.caro_turn, symbol(caroGame.getTurn())), COLOR_PLAYING);
    }

    public void update(int row, int col) {
        int player = caroGame.play(row, col);
        if (player == 0) {
            return; // ô đã đánh hoặc ván đã kết thúc: không đổi lượt
        }
        view.setCell(row, col, player == CaroGame.X ? COLOR_X : COLOR_O, symbol(player));

        if (caroGame.isGameOver()) {
            String result = caroGame.getWinner() != 0
                    ? getString(R.string.caro_win, symbol(caroGame.getWinner()))
                    : getString(R.string.caro_draw);
            view.enableCells(false);
            view.setStatus(result, Color.RED);
            showResultDialog(result);
        } else {
            showTurn();
        }
    }

    private void newGame() {
        caroGame.resetGame();
        view.clearCells();
        view.enableCells(true);
        showTurn();
    }

    private void showResultDialog(String result) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.caro_game_over)
                .setMessage(result)
                .setPositiveButton(R.string.caro_play_again, (dialog, which) -> newGame())
                .setNegativeButton(R.string.caro_close, null)
                .show();
    }
}
