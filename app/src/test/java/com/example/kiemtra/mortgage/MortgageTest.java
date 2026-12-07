package com.example.kiemtra.mortgage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Kiểm thử Model Mortgage theo dữ liệu đối chiếu ở mục 5.3 của đề. */
public class MortgageTest {
    private static final double CENT = 0.005;

    @Test
    public void zeroRate_dividesAmountEvenly() {
        Mortgage m = new Mortgage(120000, 0, 10);
        assertEquals(1000, m.monthlyPayment(), CENT);
        assertEquals(120000, m.totalPayment(), CENT);
        assertEquals(0, m.totalInterest(), CENT);
    }

    @Test
    public void sixPercentFifteenYears_matchesExpected() {
        Mortgage m = new Mortgage(100000, 6, 15);
        assertEquals(843.86, m.monthlyPayment(), CENT);
        assertEquals(151894.23, m.totalPayment(), CENT);
        assertEquals(51894.23, m.totalInterest(), CENT);
    }

    @Test
    public void defaults_matchRequirement() {
        Mortgage m = new Mortgage();
        assertEquals(100000, m.getAmount(), 0);
        assertEquals(3.5, m.getRate(), 0);
        assertEquals(30, m.getYears());
        assertEquals(449.04, m.monthlyPayment(), CENT);
    }

    @Test
    public void customYears_areUsedInCalculation() {
        Mortgage m = new Mortgage(84000, 0, 7);
        assertEquals(84, m.numberOfPayments());
        assertEquals(1000, m.monthlyPayment(), CENT);
    }

    @Test
    public void tinyRate_staysCloseToZeroRate() {
        assertEquals(1000, new Mortgage(120000, 1e-15, 10).monthlyPayment(), CENT);
    }

    @Test
    public void validation_checksBoundaries() {
        assertFalse(Mortgage.isValidAmount(0));
        assertFalse(Mortgage.isValidAmount(-1));
        assertFalse(Mortgage.isValidAmount(Double.NaN));
        assertFalse(Mortgage.isValidAmount(Double.POSITIVE_INFINITY));
        assertTrue(Mortgage.isValidRate(0));
        assertTrue(Mortgage.isValidRate(100));
        assertFalse(Mortgage.isValidRate(-0.1));
        assertFalse(Mortgage.isValidRate(100.1));
        assertFalse(Mortgage.isValidYears(0));
        assertTrue(Mortgage.isValidYears(1));
        assertTrue(Mortgage.isValidYears(50));
        assertFalse(Mortgage.isValidYears(51));
    }

    @Test
    public void invalidData_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Mortgage(0, 6, 15));
        assertThrows(IllegalArgumentException.class, () -> new Mortgage(100000, -1, 15));
        assertThrows(IllegalArgumentException.class, () -> new Mortgage(100000, 6, 0));
    }
}
