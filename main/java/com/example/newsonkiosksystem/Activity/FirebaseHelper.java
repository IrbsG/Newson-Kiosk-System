package com.example.newsonkiosksystem.Activity;

import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class FirebaseHelper {

    // Method to fetch all reference numbers and display them in the TextView
    public static void fetchReferenceNumbers(TextView referenceNumbersTextView) {
        // Get reference to Firebase database
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ordersRef = database.getReference("Orders");

        // Fetch all reference numbers from Firebase
        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // StringBuilder to accumulate the reference numbers
                StringBuilder referenceNumbers = new StringBuilder();

                // Check if there are any orders
                if (!dataSnapshot.hasChildren()) {
                    referenceNumbers.append("No orders available.");
                } else {
                    // Iterate through all the orders and get the reference numbers
                    for (DataSnapshot orderSnapshot : dataSnapshot.getChildren()) {
                        String referenceNumber = orderSnapshot.child("ReferenceNumber").getValue(String.class);
                        if (referenceNumber != null) {
                            // Append each reference number to the StringBuilder
                            referenceNumbers.append(referenceNumber).append("\n");
                        }
                    }
                }

                // Update the TextView with the reference numbers
                // Make sure to update UI on the main thread
                referenceNumbersTextView.post(() -> referenceNumbersTextView.setText(referenceNumbers.toString()));
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle possible errors
                Toast.makeText(referenceNumbersTextView.getContext(), "Failed to load reference numbers", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
