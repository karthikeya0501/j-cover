package com.jcover.sample;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GradeUtilsTest {

    private final GradeUtils grades = new GradeUtils();

    @Test
    void gradeAFor90AndAbove() {
        assertEquals("A", grades.getGrade(95));
    }

    @Test
    void gradeBFor80To89() {
        assertEquals("B", grades.getGrade(85));
    }

    @Test
    void gradeCFor70To79() {
        assertEquals("C", grades.getGrade(75));
    }

    @Test
    void gradeFBelow70() {
        assertEquals("F", grades.getGrade(40));
    }

    @Test
    void passingFor50AndAbove() {
        assertTrue(grades.isPassing(60));
    }

    @Test
    void notPassingBelow50() {
        assertFalse(grades.isPassing(40));
    }
}
