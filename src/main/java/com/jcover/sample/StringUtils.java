package com.jcover.sample;

public class StringUtils {

    public String reverse(String text) {
        return new StringBuilder(text).reverse().toString();
    }

    public boolean isEmpty(String text) {
        if (text == null) {
            return true;
        }
        return text.isEmpty();
    }

    public String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}
