package com.example.newsonkiosksystem.Activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;

import androidx.activity.EdgeToEdge;

import android.util.Log;

import android.widget.Toast;


import com.example.newsonkiosksystem.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;


public class dorp_activity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dorp);


        Button btndelivery = findViewById(R.id.dbutton2);
        btndelivery.setOnClickListener(view ->{
            Intent intent = new Intent(dorp_activity.this, CustomerAddress_Activity.class);
            startActivity(intent);
        });

        // Button setup
        Button btnPickup = findViewById(R.id.pbutton3);
        btnPickup.setOnClickListener(view -> {

            String name = "";
            String address = "";
            String contact = "";

            String cartItemName = "";
            double totalPrice = 0.0;
            int quantity = 0;

            if (CartManager.getInstance().getCartItems().isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return; // Prevent proceeding if cart is empty
            }

            cartItemName = CartManager.getInstance().getCartItems().get(0).getProductName();
            totalPrice = CartManager.getInstance().calculateTotal();
            quantity = CartManager.getInstance().getCartItems().get(0).getQuantity();

            String referenceNumber = saveToFirebase(name, address, contact, cartItemName, totalPrice, quantity);

            Intent intent = new Intent(dorp_activity.this, Activity_QR.class);
            intent.putExtra("Name", name);
            intent.putExtra("Address", address);
            intent.putExtra("Contact", contact);
            intent.putExtra("CartItemName", cartItemName);
            intent.putExtra("TotalPrice", totalPrice);
            intent.putExtra("Quantity", quantity);
            intent.putExtra("ReferenceNumber", referenceNumber);
            startActivity(intent);
        });
    }

    private String saveToFirebase(String name, String address, String contact, String cartItemName, double totalPrice, int quantity) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ordersRef = database.getReference("Orders");

        String referenceNumber = generateReferenceNumber();
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("Name", name);
        orderDetails.put("Address", address);
        orderDetails.put("Contact", contact);
        orderDetails.put("TotalPrice", totalPrice);
        orderDetails.put("ReferenceNumber", referenceNumber);

        // Save all cart items
        List<CartItem> cartItems = CartManager.getInstance().getCartItems();
        Map<String, Object> cartItemsMap = new HashMap<>();

        // Log cart items for debugging
        Log.d("CartDetails", "Saving the following cart items to Firebase:");
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            Log.d("CartDetails", "Item: " + item.getProductName() + ", Quantity: " + item.getQuantity() + ", Price: " + item.getProductPrice());

            Map<String, Object> itemDetails = new HashMap<>();
            itemDetails.put("Name", item.getProductName());
            itemDetails.put("Quantity", item.getQuantity());
            itemDetails.put("Price", item.getProductPrice());
            cartItemsMap.put("Item" + (i + 1), itemDetails);
        }

        orderDetails.put("CartItems", cartItemsMap);

        // Save to Firebase
        ordersRef.child(referenceNumber).setValue(orderDetails)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Order saved successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to save order", Toast.LENGTH_SHORT).show());

        return referenceNumber;
    }

    private String generateReferenceNumber() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder reference = new StringBuilder("REF-");
        for (int i = 0; i < 6; i++) {
            reference.append(chars.charAt(random.nextInt(chars.length())));
        }
        return reference.toString();
    }
}