package edu.course.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PriceCalculatorTest {

    @Test
    void noDiscountReturnsOriginalPriceAndRejectsNegative() {
        DiscountPolicy policy = new NoDiscount();
        assertEquals(100.0, policy.apply(100.0), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> policy.apply(-1.0));
    }

    @Test
    void percentDiscountAppliesPercentAndValidatesArguments() {
        DiscountPolicy policy = new PercentDiscount(20.0);
        assertEquals(80.0, policy.apply(100.0), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(-5.0));
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(120.0));
        assertThrows(IllegalArgumentException.class, () -> policy.apply(-10.0));
    }

    @Test
    void priceCalculatorSupportsPolicyReplacement() {
        PriceCalculator noDiscountCalc = new PriceCalculator(new NoDiscount());
        PriceCalculator percentCalc = new PriceCalculator(new PercentDiscount(20.0));

        assertEquals(100.0, noDiscountCalc.calculate(100.0), 1e-9);
        assertEquals(80.0, percentCalc.calculate(100.0), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new PriceCalculator(null));
    }
}