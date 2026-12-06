package com.jcover;

import com.jcover.sample.Calculator;

import java.lang.reflect.Method;

/**
 * Main
 * Short test driver now.
 * CoverageEngine does the real work:
 *   analyze -> loadInstrumented -> call methods -> finish
 */
public class Main {

    public static void main(String[] args) throws Exception {
        CoverageEngine engine = new CoverageEngine();

        // Step 1: find all lines
        CoverageData data = engine.analyze(Calculator.class);
        System.out.println("Class: " + data.getClassName());
        System.out.println("Total lines: " + data.getTotalLines());
        System.out.println("Coverage before test: " + data.getCoveragePercentage() + "%");
        System.out.println();

        // Step 2: load the instrumented Calculator and call all methods
        Object calc = engine.loadInstrumented(Calculator.class);
        Class<?> calcClass = calc.getClass();

        Method add = calcClass.getMethod("add", int.class, int.class);
        System.out.println("add(2, 3) = " + add.invoke(calc, 2, 3));

        Method subtract = calcClass.getMethod("subtract", int.class, int.class);
        System.out.println("subtract(5, 3) = " + subtract.invoke(calc, 5, 3));

        Method check = calcClass.getMethod("checkPositive", int.class);
        System.out.println("checkPositive(5) = " + check.invoke(calc, 5));
        System.out.println("checkPositive(-5) = " + check.invoke(calc, -5));
        System.out.println();

        // Step 3: collect what the probes recorded
        data = engine.finish(Calculator.class);
        System.out.println("Covered lines: " + data.getCoveredLines());
        System.out.println("Missed lines: " + data.getMissedLines());
        System.out.println("Coverage after test: " + data.getCoveragePercentage() + "%");

        ReportGenerator report = new ReportGenerator();
        report.generateHtml(data, "target/coverage-report.html");
    }
}
