package com.example.kiemtra.controller;

import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.TextKeyListener;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kiemtra.R;
import com.example.kiemtra.model.TipCalculator;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/** Controller kế thừa TextWatcher của bài gốc; Model thực hiện toàn bộ phép tính. */
public class TipActivity extends AppCompatActivity {
    private static final String STATE_BILL = "tip.bill";
    private static final String STATE_DISCOUNT = "tip.discount";
    private static final String STATE_TIP = "tip.percent";
    private static final String STATE_PEOPLE = "tip.people";
    private static final Pattern DECIMAL = Pattern.compile(
            "[+-]?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+)(?:[eE][+-]?\\d+)?");

    private final TipCalculator tipCalculator = new TipCalculator();
    private final NumberFormat money = NumberFormat.getNumberInstance(
            Locale.forLanguageTag("vi-VN"));

    private EditText billET;
    private EditText discountPercentET;
    private EditText tipPercentET;
    private EditText peopleET;
    private TextInputLayout billInput;
    private TextInputLayout discountInput;
    private TextInputLayout tipInput;
    private TextInputLayout peopleInput;
    private TextView discountTV;
    private TextView afterDiscountTV;
    private TextView tipTV;
    private TextView totalTV;
    private TextView perPersonTV;
    private TextView statusTV;
    private View peopleMinus;
    private View peoplePlus;
    private boolean changingInputs;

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
        setContentView(R.layout.activity_tip);
        adaptLargeTextLayout();
        applyWindowInsets();

        setSupportActionBar(findViewById(R.id.tip_toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.tip_screen_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
            getSupportActionBar().setHomeActionContentDescription(R.string.tip_back);
        }

        billET = findViewById(R.id.amount_bill);
        discountPercentET = findViewById(R.id.amount_discount_percent);
        tipPercentET = findViewById(R.id.amount_tip_percent);
        peopleET = findViewById(R.id.amount_people);
        billInput = findViewById(R.id.bill_input_layout);
        discountInput = findViewById(R.id.discount_input_layout);
        tipInput = findViewById(R.id.tip_input_layout);
        peopleInput = findViewById(R.id.people_input_layout);
        discountTV = findViewById(R.id.amount_discount);
        afterDiscountTV = findViewById(R.id.amount_after_discount);
        tipTV = findViewById(R.id.amount_tip);
        totalTV = findViewById(R.id.mount_total);
        perPersonTV = findViewById(R.id.amount_per_person);
        statusTV = findViewById(R.id.tip_status);
        peopleMinus = findViewById(R.id.people_minus);
        peoplePlus = findViewById(R.id.people_plus);

        money.setMinimumFractionDigits(2);
        money.setMaximumFractionDigits(2);

        // Giữ bàn phím số nhưng không để DigitsKeyListener âm thầm đổi chuỗi dán:
        // ví dụ "1,5" người phải báo lỗi, không được biến thành "15" người.
        // Controller kiểm tra chuỗi gốc; chuỗi sai/rỗng cũng được giữ khi tạo lại Activity.
        for (EditText field : inputFields()) {
            int keyboardType = field.getInputType();
            field.setKeyListener(TextKeyListener.getInstance(
                    false, TextKeyListener.Capitalize.NONE));
            field.setRawInputType(keyboardType);
            field.setSaveEnabled(false);
        }
        if (savedInstanceState == null) {
            resetInputs();
        } else {
            changingInputs = true;
            billET.setText(savedInstanceState.getString(STATE_BILL, "0"));
            discountPercentET.setText(savedInstanceState.getString(STATE_DISCOUNT, "0"));
            tipPercentET.setText(savedInstanceState.getString(STATE_TIP, "10"));
            peopleET.setText(savedInstanceState.getString(STATE_PEOPLE, "1"));
            changingInputs = false;
            calculate();
        }

        TextChangedHandle textChangedHandle = new TextChangedHandle();
        for (EditText field : inputFields()) {
            field.addTextChangedListener(textChangedHandle);
        }
        findViewById(R.id.reset_tip).setOnClickListener(view -> resetInputs());
        peopleMinus.setOnClickListener(view -> changePeople(-1));
        peoplePlus.setOnClickListener(view -> changePeople(1));
    }

    /** Tăng cỡ chữ hệ thống: xếp nhãn/giá trị thành cột để tránh chật trên điện thoại. */
    private void adaptLargeTextLayout() {
        if (getResources().getConfiguration().fontScale < 1.3f) {
            return;
        }
        int gap = Math.round(8 * getResources().getDisplayMetrics().density);
        int[] rows = {
                R.id.tip_percent_row,
                R.id.tip_receipt_discount_row,
                R.id.tip_receipt_after_row,
                R.id.tip_receipt_tip_row,
                R.id.tip_receipt_total_row
        };
        for (int id : rows) {
            LinearLayout row = findViewById(id);
            row.setOrientation(LinearLayout.VERTICAL);
            for (int index = 0; index < row.getChildCount(); index++) {
                View child = row.getChildAt(index);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.weight = 0;
                params.setMarginStart(0);
                params.setMarginEnd(0);
                params.topMargin = index == 1 ? gap : 0;
                child.setLayoutParams(params);
                if (index == 1 && child instanceof TextView) {
                    ((TextView) child).setGravity(Gravity.START);
                }
            }
        }
    }

