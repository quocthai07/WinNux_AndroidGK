package com.example.kiemtra.controller;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kiemtra.R;
import com.example.kiemtra.model.Mortgage;
import com.example.kiemtra.storage.MortgageStorage;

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
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_mortgage);
        configureChrome();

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

    /** Thiết lập giao diện chung; không tham gia tính toán hoặc lưu khoản vay. */
    private void configureChrome() {
        setSupportActionBar(findViewById(R.id.mortgage_toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.mortgage_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
            getSupportActionBar().setHomeActionContentDescription(R.string.mortgage_ui_back_home);
        }
        boolean lightMode = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(lightMode);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(lightMode);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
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
