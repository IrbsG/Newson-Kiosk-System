package com.example.newsonkiosksystem.Activity;

public class CartItem {
    private String productName;
    private String productPrice;
    private String productImage;
    private int quantity;

    public CartItem(String productName,String productPrice, String productImage, int quantity) {
        this.productName = productName;
        this.productPrice = productPrice;
        this.productImage = productImage;
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductPrice() {
        return productPrice;
    }

    public String getProductImage() {
        return productImage; // Getter for the image
    }

    public int getQuantity() {return quantity;}
}
