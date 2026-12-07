package com.example.kiemtra.mortgage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Kiểm thử Model Mortgage. Mã M01–M14 trùng với bảng ca kiểm thử của phân hệ. */
public class MortgageTest {
    /** Sai số cho phép: nửa xu, tức là đúng sau khi làm tròn 2 chữ số thập phân. */
    private static final double HALF_CENT = 0.0051;

    // ---------- Tính toán ----------

    @Test
    public void m01_defaultMortgage() {
        Mortgage m = new Mortgage();
        assertEquals(100000, m.getAmount(), 0);
        assertEquals(3.5, m.getRate(), 0);
        assertEquals(30, m.getYears());
        assertResult(m, 449.04, 161656.09, 61656.09);
    }

    @Test
    public void m02_zeroRate() {
        Mortgage m = new Mortgage(120000, 0, 10);
        assertResult(m, 1000.00, 120000.00, 0.00);
    }

    @Test
    public void m03_sixPercentFifteenYears() {
        assertResult(new Mortgage(100000, 6, 15), 843.86, 151894.23, 51894.23);
    }

    @Test
    public void m04_customTermSevenYears() {
        Mortgage m = new Mortgage(100000, 6, 7);
        assertEquals(84, m.numberOfPayments());
        assertResult(m, 1460.86, 122711.86, 22711.86);
    }

    @Test
    public void m05_minimumTerm() {
        assertResult(new Mortgage(100000, 6, 1), 8606.64, 103279.72, 3279.72);
    }

    @Test
    public void m06_maximumTerm() {
        assertResult(new Mortgage(100000, 6, 50), 526.40, 315842.88, 215842.88);
    }

    @Test
    public void m07_maximumRate() {
        assertResult(new Mortgage(100000, 100, 10), 8333.89, 1000067.39, 900067.39);
    }

    @Test
    public void m08_largeAmount() {
        assertResult(new Mortgage(12000000, 7.5, 15), 111241.48, 20023466.98, 8023466.98);
    }

    /** Lãi suất cực nhỏ không được gây chia cho 0 (NaN hoặc Infinity). */
    @Test
    public void tinyRate_isCloseToZeroRate() {
        assertResult(new Mortgage(120000, 1e-15, 10), 1000.00, 120000.00, 0.00);
    }

    /** Với lãi 0%, sai số double không được làm tổng lãi âm ở bất kỳ kỳ hạn nào. */
    @Test
    public void zeroRate_interestIsNeverNegative() {
        for (int years = Mortgage.MIN_YEARS; years <= Mortgage.MAX_YEARS; years++) {
            double interest = new Mortgage(100000.1, 0, years).totalInterest();
            assertTrue("Kỳ hạn " + years + " năm", interest >= 0);
            assertEquals(0, interest, HALF_CENT);
        }
    }

    // ---------- Kiểm tra dữ liệu ----------

    @Test
    public void m09_m10_amountMustBePositiveAndFinite() {
        assertTrue(Mortgage.isValidAmount(0.01));
        assertFalse(Mortgage.isValidAmount(0));
        assertFalse(Mortgage.isValidAmount(-5));
        assertFalse(Mortgage.isValidAmount(Double.NaN)); // Controller dùng NaN khi ô rỗng
        assertFalse(Mortgage.isValidAmount(Double.POSITIVE_INFINITY));
    }

    @Test
    public void m11_m12_rateMustBeFromZeroToOneHundred() {
        assertTrue(Mortgage.isValidRate(0));
        assertTrue(Mortgage.isValidRate(100));
        assertFalse(Mortgage.isValidRate(-1));
        assertFalse(Mortgage.isValidRate(100.1));
        assertFalse(Mortgage.isValidRate(Double.NaN));
        assertFalse(Mortgage.isValidRate(Double.POSITIVE_INFINITY));
    }

    @Test
    public void m13_m14_yearsMustBeFromOneToFifty() {
        assertTrue(Mortgage.isValidYears(1));
        assertTrue(Mortgage.isValidYears(50));
        assertFalse(Mortgage.isValidYears(0)); // Controller dùng 0 khi ô rỗng hoặc nhập 7.5
        assertFalse(Mortgage.isValidYears(-1));
        assertFalse(Mortgage.isValidYears(51));
    }

    @Test
    public void constructor_rejectsInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> new Mortgage(0, 6, 15));
    }

    @Test
    public void constructor_rejectsInvalidRate() {
        assertThrows(IllegalArgumentException.class, () -> new Mortgage(100000, -1, 15));
    }

    @Test
    public void constructor_rejectsInvalidYears() {
        assertThrows(IllegalArgumentException.class, () -> new Mortgage(100000, 6, 51));
    }

    private static void assertResult(Mortgage m, double monthly, double total, double interest) {
        assertEquals("Trả hằng tháng", monthly, m.monthlyPayment(), HALF_CENT);
        assertEquals("Tổng phải trả", total, m.totalPayment(), HALF_CENT);
        assertEquals("Tổng tiền lãi", interest, m.totalInterest(), HALF_CENT);
    }
}
