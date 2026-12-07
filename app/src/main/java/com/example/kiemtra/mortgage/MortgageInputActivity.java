package com.example.kiemtra.mortgage;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtra.R;

import java.math.BigDecimal;

/**
 * Controller của màn hình nhập: đọc và chuyển kiểu dữ liệu, nhờ Model kiểm tra, rồi lưu.
 * Chỉ nút "Lưu/Tính" mới ghi dữ liệu, nên nhấn Back là hủy thay đổi.
 */
public class MortgageInputActivity extends AppCompatActivity {
    private MortgageStorage storage;
    private EditText amountET;
    private EditText rateET;
    private EditText customYearsET;
    private RadioGroup yearsGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage_input);
        setTitle(R.string.mortgage_input_title);

        storage = new MortgageStorage(this);
        amountET = findViewById(R.id.data_amount);
        rateET = findViewById(R.id.data_rate);
        customYearsET = findViewById(R.id.data_custom_years);
        yearsGroup = findViewById(R.id.rg_years);

        yearsGroup.setOnCheckedChangeListener((group, checkedId) -> updateCustomYearsVisibility());
        findViewById(R.id.button_save).setOnClickListener(v -> save());

        // Khi xoay màn hình, Android tự khôi phục nội dung đang nhập dở.
        if (savedInstanceState == null) {
            showMortgage(storage.load());
        }
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        updateCustomYearsVisibility();
    }

    /** Đưa khoản vay đã lưu lên các ô nhập. */
    private void showMortgage(Mortgage mortgage) {
        amountET.setText(toPlainText(mortgage.getAmount()));
        rateET.setText(toPlainText(mortgage.getRate()));

        int years = mortgage.getYears();
        if (years == 10) {
            yearsGroup.check(R.id.ten);
        } else if (years == 15) {
            yearsGroup.check(R.id.fifteen);
        } else if (years == 30) {
            yearsGroup.check(R.id.thirty);
        } else {
            yearsGroup.check(R.id.other);
            customYearsET.setText(String.valueOf(years));
        }
        updateCustomYearsVisibility();
    }

    /** Ô nhập số năm chỉ hiện khi chọn "Khác". */
    private void updateCustomYearsVisibility() {
        boolean isCustom = yearsGroup.getCheckedRadioButtonId() == R.id.other;
        customYearsET.setVisibility(isCustom ? View.VISIBLE : View.GONE);
    }

    /** Kiểm tra từng ô; chỉ lưu và quay về màn hình kết quả khi tất cả hợp lệ. */
    private void save() {
        double amount = parseDouble(amountET);
        if (!Mortgage.isValidAmount(amount)) {
            showError(amountET, getString(R.string.mortgage_error_amount));
            return;
        }
        double rate = parseDouble(rateET);
        if (!Mortgage.isValidRate(rate)) {
            showError(rateET, getString(R.string.mortgage_error_rate));
            return;
        }
        int years = readYears();
        if (!Mortgage.isValidYears(years)) {
            showError(customYearsET, getString(R.string.mortgage_error_years,
                    Mortgage.MIN_YEARS, Mortgage.MAX_YEARS));
            return;
        }
        storage.save(new Mortgage(amount, rate, years));
        finish();
    }

    /** Trả về kỳ hạn đang chọn; trả về 0 (không hợp lệ) nếu ô "Khác" không phải số nguyên. */
    private int readYears() {
        int checkedId = yearsGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.ten) {
            return 10;
        } else if (checkedId == R.id.fifteen) {
            return 15;
        } else if (checkedId == R.id.thirty) {
            return 30;
        }
        try {
            return Integer.parseInt(customYearsET.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Trả về NaN (không hợp lệ với Model) nếu ô rỗng hoặc không phải số. */
    private double parseDouble(EditText editText) {
        try {
            return Double.parseDouble(editText.getText().toString().trim());
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private void showError(EditText editText, String message) {
        editText.setError(message);
        editText.requestFocus();
    }

    /** Tránh dạng 1.2E7, vì ô nhập số không nhận chữ E. */
    private String toPlainText(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
}
