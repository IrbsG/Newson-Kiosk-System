package com.example.newsonkiosksystem.Activity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.print.pdf.PrintedPdfDocument;
import android.util.Log;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.newsonkiosksystem.R;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DisplayQRCodeDataActivity extends AppCompatActivity {

    private TextView customerInfoTextView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display_qr_code_data);


        Button btndoneDisplayQR = findViewById(R.id.btnDoneDisplayQR);
        btndoneDisplayQR.setOnClickListener(view -> {
            Intent intent = new Intent(DisplayQRCodeDataActivity.this, Order_Activity.class);
            startActivity(intent);
        });

        Button btnPrint = findViewById(R.id.btnPrint);

        customerInfoTextView = findViewById(R.id.customerInfoTextView);

        String name = getIntent().getStringExtra("Name");
        String address = getIntent().getStringExtra("Address");
        String contact = getIntent().getStringExtra("Contact");
        String cartItems = getIntent().getStringExtra("CartItems");
        double totalPrice = getIntent().getDoubleExtra("TotalPrice", 0);
        String referenceNumber = getIntent().getStringExtra("ReferenceNumber");

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentDateTime = dateFormat.format(new Date());

        String customerInfo;
        if (name != null && address != null && contact != null) {
            customerInfo = "_________________________________________\n"
                    + "\n"
                    + "            Newson Trading Supplies         \n"
                    + "                                            \n"
                    + "_________________________________________\n"
                    + "Item                    Quantity                   Price\n"
                    + "_________________________________________\n"
                    + "Order Details:\n" + (cartItems != null ? cartItems : "No cart items")
                    + "_________________________________________\n"
                    + "Delivery Fee:                             ₱100.00\n"
                    + "Vat (12%):                                ₱" + String.format("%.2f", (totalPrice * 0.12)) + "\n"
                    + "Total Price:                              ₱" + totalPrice + "\n"
                    + "_________________________________________\n"
                    + "Date: " + currentDateTime + "\n"
                    + "Thank you for ordering in Newson            \n"
                    + "Reference Number: " + referenceNumber + "\n"
                    + "Name: " + name + "\n"
                    + "Address: " + address + "\n"
                    + "Contact: " + contact + "\n"
                    + "_________________________________________\n"
                    + "Signature Over Printed Name:"
                    + "\n"
                    + "\n"
                    + "            Newson Trading Supplies         \n"
                    + "\n"
                    + "\n"
                    + "            " + name + "\n"
                    + "\n"
                    + "\n";
            customerInfoTextView.setText(customerInfo);
        }

        else {
            customerInfo = "No data received.";
            customerInfoTextView.setText(customerInfo);
        }

        btnPrint.setOnClickListener(view -> {
            try {
                printDocument(customerInfo);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void printDocument(String content) {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager != null) {
            PrintAttributes attributes = new PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_B5)
                    .setResolution(new PrintAttributes.Resolution("default", "default", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build();

            printManager.print("QRCodeDetails", new CustomPrintDocumentAdapter(this, content), attributes);
        } else {
            Toast.makeText(this, "Printing service not available", Toast.LENGTH_SHORT).show();
        }
    }
}