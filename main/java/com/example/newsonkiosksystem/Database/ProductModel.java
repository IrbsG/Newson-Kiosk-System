package com.example.newsonkiosksystem.Database;

public class ProductModel {

    public static class Product {
        private String name;
        private String price;
        private String stock;
        private String imageUri; // Store image URI as a string

        public Product(String name, String price, String stock, String imageUri) {
            this.name = name;
            this.price = price;
            this.stock = stock;
            this.imageUri = imageUri;
        }

        // Empty constructor required for Firebase
        public Product() {
        }

        // Getters and setters
        public String getName() { return name; }
        public String getPrice() { return price; }
        public String getStock() { return stock; }
        public String getImageUri() { return imageUri; }
    }
}