    private void applyWindowInsets() {
        View root = findViewById(R.id.main);
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            view.setPadding(left + bars.left, top + bars.top,
                    right + bars.right, bottom + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    /** Chuyển kiểu, kiểm tra dữ liệu, gọi Model rồi hiển thị; không chứa công thức tiền. */
    public void calculate() {
        Double bill = readDecimal(billET, billInput, true, R.string.tip_error_bill);
        Double discount = readDecimal(discountPercentET, discountInput,
                false, R.string.tip_error_percent);
        Double tip = readDecimal(tipPercentET, tipInput, false, R.string.tip_error_percent);
        Integer people = readPeople();

        peopleMinus.setEnabled(people != null && people > 1);
        peoplePlus.setEnabled(people != null && people < 20);

        if (bill == null || discount == null || tip == null || people == null) {
            clearResults(R.string.tip_status_invalid);
            return;
        }

        try {
            tipCalculator.update(bill, discount, tip, people);
            // Tính tổng trước để không hiển thị dở dang nếu số quá lớn gây tràn double.
            double total = tipCalculator.totalAmount();
            discountTV.setText(money.format(tipCalculator.discountAmount()));
            afterDiscountTV.setText(money.format(tipCalculator.afterDiscountAmount()));
            tipTV.setText(money.format(tipCalculator.tipAmount()));
            totalTV.setText(money.format(total));
            perPersonTV.setText(money.format(tipCalculator.perPersonAmount()));
            statusTV.setText(R.string.tip_status_ready);
        } catch (IllegalArgumentException exception) {
            clearResults(R.string.tip_status_overflow);
        }
    }

    private Double readDecimal(EditText field, TextInputLayout input,
                               boolean isBill, int errorResource) {
        String text = field.getText().toString().trim();
        try {
            if (!DECIMAL.matcher(text).matches()) {
                throw new NumberFormatException();
            }
            double value = Double.parseDouble(text.replace(',', '.'));
            boolean valid = isBill ? TipCalculator.isValidBill(value)
                    : TipCalculator.isValidPercent(value);
            if (!valid) {
                throw new NumberFormatException();
            }
            input.setError(null);
            return value;
        } catch (NumberFormatException exception) {
            input.setError(getString(text.isEmpty() ? R.string.tip_error_required : errorResource));
            return null;
        }
    }

    private Integer readPeople() {
        String text = peopleET.getText().toString().trim();
        try {
            int value = Integer.parseInt(text);
            if (!TipCalculator.isValidPeople(value)) {
                throw new NumberFormatException();
            }
            peopleInput.setError(null);
            return value;
        } catch (NumberFormatException exception) {
            peopleInput.setError(getString(text.isEmpty()
                    ? R.string.tip_error_required : R.string.tip_error_people));
            return null;
        }
    }

    private void clearResults(int statusResource) {
        for (TextView output : new TextView[]{
                discountTV, afterDiscountTV, tipTV, totalTV, perPersonTV}) {
            output.setText(R.string.tip_result_unavailable);
        }
        statusTV.setText(statusResource);
    }

    private void resetInputs() {
        changingInputs = true;
        tipCalculator.reset();
        billET.setText("0");
        discountPercentET.setText("0");
        tipPercentET.setText("10");
        peopleET.setText("1");
        changingInputs = false;
        calculate();
    }

    private void changePeople(int step) {
        Integer people = readPeople();
        if (people == null) {
            peopleET.requestFocus();
            calculate();
            return;
        }
        int next = people + step;
        if (TipCalculator.isValidPeople(next)) {
            peopleET.setText(String.valueOf(next));
            peopleET.setSelection(peopleET.length());
        }
    }

    private EditText[] inputFields() {
        return new EditText[]{billET, discountPercentET, tipPercentET, peopleET};
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_BILL, billET.getText().toString());
        outState.putString(STATE_DISCOUNT, discountPercentET.getText().toString());
        outState.putString(STATE_TIP, tipPercentET.getText().toString());
        outState.putString(STATE_PEOPLE, peopleET.getText().toString());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Giữ cách bắt sự kiện TextWatcher đã học trong Code/TipCalculator.
    private class TextChangedHandle implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            if (!changingInputs) {
                calculate();
            }
        }
    }
}
