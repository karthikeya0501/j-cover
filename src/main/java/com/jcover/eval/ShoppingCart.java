package com.jcover.eval;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    private final List<Double> prices = new ArrayList<>();

    public void addItem(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        prices.add(price);
    }

    public boolean removeItem(double price) {
        return prices.remove(price);
    }

    public int getItemCount() {
        return prices.size();
    }

    public boolean isEmpty() {
        return prices.isEmpty();
    }

    public double getTotal() {
        double total = 0;
        for (double price : prices) {
            total += price;
        }
        return total;
    }

    public double getTotalWithDiscount() {
        double total = getTotal();
        if (total >= 100) {
            return total * 0.9;
        } else if (total >= 50) {
            return total * 0.95;
        } else {
            return total;
        }
    }
}