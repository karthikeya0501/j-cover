package com.jcover.eval;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryTest {

    @Test
    void emptyAtStart() {
        Library library = new Library();
        assertTrue(library.isEmpty());
        assertEquals(0, library.getBookCount());
        assertEquals("Empty", library.getStatus());
    }

    @Test
    void addAndHasBook() {
        Library library = new Library();
        library.addBook("Dune");
        assertTrue(library.hasBook("Dune"));
        assertEquals(1, library.getBookCount());
    }

    @Test
    void addEmptyTitleThrows() {
        Library library = new Library();
        assertThrows(IllegalArgumentException.class, () -> library.addBook("  "));
    }

    @Test
    void borrowRemovesBook() {
        Library library = new Library();
        library.addBook("Dune");
        assertTrue(library.borrowBook("Dune"));
        assertFalse(library.hasBook("Dune"));
        assertFalse(library.borrowBook("Dune"));
    }

    @Test
    void fewBooksStatus() {
        Library library = new Library();
        library.addBook("Dune");
        assertEquals("Few books", library.getStatus());
    }

    @Test
    void wellStockedStatus() {
        Library library = new Library();
        library.addBook("A");
        library.addBook("B");
        library.addBook("C");
        library.addBook("D");
        library.addBook("E");
        assertEquals("Well stocked", library.getStatus());
    }
}