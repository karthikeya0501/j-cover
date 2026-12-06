package com.jcover.sample;

/**
 * Calculator
 * A small sample class for J-Cover to measure.
 */
public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public String checkPositive(int number) {
        if (number > 0) {
            return "positive";
        } else {
            return "not positive";
        }
    }
}
