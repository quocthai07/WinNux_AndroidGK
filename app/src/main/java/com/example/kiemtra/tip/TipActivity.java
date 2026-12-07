package com.example.kiemtra.tip;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtra.R;

import java.text.NumberFormat;

public class TipActivity extends AppCompatActivity {

    private TipCalculator tipCalculator;
    public NumberFormat money = NumberFormat.getCurrencyInstance();

    // Khai báo các thành phần UI ở phạm vi toàn cục (class level)
    private EditText billET;
    private EditText tipPercentET;
    private TextView tipTV;
    private TextView totalTV;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tip);

        // 1. Ánh xạ các View từ XML
        billET = findViewById(R.id.amount_bill);
        tipPercentET = findViewById(R.id.amount_tip_percent);
        tipTV = findViewById(R.id.amount_tip);
        totalTV = findViewById(R.id.mount_total);

        // 2. Khởi tạo đối tượng tính toán
        tipCalculator = new TipCalculator(0.15f, 100.0f);

        // 3. Gắn lắng nghe sự kiện thay đổi văn bản
        TextChangedHandle textChangedHandle = new TextChangedHandle();
        billET.addTextChangedListener(textChangedHandle);
        tipPercentET.addTextChangedListener(textChangedHandle);
    }

    public void calculate() {
        String billString = billET.getText().toString().trim();
        String tipPercentString = tipPercentET.getText().toString().trim();

        // Nếu một trong hai ô bị xóa rỗng, reset text hiển thị
        if (billString.isEmpty() || tipPercentString.isEmpty()) {
            tipTV.setText("");
            totalTV.setText("");
            return;
        }

        try {
            float billAmount = Float.parseFloat(billString);
            int tipPercent = Integer.parseInt(tipPercentString);

            tipCalculator.setBill(billAmount);
            tipCalculator.setTip(tipPercent * 0.01f);

            float tip = tipCalculator.tipAmount();
            float total = tipCalculator.totalAmount();

            tipTV.setText(money.format(tip));
            totalTV.setText(money.format(total));
        } catch (NumberFormatException ignored) {

        }
    }

    private class TextChangedHandle implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            calculate();
        }
    }
}
