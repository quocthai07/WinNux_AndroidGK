package com.example.kiemtra.controller;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kiemtra.R;
import com.example.kiemtra.model.CaroGame;
import com.example.kiemtra.view.CaroBoardView;

/** Controller: chuyển thao tác tới Model và đưa trạng thái trả về lên View. */
public class CaroActivity extends AppCompatActivity {
    private static final int COLOR_X = R.color.toolbox_primary;
    private static final int COLOR_O = R.color.toolbox_accent;
    private static final int COLOR_PLAYING = R.color.toolbox_hero;

    private CaroGame caroGame;
    private CaroBoardView view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        boolean lightMode = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(lightMode);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(lightMode);
        setContentView(R.layout.activity_caro);
        setSupportActionBar(findViewById(R.id.caro_toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.menu_caro);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
            getSupportActionBar().setHomeActionContentDescription(R.string.caro_ui_back);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (root, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            root.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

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
        FrameLayout content = findViewById(R.id.caro_content);
        content.addView(view, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        showTurn();
    }

    private static String symbol(int player) {
        return player == CaroGame.X ? "X" : "O";
    }

    private void showTurn() {
        view.setStatus(getString(R.string.caro_turn, symbol(caroGame.getTurn())),
                ContextCompat.getColor(this, COLOR_PLAYING));
    }

    public void update(int row, int col) {
        int player = caroGame.play(row, col);
        if (player == 0) {
            return; // ô đã đánh hoặc ván đã kết thúc: không đổi lượt
        }
        view.setCell(row, col, ContextCompat.getColor(this,
                player == CaroGame.X ? COLOR_X : COLOR_O), symbol(player));

        if (caroGame.isGameOver()) {
            String result = caroGame.getWinner() != 0
                    ? getString(R.string.caro_win, symbol(caroGame.getWinner()))
                    : getString(R.string.caro_draw);
            view.enableCells(false);
            view.setStatus(result, ContextCompat.getColor(this, R.color.toolbox_hero));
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

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
