package com.example.kiemtra.mortgage;

/**
 * Model: dữ liệu và công thức của khoản vay trả góp đều hằng tháng.
 * Lớp này chỉ dùng Java thuần, không phụ thuộc Android.
 */
public class Mortgage {
    public static final double DEFAULT_AMOUNT = 100000;
    public static final double DEFAULT_RATE = 3.5;
    public static final int DEFAULT_YEARS = 30;

    public static final double MAX_RATE = 100;
    public static final int MIN_YEARS = 1;
    public static final int MAX_YEARS = 50;

    private static final int MONTHS_PER_YEAR = 12;

    private final double amount; // P: số tiền vay
    private final double rate;   // a: lãi suất năm theo phần trăm, 6 nghĩa là 6%/năm
    private final int years;     // y: kỳ hạn theo năm

    /** Khoản vay mặc định cho lần dùng đầu tiên. */
    public Mortgage() {
        this(DEFAULT_AMOUNT, DEFAULT_RATE, DEFAULT_YEARS);
    }

    /** Tạo khoản vay; từ chối dữ liệu sai để Model luôn ở trạng thái hợp lệ. */
    public Mortgage(double amount, double rate, int years) {
        if (!isValidAmount(amount) || !isValidRate(rate) || !isValidYears(years)) {
            throw new IllegalArgumentException("Dữ liệu khoản vay không hợp lệ");
        }
        this.amount = amount;
        this.rate = rate;
        this.years = years;
    }

    /** Tiền vay phải là số hữu hạn lớn hơn 0. */
    public static boolean isValidAmount(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }

    /** Lãi suất năm phải là số hữu hạn từ 0 đến 100 (%). */
    public static boolean isValidRate(double rate) {
        return Double.isFinite(rate) && rate >= 0 && rate <= MAX_RATE;
    }

    /** Kỳ hạn phải từ 1 đến 50 năm. */
    public static boolean isValidYears(int years) {
        return years >= MIN_YEARS && years <= MAX_YEARS;
    }

    public double getAmount() {
        return amount;
    }

    public double getRate() {
        return rate;
    }

    public int getYears() {
        return years;
    }

    /** N = 12 × y: tổng số tháng phải trả. */
    public int numberOfPayments() {
        return MONTHS_PER_YEAR * years;
    }

    /**
     * M: số tiền trả hằng tháng.
     * r = 0: M = P / N; r > 0: M = P × r / [1 − (1 + r)^(−N)].
     */
    public double monthlyPayment() {
        int n = numberOfPayments();
        double r = rate / (MONTHS_PER_YEAR * 100);
        if (r == 0) {
            return amount / n;
        }
        // Bằng đúng 1 − (1 + r)^(−N), nhưng không mất độ chính xác khi r rất nhỏ.
        double denominator = -Math.expm1(-n * Math.log1p(r));
        return amount * r / denominator;
    }

    /** A = M × N: tổng số tiền phải trả. */
    public double totalPayment() {
        return monthlyPayment() * numberOfPayments();
    }

    /** I = A − P: tổng tiền lãi; chặn dưới 0 để sai số double không tạo ra "-0.00". */
    public double totalInterest() {
        return Math.max(0, totalPayment() - amount);
    }
}
