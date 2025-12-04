package com.example.newsonkiosksystem.Activity;

import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseError;

import java.util.ArrayList;
import java.util.List;

import com.example.newsonkiosksystem.Database.ProductModel.Product;

public class ProductFilter {

    private List<Product> productList;

    public ProductFilter() {
        productList = new ArrayList<>(); // Initialize product list
    }

    // Method to fetch all products from Firebase under multiple categories
    public void fetchProducts(final OnProductsFetchedListener listener) {
        // Reference to all categories in Firebase
        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference();

        // Fetch data from all categories (e.g., "panels", "products", etc.)
        fetchData(productsRef.child("panels"), listener);
        fetchData(productsRef.child("products"), listener);
        fetchData(productsRef.child("Cement and Concrete"), listener);
        fetchData(productsRef.child("handpower tools"), listener);
        fetchData(productsRef.child("plumbing_parts"), listener);
        fetchData(productsRef.child("BricksnBlocks tools"), listener);
    }

    private void fetchData(DatabaseReference reference, final OnProductsFetchedListener listener) {
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Process the data here
                for (DataSnapshot productSnapshot : dataSnapshot.getChildren()) {
                    Product product = productSnapshot.getValue(Product.class);
                    if (product != null) {
                        productList.add(product); // Add product to the list
                    }
                }
                listener.onProductsFetched(productList); // Notify listener with the fetched products
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Firebase", "Error: " + databaseError.getMessage());
                listener.onError(databaseError.toException());
            }
        });
    }

    // Method to filter products by a specific letter
    public List<Product> filterProducts(String query) {
        List<Product> filteredList = new ArrayList<>();
        for (Product product : productList) {
            if (product.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(product);
            }
        }
        return filteredList;
    }

    // Interface for callback when products are fetched
    public interface OnProductsFetchedListener {
        void onProductsFetched(List<Product> products);
        void onError(Exception exception);
    }
}
