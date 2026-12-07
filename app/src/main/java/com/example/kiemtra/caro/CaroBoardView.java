package com.example.kiemtra.caro;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import com.example.kiemtra.R;

/** Giao diện Caro tạo bằng Java: dòng trạng thái, side x side ô cờ, nút Ván mới. */
public class CaroBoardView extends GridLayout {
    private final int side;
    private final Button[][] cells;
    private final TextView status;

    /** cellListener nhận ô được chạm; tag của ô là chỉ số row * side + col. */
    public CaroBoardView(Context context, int cellSize, int side,
                         OnClickListener cellListener, OnClickListener newGameListener) {
        super(context);
        this.side = side;
        int margin = 2;
        int fullWidth = side * cellSize - 2 * margin;

        setRowCount(side + 2);
        setColumnCount(side);
        setBackgroundColor(Color.parseColor("#DCE1E7"));

        // Dòng 0: trạng thái (lượt hiện tại / kết quả)
        status = new TextView(context);
        status.setGravity(Gravity.CENTER);
        status.setTextColor(Color.WHITE);
        status.setTypeface(null, Typeface.BOLD);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        addView(status, params(0, 0, side, fullWidth, cellSize, margin));

        // Dòng 1..side: các ô cờ
        cells = new Button[side][side];
        int cellInner = cellSize - 2 * margin;
        for (int row = 0; row < side; row++) {
            for (int col = 0; col < side; col++) {
                Button cell = new Button(context);
                // Bỏ kích thước tối thiểu mặc định của Button để ô nhỏ vẫn vừa màn hình
                cell.setMinWidth(0);
                cell.setMinimumWidth(0);
                cell.setMinHeight(0);
                cell.setMinimumHeight(0);
                cell.setPadding(0, 0, 0, 0);
                cell.setTextSize(TypedValue.COMPLEX_UNIT_PX, cellInner * 0.6f);
                cell.setTypeface(null, Typeface.BOLD);
                cell.setBackgroundColor(Color.WHITE);
                cell.setTag(row * side + col);
                cell.setOnClickListener(cellListener);
                cells[row][col] = cell;
                addView(cell, params(row + 1, col, 1, cellInner, cellInner, margin));
            }
        }

        // Dòng cuối: nút Ván mới, bấm được cả khi đang chơi và khi đã kết thúc
        Button newGame = new Button(context);
        newGame.setText(R.string.caro_new_game);
        newGame.setOnClickListener(newGameListener);
        addView(newGame, params(side + 1, 0, side, fullWidth, LayoutParams.WRAP_CONTENT, margin));
    }

    private static LayoutParams params(int row, int col, int colSpan, int width, int height, int margin) {
        LayoutParams lp = new LayoutParams(spec(row), spec(col, colSpan));
        lp.width = width;
        lp.height = height;
        lp.setMargins(margin, margin, margin, margin);
        return lp;
    }

    public void setStatus(String text, int backgroundColor) {
        status.setText(text);
        status.setBackgroundColor(backgroundColor);
    }

    public void setCell(int row, int col, int textColor, String text) {
        cells[row][col].setTextColor(textColor);
        cells[row][col].setText(text);
    }

    public void enableCells(boolean enable) {
        for (Button[] rowCells : cells) {
            for (Button cell : rowCells) {
                cell.setEnabled(enable);
            }
        }
    }

    public void clearCells() {
        for (Button[] rowCells : cells) {
            for (Button cell : rowCells) {
                cell.setText("");
            }
        }
    }
}
