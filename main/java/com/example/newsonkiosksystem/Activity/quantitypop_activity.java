package com.example.newsonkiosksystem.Activity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.R;

public class quantitypop_activity extends AppCompatActivity {

    private EditText quarterEditText, halfEditText, oneEditText;
    private TextView totalTextView;
    private int quarterQuantity = 0, halfQuantity = 0, oneQuantity = 0;
    private double productPrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quantitypop);

        String productName = getIntent().getStringExtra("productName");
        String productPriceStr = getIntent().getStringExtra("productPrice");
        String productImageBase64 = getIntent().getStringExtra("productImageBase64");

        // Set the product details in the UI
        TextView productNameText = findViewById(R.id.productNameText);
        ImageView productImage = findViewById(R.id.productImage);
        TextView productPriceText = findViewById(R.id.productPriceText);

        productNameText.setText(productName);
        productPrice = Double.parseDouble(productPriceStr);
        productPriceText.setText("Price: P" + productPriceStr);

        // Decode the base64 image and display it
        byte[] decodedBytes = Base64.decode(productImageBase64, Base64.DEFAULT);
        Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        productImage.setImageBitmap(decodedBitmap);

        // 1/4 Kilo
        Button minusQuarterButton = findViewById(R.id.minusQuarterButton);
        Button plusQuarterButton = findViewById(R.id.plusQuarterButton);
        quarterEditText = findViewById(R.id.quarterEditText);

        // 1/2 Kilo
        Button minusHalfButton = findViewById(R.id.minusHalfButton);
        Button plusHalfButton = findViewById(R.id.plusHalfButton);
        halfEditText = findViewById(R.id.halfEditText);

        // 1 Kilo
        Button minusOneButton = findViewById(R.id.minusOneButton);
        Button plusOneButton = findViewById(R.id.plusOneButton);
        oneEditText = findViewById(R.id.oneEditText);

        totalTextView = findViewById(R.id.totalTextView);

        // Set up listeners for 1/4 Kilo
        minusQuarterButton.setOnClickListener(v -> updateQuantity(quarterEditText, quarterQuantity, -1, "quarterQuantity"));
        plusQuarterButton.setOnClickListener(v -> updateQuantity(quarterEditText, quarterQuantity, 1, "quarterQuantity"));

        // Set up listeners for 1/2 Kilo
        minusHalfButton.setOnClickListener(v -> updateQuantity(halfEditText, halfQuantity, -1, "halfQuantity"));
        plusHalfButton.setOnClickListener(v -> updateQuantity(halfEditText, halfQuantity, 1, "halfQuantity"));

        // Set up listeners for 1 Kilo
        minusOneButton.setOnClickListener(v -> updateQuantity(oneEditText, oneQuantity, -1, "oneQuantity"));
        plusOneButton.setOnClickListener(v -> updateQuantity(oneEditText, oneQuantity, 1, "oneQuantity"));

        // Add TextWatcher to update quantity variables when EditText changes
        quarterEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateQuantityFromEditText(quarterEditText, s.toString(), "quarterQuantity");
            }
        });

        halfEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateQuantityFromEditText(halfEditText, s.toString(), "halfQuantity");
            }
        });

        oneEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateQuantityFromEditText(oneEditText, s.toString(), "oneQuantity");
            }
        });

        // Cancel and Order buttons
        Button cancelButton = findViewById(R.id.cancelButton);
        Button orderButton = findViewById(R.id.orderButton);

        cancelButton.setOnClickListener(v -> finish()); // Close the activity

        orderButton.setOnClickListener(v -> {
            // Handle the order logic here
            Toast.makeText(this, "Order placed!", Toast.LENGTH_SHORT).show();
        });

        updateTotalPrice();
    }

    private void updateQuantity(EditText editText, int currentQuantity, int change, String quantityType) {
        int newQuantity = Math.max(currentQuantity + change, 0); // Prevent negative quantity

        // Update the EditText with the new quantity
        editText.setText(String.valueOf(newQuantity));

        // Update the corresponding quantity variable based on quantityType
        switch (quantityType) {
            case "quarterQuantity":
                quarterQuantity = newQuantity;
                break;
            case "halfQuantity":
                halfQuantity = newQuantity;
                break;
            case "oneQuantity":
                oneQuantity = newQuantity;
                break;
        }

        // Recalculate and update total price
        updateTotalPrice();
    }


    private void updateQuantityFromEditText(EditText editText, String quantityText, String quantityType) {
        int newQuantity = quantityText.isEmpty() ? 0 : Integer.parseInt(quantityText);

        // Update the corresponding quantity variable
        updateQuantityVariable(newQuantity, quantityType);

        updateTotalPrice();
    }

    private void updateQuantityVariable(int newQuantity, String quantityType) {
        switch (quantityType) {
            case "quarterQuantity":
                quarterQuantity = newQuantity;
                break;
            case "halfQuantity":
                halfQuantity = newQuantity;
                break;
            case "oneQuantity":
                oneQuantity = newQuantity;
                break;
        }
    }

    private void updateTotalPrice() {
        double totalPrice = (quarterQuantity * (productPrice / 4)) +
                (halfQuantity * (productPrice / 2)) +
                (oneQuantity * productPrice);
        totalTextView.setText("TOTAL   P" + String.format("%.2f", totalPrice));
    }
}
