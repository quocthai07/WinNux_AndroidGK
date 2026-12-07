package com.example.kiemtra.caro;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

public class CaroBoardView extends GridLayout {
    int side;
    Button[][] buttons;

    TextView status;

    public CaroBoardView(Context context, int width, int side, OnClickListener listener){
        super(context);
        this.side = side;

        // Thiết lập số dòng và số cột cho GridLayout
        setRowCount(this.side + 1);
        setColumnCount(this.side);
        setBackgroundColor(Color.parseColor("#DCE1E7"));

        int margin = 8; // Khoảng cách tạo viền giữa các ô
        int btnSize = width - (margin * 2);

        // 1. Tạo các Button và thêm vào GridLayout
        buttons = new Button[this.side][this.side];
        for (int row = 0; row < this.side; row++) {
            for (int col = 0; col < this.side; col++) {
                buttons[row][col] = new Button(context);
                buttons[row][col].setOnClickListener(listener);
                buttons[row][col].setTextSize((int) (width * .18));
                buttons[row][col].setTypeface(null, Typeface.BOLD);
                buttons[row][col].setBackgroundColor(Color.WHITE); // Nền ô cờ màu trắng

                LayoutParams params = new LayoutParams();
                params.width = btnSize;
                params.height = btnSize;
                params.setMargins(margin, margin, margin, margin);

                addView(buttons[row][col], params);
            }
        }

        // 2. BỔ SUNG: Khởi tạo TextView status và thêm vào dòng cuối của GridLayout
        status = new TextView(context);
        Spec rowSpec = GridLayout.spec(this.side, 1);
        Spec colSpec = GridLayout.spec(0, this.side);
        LayoutParams lpStatus = new LayoutParams(rowSpec, colSpec);
        lpStatus.width = this.side * width - (margin * 2);
        lpStatus.height = width;
        lpStatus.setMargins(margin, margin, margin, margin);

        status.setLayoutParams(lpStatus);
        status.setGravity(Gravity.CENTER);
        status.setBackgroundColor(Color.parseColor("#2ECC71")); // Xanh lá dịu mắt
        status.setTextColor(Color.WHITE); // Chữ trạng thái màu trắng
        status.setTypeface(null, Typeface.BOLD);
        status.setTextSize((int) (width * .12));

        addView(status);
    }

    public void setStatusText(String text){
        status.setText(text);
    }

    public void setStatusBackgroundColor(int color){
        status.setBackgroundColor(color);
    }

    public void setButtonText(int row, int col, int textColor, String text) {
        buttons[row][col].setTextColor(textColor);
        buttons[row][col].setText(text);
    }

    public boolean isButton(Button b, int row, int col){
        return (b == buttons[row][col]);
    }

    public void enableButtons(boolean enable) {
        for (int row = 0; row < side; row++) {
            for (int col = 0; col < side; col++) {
                buttons[row][col].setEnabled(enable);
            }
        }
    }

    public void resetButtons(){
        for (int row = 0; row < side; row++) {
            for (int col = 0; col < side; col++) {
                buttons[row][col].setText("");
            }
        }
    }

}
