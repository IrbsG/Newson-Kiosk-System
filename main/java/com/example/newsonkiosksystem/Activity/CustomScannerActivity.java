package com.example.newsonkiosksystem.Activity;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;

import com.example.newsonkiosksystem.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.CaptureActivity;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class CustomScannerActivity extends CaptureActivity {

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private DecoratedBarcodeView barcodeScannerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.custom_scanner_activity);


        Button btnbackQRScanner = findViewById(R.id.btnBackQRScanner);
        btnbackQRScanner.setOnClickListener(view -> {
            Intent intent = new Intent(CustomScannerActivity.this, Order_Activity.class);
            startActivity(intent);

        });

        Button btnReference = findViewById(R.id.btnReferenceLayout);
        btnReference.setOnClickListener(view -> {
            Intent intent = new Intent(CustomScannerActivity.this, SearchOrderActivity.class);
            startActivity(intent);

        });

        barcodeScannerView = findViewById(R.id.barcode_scanner);

        barcodeScannerView.getBarcodeView().getCameraSettings().setRequestedCameraId(0);
        barcodeScannerView.getBarcodeView().setDecoderFactory(new com.journeyapps.barcodescanner.DefaultDecoderFactory(
                Collections.singletonList(BarcodeFormat.QR_CODE)
        ));

        barcodeScannerView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result != null) {
                    String scannedData = result.getText();
                    barcodeScannerView.pause();

                    // Resume scanning after 2 seconds
                    barcodeScannerView.postDelayed(() -> barcodeScannerView.resume(), 2000);

                    try {
                        // Parse the scanned QR data
                        JSONObject jsonObject = new JSONObject(scannedData);

                        String name = jsonObject.optString("Name", null);
                        String address = jsonObject.optString("Address", null);
                        String contact = jsonObject.optString("Contact", null);
                        String cartItems = jsonObject.optString("CartItems", null);
                        double totalPrice = jsonObject.optDouble("TotalPrice", -1);

                        if (name != null && address != null && contact != null && cartItems != null) {
                            String referenceNumber = saveToFirebase(name, address, contact, cartItems, totalPrice);

                            Intent intent = new Intent(CustomScannerActivity.this, DisplayQRCodeDataActivity.class);
                            intent.putExtra("Name", name);
                            intent.putExtra("Address", address);
                            intent.putExtra("Contact", contact);
                            intent.putExtra("CartItems", cartItems);
                            intent.putExtra("TotalPrice", totalPrice);
                            intent.putExtra("ReferenceNumber", referenceNumber);
                            startActivity(intent);
                        } else {
                            Toast.makeText(CustomScannerActivity.this, "Invalid QR code data", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(CustomScannerActivity.this, "Invalid QR code format", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {
            }
        });
    }

    private String saveToFirebase(String name, String address, String contact, String cartItems, double totalPrice) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ordersRef = database.getReference("Orders");

        String referenceNumber = generateReferenceNumber();
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("Name", name);
        orderDetails.put("Address", address);
        orderDetails.put("Contact", contact);
        orderDetails.put("CartItems", cartItems);
        orderDetails.put("TotalPrice", totalPrice);
        orderDetails.put("ReferenceNumber", referenceNumber);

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

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            barcodeScannerView.resume();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                barcodeScannerView.resume();
            } else {
                Toast.makeText(this, "Camera permission is required to scan QR codes", Toast.LENGTH_LONG).show();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (barcodeScannerView != null) {
            barcodeScannerView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeScannerView != null) {
            barcodeScannerView.resume();
        }
    }
}