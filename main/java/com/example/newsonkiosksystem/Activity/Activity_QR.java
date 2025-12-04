package com.example.newsonkiosksystem.Activity;


import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class Activity_QR extends AppCompatActivity {

    private ImageView qrcodeImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qr);

        Button btndone = findViewById(R.id.btnDone);
        btndone.setOnClickListener(view -> {
            clearCart();
            Intent intent = new Intent(Activity_QR.this, Order_Activity.class);
            startActivity(intent);
        });

        String name = getIntent().getStringExtra("Name");
        String address = getIntent().getStringExtra("Address");
        String contact = getIntent().getStringExtra("Contact");
        double totalPrice = getIntent().getDoubleExtra("TotalPrice", 0.0);

        List<CartItem> cartItems = CartManager.getInstance().getCartItems();
        StringBuilder cartItemsString = new StringBuilder();

        for (CartItem item : cartItems) {
            double price = Double.parseDouble(item.getProductPrice());
            cartItemsString.append(item.getProductName()).append(" - Quantity: ")
                    .append(item.getQuantity()).append(" - Price: P")
                    .append(price * item.getQuantity()).append("\n");
        }

        qrcodeImageView = findViewById(R.id.qrCodeImageView);

        generateQRCode(name, address, contact, cartItemsString.toString(), totalPrice);
    }

    private void generateQRCode(String name, String address, String contact, String cartItems, double totalPrice) {
        try {
            JSONObject qrData = new JSONObject();
            qrData.put("Name", name);
            qrData.put("Address", address);
            qrData.put("Contact", contact);
            qrData.put("CartItems", cartItems);
            qrData.put("TotalPrice", totalPrice);

            String qrContent = qrData.toString();
            int size = 512;

            QRCodeWriter writer = new QRCodeWriter();
            com.google.zxing.common.BitMatrix bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, size, size);

            // Convert the BitMatrix to Bitmap
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            qrcodeImageView.setImageBitmap(bitmap);

        } catch (WriterException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error generating QR code", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearCart() {
        CartManager.getInstance().clearCart();
        Toast.makeText(this, "Cart cleared successfully!", Toast.LENGTH_SHORT).show();
    }
}