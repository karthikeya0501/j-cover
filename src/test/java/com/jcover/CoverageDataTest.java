package com.jcover;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CoverageDataTest {

    @Test
    void emptyClassHasZeroCoverage() {
        CoverageData data = new CoverageData("TestClass");
        assertEquals(0.0, data.getCoveragePercentage());
        assertEquals(0, data.getTotalLines());
    }

    @Test
    void halfCoveredIs50Percent() {
        CoverageData data = new CoverageData("TestClass");
        data.addLine(10);
        data.addLine(11);
        data.markCovered(10);

        assertEquals(2, data.getTotalLines());
        assertEquals(1, data.getCoveredLines());
        assertEquals(1, data.getMissedLines());
        assertEquals(50.0, data.getCoveragePercentage());
    }

    @Test
    void fullyCoveredIs100Percent() {
        CoverageData data = new CoverageData("TestClass");
        data.markCovered(10);
        data.markCovered(11);

        assertEquals(2, data.getTotalLines());
        assertEquals(2, data.getCoveredLines());
        assertEquals(0, data.getMissedLines());
        assertEquals(100.0, data.getCoveragePercentage());
    }
}