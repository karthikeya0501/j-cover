package com.jcover.sample;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StringUtilsTest {

    private final StringUtils utils = new StringUtils();

    @Test
    void reverseReversesText() {
        assertEquals("cba", utils.reverse("abc"));
    }

    @Test
    void isEmptyReturnsTrueForNull() {
        assertTrue(utils.isEmpty(null));
    }

    @Test
    void isEmptyReturnsTrueForEmpty() {
        assertTrue(utils.isEmpty(""));
    }

    @Test
    void isEmptyReturnsFalseForText() {
        assertFalse(utils.isEmpty("hello"));
    }

    @Test
    void capitalizeReturnsNullForNull() {
        assertNull(utils.capitalize(null));
    }

    @Test
    void capitalizeReturnsEmptyForEmpty() {
        assertEquals("", utils.capitalize(""));
    }

    @Test
    void capitalizeUpperCasesFirstLetter() {
        assertEquals("Hello", utils.capitalize("hello"));
    }
}
