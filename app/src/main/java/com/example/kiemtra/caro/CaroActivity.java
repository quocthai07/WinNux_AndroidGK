package com.example.kiemtra.caro;

import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Point;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class CaroActivity extends AppCompatActivity {
    private CaroGame caroGame;
    private CaroBoardView view;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        caroGame = new CaroGame();
        Point size = new Point();
        getWindowManager().getDefaultDisplay().getSize(size);
        int w = size.x / CaroGame.SIDE;

        ButtonHandler bh = new ButtonHandler();
        view = new CaroBoardView(this, w, CaroGame.SIDE, bh);
        view.setStatusText(caroGame.result());
        setContentView(view);
    }



    public void update(int row, int col) {
        int play = caroGame.play(row, col);
        if (play == 1) {
            view.setButtonText(row, col, Color.parseColor("#2980B9"), "X");
        } else if (play == 2) {
            view.setButtonText(row, col, Color.parseColor("#E67E22"), "O");
        }
        if (caroGame.isGameOver()) {
            view.setStatusBackgroundColor(Color.RED);
            view.enableButtons(false);
            view.setStatusText(caroGame.result());
            showNewGameDialog();
        }
    }

    public void showNewGameDialog(){
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("This is fun");
        alert.setMessage("Play again?");
        PlayDialog playDialog = new PlayDialog();
        alert.setPositiveButton("YES", playDialog);
        alert.setNegativeButton("NO", playDialog);
        alert.show();
    }

    private class ButtonHandler implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            for (int row = 0; row < CaroGame.SIDE; row++) {
                for (int col = 0; col < CaroGame.SIDE; col++) {
                    // Ép kiểu View v về (Button) để truyền vào hàm isButton
                    if (view.isButton((Button) v, row, col)) {
                        update(row, col);
                    }
                }
            }
        }
    }

     private class PlayDialog implements DialogInterface.OnClickListener{
        @Override
        public void onClick(DialogInterface dialog, int id) {
            if(id == -1){ // Yes button
                caroGame.resetGame();
                view.enableButtons(true);
                view.resetButtons();
                view.setBackgroundColor(Color.GREEN);
                view.setStatusText(caroGame.result());
            } else if (id == -2) {
                CaroActivity.this.finish();
            }
        }
    }
}
