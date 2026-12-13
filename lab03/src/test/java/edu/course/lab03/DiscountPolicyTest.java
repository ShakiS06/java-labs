package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiscountPolicyTest {
    private static final double EPS = 1e-9;

    @Test
    void noDiscountKeepsPrice() {
        assertEquals(125.50, new NoDiscount().apply(125.50), EPS);
    }

    @Test
    void noDiscountAcceptsZero() {
        assertEquals(0, new NoDiscount().apply(0), EPS);
    }

    @Test
    void noDiscountRejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> new NoDiscount().apply(-1));
    }

    @Test
    void noDiscountRejectsInfinitePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoDiscount().apply(Double.POSITIVE_INFINITY));
    }

    @Test
    void twentyPercentOffOneHundredGivesEighty() {
        DiscountPolicy policy = new PercentDiscount(20);

        double price = policy.apply(100);

        assertEquals(80, price, EPS);
    }

    @Test
    void acceptsZeroPercent() {
        assertEquals(100, new PercentDiscount(0).apply(100), EPS);
    }

    @Test
    void acceptsOneHundredPercent() {
        assertEquals(0, new PercentDiscount(100).apply(100), EPS);
    }

    @Test
    void acceptsFractionalPercent() {
        assertEquals(70, new PercentDiscount(12.5).apply(80), EPS);
    }

    @Test
    void rejectsNegativePercent() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(-1));
    }

    @Test
    void rejectsPercentAboveOneHundred() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(101));
    }

    @Test
    void rejectsNaNPercent() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(Double.NaN));
    }

    @Test
    void percentDiscountRejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(20).apply(-1));
    }

    @Test
    void percentDiscountKeepsZeroPrice() {
        assertEquals(0, new PercentDiscount(20).apply(0), EPS);
    }

    @Test
    void calculatorUsesTheSuppliedPolicy() {
        PriceCalculator regular = new PriceCalculator(new NoDiscount());
        PriceCalculator discounted = new PriceCalculator(new PercentDiscount(20));

        assertEquals(100, regular.calculate(100), EPS);
        assertEquals(80, discounted.calculate(100), EPS);
    }

    @Test
    void calculatorRejectsNullPolicy() {
        assertThrows(IllegalArgumentException.class, () -> new PriceCalculator(null));
    }

    @Test
    void calculatorRejectsNegativePrice() {
        PriceCalculator calculator = new PriceCalculator(new NoDiscount());
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(-1));
    }
}
