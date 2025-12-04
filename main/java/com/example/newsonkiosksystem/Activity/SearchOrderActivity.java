package com.example.newsonkiosksystem.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SearchOrderActivity extends AppCompatActivity {

    private EditText inputReferenceNumber;
    private TextView orderDetails;
    private Button btnDoneDisplayQR;
    private Button btnOrderHistory;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.search_reference_activity);

        inputReferenceNumber = findViewById(R.id.inputReferenceNumber);
        orderDetails = findViewById(R.id.orderDetails);
        btnDoneDisplayQR = findViewById(R.id.btnDoneDisplayQR);
        btnOrderHistory = findViewById(R.id.orderHistory);

        btnOrderHistory.setOnClickListener(view -> {
            Intent intent = new Intent(SearchOrderActivity.this, OrderHistory.class);
            startActivity(intent);
        });

        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("Orders");

        btnDoneDisplayQR.setOnClickListener(v -> {
            String referenceNumber = inputReferenceNumber.getText().toString().trim();

            if (referenceNumber.isEmpty()) {
                Toast.makeText(SearchOrderActivity.this, "Please enter a reference number", Toast.LENGTH_SHORT).show();
                return;
            }

            ordersRef.child(referenceNumber).get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    StringBuilder details = new StringBuilder();
                    details.append("Name: ").append(snapshot.child("Name").getValue(String.class)).append("\n");
                    details.append("Address: ").append(snapshot.child("Address").getValue(String.class)).append("\n");
                    details.append("Contact: ").append(snapshot.child("Contact").getValue(String.class)).append("\n");
                    details.append("Total Price: ").append(snapshot.child("TotalPrice").getValue(Double.class)).append("\n");
                    details.append("Reference: ").append(snapshot.child("ReferenceNumber").getValue(String.class)).append("\n");
                    details.append("Cart Items: ").append(snapshot.child("CartItems").getValue(String.class)).append("\n");


                    orderDetails.setText(details.toString());
                } else {
                    orderDetails.setText("No order found for the provided reference number.");
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(SearchOrderActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
            });
        });
    }
}