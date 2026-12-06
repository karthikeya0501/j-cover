package com.jcover.eval;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankDemoTest {

    private BankDemo demoWith(double balance, double price) {
        BankAccount account = new BankAccount("Ana", balance);
        ShoppingCart cart = new ShoppingCart();
        if (price > 0) {
            cart.addItem(price);
        }
        Library library = new Library();
        library.addBook("Dune");
        return new BankDemo(account, cart, library);
    }

    @Test
    void checkoutEmptyCart() {
        BankDemo demo = demoWith(100, 0);
        assertEquals("Cart is empty", demo.checkout());
    }

    @Test
    void checkoutPaid() {
        BankDemo demo = demoWith(100, 20);
        assertEquals("Paid 20.0", demo.checkout());
    }

    @Test
    void checkoutNotEnoughMoney() {
        BankDemo demo = demoWith(10, 20);
        assertEquals("Not enough money", demo.checkout());
    }

    @Test
    void borrowAvailableBook() {
        BankDemo demo = demoWith(100, 0);
        assertEquals("Borrowed Dune", demo.borrow("Dune"));
    }

    @Test
    void borrowMissingBook() {
        BankDemo demo = demoWith(100, 0);
        assertEquals("Not available", demo.borrow("Unknown"));
    }

    @Test
    void summaryText() {
        BankDemo demo = demoWith(12000, 20);
        String summary = demo.summary();
        assertTrue(summary.contains("Ana"));
        assertTrue(summary.contains("VIP"));
        assertTrue(summary.contains("books: 1"));
        assertTrue(summary.contains("items: 1"));
    }
}