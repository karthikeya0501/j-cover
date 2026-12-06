package com.jcover.eval;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final List<String> books = new ArrayList<>();

    public void addBook(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        books.add(title);
    }

    public boolean borrowBook(String title) {
        return books.remove(title);
    }

    public boolean hasBook(String title) {
        return books.contains(title);
    }

    public int getBookCount() {
        return books.size();
    }

    public boolean isEmpty() {
        return books.isEmpty();
    }

    public String getStatus() {
        if (books.isEmpty()) {
            return "Empty";
        } else if (books.size() >= 5) {
            return "Well stocked";
        } else {
            return "Few books";
        }
    }
}