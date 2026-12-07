package com.example.kiemtra.mortgage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtra.R;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Controller của màn hình kết quả: lấy khoản vay đã lưu, gọi Model tính và hiển thị. */
public class MortgageActivity extends AppCompatActivity {
    private final DecimalFormat money =
            new DecimalFormat("$#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

    private MortgageStorage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage);
        setTitle(R.string.mortgage_title);

        storage = new MortgageStorage(this);
        findViewById(R.id.button_modify).setOnClickListener(
                v -> startActivity(new Intent(this, MortgageInputActivity.class)));
    }

    /** Chạy khi mở màn hình và khi quay lại từ màn hình nhập, nên luôn hiển thị dữ liệu mới nhất. */
    @Override
    protected void onStart() {
        super.onStart();
        updateView(storage.load());
    }

    private void updateView(Mortgage mortgage) {
        String rate = BigDecimal.valueOf(mortgage.getRate()).stripTrailingZeros().toPlainString();

        setText(R.id.amount, money.format(mortgage.getAmount()));
        setText(R.id.rate, getString(R.string.mortgage_rate_value, rate));
        setText(R.id.years, getString(R.string.mortgage_years_value, mortgage.getYears()));
        setText(R.id.payment, money.format(mortgage.monthlyPayment()));
        setText(R.id.total, money.format(mortgage.totalPayment()));
        setText(R.id.interest, money.format(mortgage.totalInterest()));
    }

    private void setText(int viewId, String text) {
        TextView textView = findViewById(viewId);
        textView.setText(text);
    }
}
