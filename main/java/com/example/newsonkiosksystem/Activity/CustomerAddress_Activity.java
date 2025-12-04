package com.example.newsonkiosksystem.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.Activity.Activity_QR;
import com.example.newsonkiosksystem.Activity.CartManager;
import com.example.newsonkiosksystem.Activity.dorp_activity;
import com.example.newsonkiosksystem.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

public class CustomerAddress_Activity extends AppCompatActivity {

    private EditText editTextName, editTextAddress, editTextContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_csinfo);


        editTextName = findViewById(R.id.name_input);
        editTextAddress = findViewById(R.id.address_input);
        editTextContact = findViewById(R.id.contact_number_input);

        Button btnCheckout = findViewById(R.id.btn_next);
        btnCheckout.setOnClickListener(view -> {

            String name = editTextName.getText().toString().trim();
            String address = editTextAddress.getText().toString().trim();
            String contact = editTextContact.getText().toString().trim();

            // Validate name (only letters and spaces allowed)
            if (!Pattern.matches("^[a-zA-Z ]+$", name)) {
                Toast.makeText(this, "Name should contain only letters and spaces.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate contact (11 digits, starts with 0)
            if (!Pattern.matches("^0\\d{10}$", contact)) {
                Toast.makeText(this, "Contact should be exactly 11 digits and start with 0.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Ensure no fields are empty
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(address) || TextUtils.isEmpty(contact)) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String cartItemName = "";
            double totalPrice = 0.0;
            if (!CartManager.getInstance().getCartItems().isEmpty()) {
                cartItemName = CartManager.getInstance().getCartItems().get(0).getProductName();
                totalPrice = CartManager.getInstance().calculateTotal();
            }

            // Save to Firebase with a unique reference number
            String referenceNumber = saveToFirebase(name, address, contact, cartItemName, totalPrice);

            // Pass data to the next activity
            Intent intent = new Intent(CustomerAddress_Activity.this, Activity_QR.class);
            intent.putExtra("Name", name);
            intent.putExtra("Address", address);
            intent.putExtra("Contact", contact);
            intent.putExtra("CartItemName", cartItemName);
            intent.putExtra("TotalPrice", totalPrice);
            intent.putExtra("ReferenceNumber", referenceNumber); // Pass the reference number
            startActivity(intent);
        });

    }

    private String saveToFirebase(String name, String address, String contact, String cartItemName, double totalPrice) {
        // Initialize Firebase Database reference
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ordersRef = database.getReference("Orders");

        String referenceNumber = generateReferenceNumber();
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("Name", name);
        orderDetails.put("Address", address);
        orderDetails.put("Contact", contact);
        orderDetails.put("CartItemName", cartItemName);
        orderDetails.put("TotalPrice", totalPrice);
        orderDetails.put("ReferenceNumber", referenceNumber);

        // Save the data to Firebase under the unique reference number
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