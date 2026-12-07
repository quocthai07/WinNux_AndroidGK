package com.example.kiemtra.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Đối chiếu dữ liệu đề, thứ tự tính và các biên nghiệp vụ độc lập Android. */
public class TipCalculatorTest {
    private static final double EPSILON = 0.000001;

    @Test
    public void originalConstructorAndMethodsRemainUsable() {
        TipCalculator model = new TipCalculator(0.15, 100);
        assertEquals(0.15, model.getTip(), EPSILON);
        assertEquals(100, model.getBill(), EPSILON);
        assertEquals(15, model.tipAmount(), EPSILON);
        assertEquals(115, model.totalAmount(), EPSILON);
    }

    @Test
    public void suppliedExampleAppliesDiscountBeforeTipAndSplitsEqually() {
        TipCalculator model = new TipCalculator();
        model.update(1_000_000, 10, 10, 4);
        assertEquals(100_000, model.discountAmount(), EPSILON);
        assertEquals(900_000, model.afterDiscountAmount(), EPSILON);
        assertEquals(90_000, model.tipAmount(), EPSILON);
        assertEquals(990_000, model.totalAmount(), EPSILON);
        assertEquals(247_500, model.perPersonAmount(), EPSILON);
    }

    @Test
    public void fullDiscountLeavesNoPaymentEvenWhenTipIsNonzero() {
        TipCalculator model = new TipCalculator();
        model.update(200_000, 100, 15, 2);
        assertEquals(200_000, model.discountAmount(), EPSILON);
        assertEquals(0, model.afterDiscountAmount(), 0);
        assertEquals(0, model.tipAmount(), 0);
        assertEquals(0, model.totalAmount(), 0);
        assertEquals(0, model.perPersonAmount(), 0);
    }

    @Test
    public void fractionalInputsAreNotRoundedBetweenSteps() {
        TipCalculator model = new TipCalculator();
        model.update(19.99, 12.5, 17.5, 3);
        assertEquals(2.49875, model.discountAmount(), EPSILON);
        assertEquals(17.49125, model.afterDiscountAmount(), EPSILON);
        assertEquals(3.06096875, model.tipAmount(), EPSILON);
        assertEquals(20.55221875, model.totalAmount(), EPSILON);
        assertEquals(6.850739583333333, model.perPersonAmount(), EPSILON);
    }

    @Test
    public void boundaryInputsAndResetUseRequiredDefaults() {
        TipCalculator model = new TipCalculator();
        model.update(200, 0, 100, 20);
        assertEquals(400, model.totalAmount(), EPSILON);
        assertEquals(20, model.perPersonAmount(), EPSILON);
        model.reset();
        assertEquals(0, model.getBill(), 0);
        assertEquals(0, model.getDiscount(), 0);
        assertEquals(0.1, model.getTip(), EPSILON);
        assertEquals(1, model.getPeople());
        assertEquals(0, model.totalAmount(), 0);
    }

    @Test
    public void invalidNumbersAndPeopleAreRejectedWithoutOverwritingValidInputs() {
        TipCalculator model = new TipCalculator();
        model.update(1_000_000, 10, 10, 4);

        for (double badBill : new double[]{-1, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> model.update(badBill, 10, 10, 4));
        }
        for (double badPercent : new double[]{-0.01, 100.01, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> model.update(100, badPercent, 10, 4));
            assertThrows(IllegalArgumentException.class,
                    () -> model.update(100, 10, badPercent, 4));
        }
        for (int badPeople : new int[]{0, -1, 21, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class,
                    () -> model.update(100, 10, 10, badPeople));
        }

        assertEquals(1_000_000, model.getBill(), EPSILON);
        assertEquals(247_500, model.perPersonAmount(), EPSILON);
    }

    @Test
    public void legacySettersAlsoEnforceBusinessRules() {
        TipCalculator model = new TipCalculator();
        assertThrows(IllegalArgumentException.class, () -> model.setBill(-1));
        assertThrows(IllegalArgumentException.class, () -> model.setBill(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> model.setTip(1.01));
        assertThrows(IllegalArgumentException.class, () -> model.setDiscount(-0.01));
        assertThrows(IllegalArgumentException.class, () -> model.setPeople(0));
    }

    @Test
    public void largeFiniteBillAvoidsPrematureOverflowAndRejectsOverflowingTotal() {
        TipCalculator model = new TipCalculator();
        model.update(Double.MAX_VALUE, 100, 100, 20);
        assertEquals(Double.MAX_VALUE, model.discountAmount(), 0);
        assertEquals(0, model.totalAmount(), 0);

        model.update(Double.MAX_VALUE, 0, 100, 1);
        assertThrows(IllegalArgumentException.class, model::totalAmount);
        assertThrows(IllegalArgumentException.class, model::perPersonAmount);
    }

    @Test
    public void validationHelpersCoverBothEndsAndNonfiniteValues() {
        assertTrue(TipCalculator.isValidBill(0));
        assertTrue(TipCalculator.isValidBill(Double.MAX_VALUE));
        assertFalse(TipCalculator.isValidBill(Double.NaN));
        assertTrue(TipCalculator.isValidPercent(0));
        assertTrue(TipCalculator.isValidPercent(100));
        assertFalse(TipCalculator.isValidPercent(Double.POSITIVE_INFINITY));
        assertTrue(TipCalculator.isValidPeople(1));
        assertTrue(TipCalculator.isValidPeople(20));
        assertFalse(TipCalculator.isValidPeople(0));
    }
}
