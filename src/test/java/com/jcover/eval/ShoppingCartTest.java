package com.jcover.eval;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShoppingCartTest {

    @Test
    void emptyAtStart() {
        ShoppingCart cart = new ShoppingCart();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getItemCount());
        assertEquals(0, cart.getTotal());
    }

    @Test
    void addItemsAndTotal() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(10);
        cart.addItem(20);
        assertEquals(2, cart.getItemCount());
        assertEquals(30, cart.getTotal());
    }

    @Test
    void addNegativePriceThrows() {
        ShoppingCart cart = new ShoppingCart();
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(0));
    }

    @Test
    void removeItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(10);
        assertTrue(cart.removeItem(10));
        assertTrue(cart.isEmpty());
        assertFalse(cart.removeItem(10));
    }

    @Test
    void discountOver100() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(60);
        cart.addItem(60);
        assertEquals(108, cart.getTotalWithDiscount());
    }

    @Test
    void discountOver50() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(60);
        assertEquals(57, cart.getTotalWithDiscount());
    }

    @Test
    void noDiscountUnder50() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(20);
        assertEquals(20, cart.getTotalWithDiscount());
    }
}