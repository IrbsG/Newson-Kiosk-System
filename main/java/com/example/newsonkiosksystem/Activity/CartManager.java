package com.example.newsonkiosksystem.Activity;


import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private List<CartItem> cartItems;
    private static CartManager instance;

    public CartManager() {
        cartItems = new ArrayList<>();
    }

    public void addToCart(CartItem item) {
        cartItems.add(item);
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public double getTotalPrice() {
        double total = 0.0;
        for (CartItem item : cartItems) {
            total += Double.parseDouble(String.valueOf(item.getProductPrice()));
        }
        return total;
    }
    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }
    public void addItem(CartItem item) {
        cartItems.add(item);
    }
    public double calculateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            double price = Double.parseDouble(item.getProductPrice()); // Convert to double
            total += item.getQuantity() * price; // Use the converted value
        }
        return total;
    }
    public void clearCart() {
        cartItems.clear();
    }

    public void removeItem(CartItem item) {
        cartItems.remove(item);
    }


}
