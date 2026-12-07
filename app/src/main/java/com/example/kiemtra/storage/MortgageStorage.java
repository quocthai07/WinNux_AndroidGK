package com.example.kiemtra.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.kiemtra.model.Mortgage;

/** Lớp hỗ trợ: đọc/ghi khoản vay hợp lệ gần nhất bằng SharedPreferences. */
public class MortgageStorage {
    private static final String FILE_NAME = "mortgage_data";
    private static final String KEY_AMOUNT = "amount";
    private static final String KEY_RATE = "rate";
    private static final String KEY_YEARS = "years";

    private final SharedPreferences preferences;

    public MortgageStorage(Context context) {
        preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    /** Lưu khoản vay. Số thực lưu dạng chuỗi vì SharedPreferences không có kiểu double. */
    public void save(Mortgage mortgage) {
        preferences.edit()
                .putString(KEY_AMOUNT, Double.toString(mortgage.getAmount()))
                .putString(KEY_RATE, Double.toString(mortgage.getRate()))
                .putInt(KEY_YEARS, mortgage.getYears())
                .apply();
    }

    /** Khôi phục khoản vay đã lưu; trả về khoản vay mặc định nếu chưa có hoặc dữ liệu hỏng. */
    public Mortgage load() {
        try {
            double amount = Double.parseDouble(preferences.getString(
                    KEY_AMOUNT, Double.toString(Mortgage.DEFAULT_AMOUNT)));
            double rate = Double.parseDouble(preferences.getString(
                    KEY_RATE, Double.toString(Mortgage.DEFAULT_RATE)));
            int years = preferences.getInt(KEY_YEARS, Mortgage.DEFAULT_YEARS);
            return new Mortgage(amount, rate, years);
        } catch (IllegalArgumentException e) { // gồm cả NumberFormatException
            return new Mortgage();
        }
    }
}
