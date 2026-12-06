package com.jcover.sample;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CalculatorTest {

    private final Calculator calculator = new Calculator();

    @Test
    void addReturnsSum() {
        assertEquals(5, calculator.add(2, 3));
    }

    @Test
    void subtractReturnsDifference() {
        assertEquals(2, calculator.subtract(5, 3));
    }

    @Test
    void checkPositiveReturnsPositive() {
        assertEquals("positive", calculator.checkPositive(5));
    }

    @Test
    void checkPositiveReturnsNotPositive() {
        assertEquals("not positive", calculator.checkPositive(-5));
    }
}
