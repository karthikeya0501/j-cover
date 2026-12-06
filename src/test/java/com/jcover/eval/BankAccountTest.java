package com.jcover.eval;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankAccountTest {

    @Test
    void depositAddsToBalance() {
        BankAccount account = new BankAccount("Ana", 100);
        account.deposit(50);
        assertEquals(150, account.getBalance());
    }

    @Test
    void depositNegativeThrows() {
        BankAccount account = new BankAccount("Ana", 100);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));
    }

    @Test
    void withdrawSuccess() {
        BankAccount account = new BankAccount("Ana", 100);
        assertTrue(account.withdraw(40));
        assertEquals(60, account.getBalance());
    }

    @Test
    void withdrawTooMuchFails() {
        BankAccount account = new BankAccount("Ana", 100);
        assertFalse(account.withdraw(200));
        assertEquals(100, account.getBalance());
    }

    @Test
    void withdrawNegativeThrows() {
        BankAccount account = new BankAccount("Ana", 100);
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-5));
    }

    @Test
    void vipWhenBalanceHigh() {
        assertTrue(new BankAccount("Ana", 10000).isVip());
        assertEquals("VIP", new BankAccount("Ana", 12000).getStatus());
    }

    @Test
    void standardAndBasicStatus() {
        assertEquals("Standard", new BankAccount("Ana", 1000).getStatus());
        assertEquals("Basic", new BankAccount("Ana", 100).getStatus());
    }
}