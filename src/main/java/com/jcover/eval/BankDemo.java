package com.jcover.eval;

public class BankDemo {
    private final BankAccount account;
    private final ShoppingCart cart;
    private final Library library;

    public BankDemo(BankAccount account, ShoppingCart cart, Library library) {
        this.account = account;
        this.cart = cart;
        this.library = library;
    }

    public String checkout() {
        double total = cart.getTotalWithDiscount();
        if (cart.isEmpty()) {
            return "Cart is empty";
        }
        if (account.withdraw(total)) {
            return "Paid " + total;
        } else {
            return "Not enough money";
        }
    }

    public String borrow(String title) {
        if (library.hasBook(title)) {
            library.borrowBook(title);
            return "Borrowed " + title;
        } else {
            return "Not available";
        }
    }

    public String summary() {
        return account.getOwner() + " | " + account.getStatus()
                + " | books: " + library.getBookCount()
                + " | items: " + cart.getItemCount();
    }
}