package com.example.newsonkiosksystem.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.R;

public class OrderHistory extends AppCompatActivity {

    private Button btndone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_history);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();

        // Get reference to the TextView in the qrContainer layout
        TextView referenceNumbersTextView = findViewById(R.id.referenceNumbersTextView);

        // Fetch and display reference numbers using the FirebaseHelper class
        FirebaseHelper.fetchReferenceNumbers(referenceNumbersTextView);

        btndone = findViewById(R.id.btnDone);
        btndone.setOnClickListener(view -> {
            Intent intent = new Intent(OrderHistory.this, Order_Activity.class);
            startActivity(intent);
        });
    }
}
