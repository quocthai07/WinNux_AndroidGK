package com.example.kiemtra.model;

/**
 * Model phát triển từ Code/TipCalculator: giữ API tính tip và tổng tiền của bài gốc.
 * Tip/discount lưu dưới dạng tỷ lệ (0.1 = 10%); không phụ thuộc Android.
 */
public class TipCalculator {
    public static final double DEFAULT_BILL = 0.0;
    public static final double DEFAULT_TIP_PERCENT = 10.0;
    public static final double DEFAULT_DISCOUNT_PERCENT = 0.0;
    public static final int DEFAULT_PEOPLE = 1;

    private double tip;
    private double bill;
    private double discount;
    private int people;

    public TipCalculator() {
        this(DEFAULT_TIP_PERCENT / 100.0, DEFAULT_BILL);
    }

    // Giữ thứ tự tham số và đơn vị tỷ lệ của constructor trong bài gốc.
    public TipCalculator(double tip, double bill) {
        setTip(tip);
        setBill(bill);
        setDiscount(DEFAULT_DISCOUNT_PERCENT / 100.0);
        setPeople(DEFAULT_PEOPLE);
    }

    public double getTip() {
        return tip;
    }

    public void setTip(double tip) {
        require(isValidRatio(tip), "Tip ratio must be between 0 and 1");
        this.tip = positiveZero(tip);
    }

    public double getBill() {
        return bill;
    }

    public void setBill(double bill) {
        require(isValidBill(bill), "Bill must be finite and non-negative");
        this.bill = positiveZero(bill);
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        require(isValidRatio(discount), "Discount ratio must be between 0 and 1");
        this.discount = positiveZero(discount);
    }

    public int getPeople() {
        return people;
    }

    public void setPeople(int people) {
        require(isValidPeople(people), "People must be between 1 and 20");
        this.people = people;
    }

    /** Nhận phần trăm từ Controller; chỉ cập nhật khi cả bộ dữ liệu hợp lệ. */
    public void update(double bill, double discountPercent, double tipPercent, int people) {
        require(isValidBill(bill), "Bill must be finite and non-negative");
        require(isValidPercent(discountPercent), "Discount must be between 0 and 100");
        require(isValidPercent(tipPercent), "Tip must be between 0 and 100");
        require(isValidPeople(people), "People must be between 1 and 20");
        this.bill = positiveZero(bill);
        this.discount = positiveZero(discountPercent / 100.0);
        this.tip = positiveZero(tipPercent / 100.0);
        this.people = people;
    }

    public void reset() {
        update(DEFAULT_BILL, DEFAULT_DISCOUNT_PERCENT, DEFAULT_TIP_PERCENT, DEFAULT_PEOPLE);
    }

    public double discountAmount() {
        return bill * discount;
    }

    public double afterDiscountAmount() {
        return bill - discountAmount();
    }

    /** Mở rộng công thức gốc: tip được tính trên tiền sau giảm giá. */
    public double tipAmount() {
        return afterDiscountAmount() * tip;
    }

    public double totalAmount() {
        double total = afterDiscountAmount() + tipAmount();
        require(Double.isFinite(total), "Total exceeds the supported numeric range");
        return total;
    }

    public double perPersonAmount() {
        return totalAmount() / people;
    }

    public static boolean isValidBill(double value) {
        return Double.isFinite(value) && value >= 0;
    }

    public static boolean isValidPercent(double value) {
        return Double.isFinite(value) && value >= 0 && value <= 100;
    }

    public static boolean isValidPeople(int value) {
        return value >= 1 && value <= 20;
    }

    private static boolean isValidRatio(double value) {
        return Double.isFinite(value) && value >= 0 && value <= 1;
    }

    private static double positiveZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }

    private static void require(boolean valid, String message) {
        if (!valid) {
            throw new IllegalArgumentException(message);
        }
    }
}
