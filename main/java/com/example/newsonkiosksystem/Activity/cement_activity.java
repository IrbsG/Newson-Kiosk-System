package com.example.newsonkiosksystem.Activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.Database.ProductModel;
import com.example.newsonkiosksystem.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class cement_activity extends AppCompatActivity {

    private GridLayout mainContentContainer;
    private Uri selectedImageUri;
    private ImageView productImagePreview;
    private List<ProductModel.Product> cementList = new ArrayList<>();
    private DatabaseReference databaseRef;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();

        FirebaseApp.initializeApp(this);
        databaseRef = FirebaseDatabase.getInstance().getReference("Cement and Concrete");

        setContentView(R.layout.activity_cement);

        mainContentContainer = findViewById(R.id.mainContentContainer);

        fetchProductsFromRealtimeDatabase();

        ImageButton addCementProductButton = findViewById(R.id.addCementProductButton);
        if (addCementProductButton != null) {
            Log.d("OrderActivity", "Add Product Button initialized");
            addCementProductButton.setVisibility(View.VISIBLE);  // Ensure it's visible
            addCementProductButton.setOnClickListener(v -> showAddProductDialog());
        } else {
            Log.d("OrderActivity", "Add Product Button is null");
        }

        setupButton(R.id.nailsButton, Order_Activity.class);
        setupButton(R.id.panelingButton, Paneling_activity.class);
        setupButton(R.id.cementButton, cement_activity.class);
        setupButton(R.id.LumberButton, plumbing_activity.class);
        setupButton(R.id.paintButton, paintncoatings_activity.class);
        setupButton(R.id.bricksnblockButton, bricksnblocks_activity.class);
        setupButton(R.id.electricalButton, electricalsupplies_activity.class);
        setupButton(R.id.handpowerButton, handpower_activity.class);
        setupButton(R.id.insulationButton, insulation_activity.class);
    }
    private void setupButton(int buttonId, Class<?> activityClass) {
        ImageButton button = findViewById(buttonId);
        if (button != null) {
            button.setOnClickListener(v -> startActivity(activityClass));
        }
    }
    private void showAddProductDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.activity_addproduct, null);

        EditText productNameInput = dialogView.findViewById(R.id.productNameInput);
        EditText productPriceInput = dialogView.findViewById(R.id.productPriceInput);
        EditText productStockInput = dialogView.findViewById(R.id.productStockInput);
        productImagePreview = dialogView.findViewById(R.id.productImagePreview);
        Button selectImageButton = dialogView.findViewById(R.id.selectImageButton);

        selectedImageUri = null;

        selectImageButton.setOnClickListener(v -> pickImage());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        builder.setTitle("Add New Product");
        builder.setPositiveButton("Add", null); // Set to null to override default click behavior
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String productName = productNameInput.getText().toString().trim();
            String productPrice = productPriceInput.getText().toString().trim();
            String productStock = productStockInput.getText().toString().trim();

            // Validate inputs
            if (productName.isEmpty()) {
                productNameInput.setError("Product name is required");
                productNameInput.requestFocus();
                return;
            }
            if (productPrice.isEmpty()) {
                productPriceInput.setError("Product price is required");
                productPriceInput.requestFocus();
                return;
            }
            if (productStock.isEmpty()) {
                productStockInput.setError("Product stock is required");
                productStockInput.requestFocus();
                return;
            }
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please select an image!", Toast.LENGTH_SHORT).show();
                return;
            }

            String base64Image = encodeImageToBase64(selectedImageUri);
            if (base64Image != null) {
                ProductModel.Product newProduct = new ProductModel.Product(productName, productPrice, productStock, base64Image);
                saveProductToRealtimeDatabase(newProduct);
                Toast.makeText(this, "Product added successfully!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }

    private void saveProductToRealtimeDatabase(ProductModel.Product product) {
        String productId = databaseRef.push().getKey(); // Generate a unique key for the product
        if (productId != null) {
            databaseRef.child(productId).setValue(product)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Product saved successfully!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to save product: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void fetchProductsFromRealtimeDatabase() {
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                cementList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    ProductModel.Product product = snapshot.getValue(ProductModel.Product.class);
                    if (product != null) {
                        cementList.add(product);
                    }
                }
                updateUI();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(cement_activity.this, "Failed to fetch products: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        for (ProductModel.Product product : cementList) {
            addNewProductFrame(
                    product.getName(),
                    product.getPrice(),
                    product.getStock(),
                    product.getImageUri()
            );
        }
    }

    private void addNewProductFrame(String productName, String productPrice, String productStock, String base64Image) {
        int widthInDp = 125;
        int heightInDp = 125;
        float scale = getResources().getDisplayMetrics().density;
        int widthInPx = (int) (widthInDp * scale + 0.5f);
        int heightInPx = (int) (heightInDp * scale + 0.5f);

        // Create the FrameLayout
        FrameLayout newProductFrame = new FrameLayout(this);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = widthInPx;
        params.height = heightInPx;

        // Set default margins
        params.setMargins(25, 25, 25, 25);

        // Check if it's the 4th product
        int childCount = mainContentContainer.getChildCount();
        if ((childCount + 1) % 4 == 1) { // Assuming 0-based index
            params.setMargins(55, 25, 25, 25);
        }

        newProductFrame.setLayoutParams(params);
        newProductFrame.setBackgroundResource(R.drawable.rounded_corners);

        // Decode base64 image
        byte[] decodedBytes = Base64.decode(base64Image, Base64.DEFAULT);
        Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);

        // Create and configure ImageButton
        ImageButton productButton = new ImageButton(this);
        productButton.setImageBitmap(decodedBitmap);
        productButton.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        productButton.setBackgroundResource(R.drawable.rounded_corners);
        productButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        newProductFrame.addView(productButton);

        // Create and configure TextView for product details
        TextView productDetails = new TextView(this);
        productDetails.setText(String.format("%s\nPrice: %s\nStock: %s", productName, productPrice, productStock));
        productDetails.setTextColor(getResources().getColor(R.color.black));
        productDetails.setTextSize(9);
        productDetails.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        productDetails.setLayoutParams(textParams);
        newProductFrame.addView(productDetails);

        // Add click listener
        productButton.setOnClickListener(view -> {
            showQuantityPopup(productName, productPrice, base64Image);
        });

        // Add the FrameLayout to the main content container
        mainContentContainer.addView(newProductFrame);
    }

    private String encodeImageToBase64(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap != null) {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                return Base64.encodeToString(byteArray, Base64.DEFAULT);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");  // Allow only images
        intent.addCategory(Intent.CATEGORY_OPENABLE); // Make the file picker openable
        startActivityForResult(intent, 1);  // Use requestCode 1
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            // Get the URI of the selected file
            selectedImageUri = data.getData();

            // Show the selected image in the preview
            productImagePreview.setImageURI(selectedImageUri);
        }
    }
    private void startActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
    }

    private void setupQuantityButtons(Button increment, Button decrement, EditText quantityField,
                                      EditText quarterEditText, EditText halfEditText, EditText oneEditText,
                                      double pricePerUnit, TextView totalPriceText) {
        increment.setOnClickListener(v -> {
            int currentQuantity = parseQuantity(quantityField);
            quantityField.setText(String.valueOf(currentQuantity + 1));

            // Recalculate the total price
            calculateTotalPrice(quarterEditText, halfEditText, oneEditText, pricePerUnit, totalPriceText);
        });

        decrement.setOnClickListener(v -> {
            int currentQuantity = parseQuantity(quantityField);
            if (currentQuantity > 0) {
                quantityField.setText(String.valueOf(currentQuantity - 1));

                // Recalculate the total price
                calculateTotalPrice(quarterEditText, halfEditText, oneEditText, pricePerUnit, totalPriceText);
            }
        });
    }

    private void showQuantityPopup(String productName, String productPrice, String productImageBase64) {
        // Inflate the popup layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View popupView = inflater.inflate(R.layout.activity_quantitypop, null);

        // Find views in the popup layout
        TextView productNameText = popupView.findViewById(R.id.productNameText);
        ImageView productImage = popupView.findViewById(R.id.productImage);
        TextView productPriceText = popupView.findViewById(R.id.productPriceText);
        Button cancelButton = popupView.findViewById(R.id.cancelButton);
        Button orderButton = popupView.findViewById(R.id.orderButton);

        // Quantity Views for each section
        EditText quarterEditText = popupView.findViewById(R.id.quarterEditText);
        EditText halfEditText = popupView.findViewById(R.id.halfEditText);
        EditText oneEditText = popupView.findViewById(R.id.oneEditText);

        // Total Price TextView
        TextView totalPriceText = popupView.findViewById(R.id.totalTextView);

        // Set product details
        productNameText.setText(productName);
        productPriceText.setText("Price: " + productPrice);

        // Decode and set product image
        byte[] decodedBytes = Base64.decode(productImageBase64, Base64.DEFAULT);
        Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        productImage.setImageBitmap(decodedBitmap);

        // Convert productPrice to a double
        double pricePerUnit = Double.parseDouble(productPrice);

        // Create and show dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(popupView);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();

        // Reusable method for increment/decrement setup
        setupQuantityButtons(popupView.findViewById(R.id.plusQuarterButton), popupView.findViewById(R.id.minusQuarterButton),
                quarterEditText, quarterEditText, halfEditText, oneEditText, pricePerUnit, totalPriceText);

        setupQuantityButtons(popupView.findViewById(R.id.plusHalfButton), popupView.findViewById(R.id.minusHalfButton),
                halfEditText, quarterEditText, halfEditText, oneEditText, pricePerUnit, totalPriceText);

        setupQuantityButtons(popupView.findViewById(R.id.plusOneButton), popupView.findViewById(R.id.minusOneButton),
                oneEditText, quarterEditText, halfEditText, oneEditText, pricePerUnit, totalPriceText);

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        orderButton.setOnClickListener(v -> {
            // Get the quantities for each option
            int quantity1_4Value = parseQuantity(quarterEditText);
            int quantity1_2Value = parseQuantity(halfEditText);
            int quantity1kiloValue = parseQuantity(oneEditText);

            // Dismiss the current dialog
            dialog.dismiss();

            if (quantity1_4Value > 0) {
                double priceForQuarter = pricePerUnit * 0.25; // Calculate price
                String priceForQuarterStr = String.valueOf(priceForQuarter); // Convert back to String for display
                CartManager.getInstance().addItem(new CartItem(
                        productName + " (1/4 Kilo)", priceForQuarterStr, productImageBase64, quantity1_4Value
                ));
            }

            if (quantity1_2Value > 0) {
                double priceForHalf = pricePerUnit * 0.5; // Calculate price
                String priceForHalfStr = String.valueOf(priceForHalf); // Convert back to String for display
                CartManager.getInstance().addItem(new CartItem(
                        productName + " (1/2 Kilo)", priceForHalfStr, productImageBase64, quantity1_2Value
                ));
            }

            if (quantity1kiloValue > 0) {
                String priceForKiloStr = String.valueOf(pricePerUnit); // Convert to String for display
                CartManager.getInstance().addItem(new CartItem(
                        productName + " (1 Kilo)", priceForKiloStr, productImageBase64, quantity1kiloValue
                ));
            }


            // Show confirmation popup or Toast
            showAddedToCartPopup(productName, productPrice, quantity1_4Value, quantity1_2Value, quantity1kiloValue);
        });

    }

    private void showAddedToCartPopup(String productName, String productPrice, int quantity1_4, int quantity1_2, int quantity1kilo) {
        // Inflate the "added to cart" popup layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View addedToCartView = inflater.inflate(R.layout.activity_addedtocart, null);

        // Find views in the "added to cart" layout
        TextView addedToCartMessage = addedToCartView.findViewById(R.id.item_added_message);
        Button noButton = addedToCartView.findViewById(R.id.button_no);
        Button yesButton = addedToCartView.findViewById(R.id.button_yes);

        // Set the "added to cart" message dynamically
        addedToCartMessage.setText(productName + " has been added to your cart! Do you want to proceed to checkout?");

        // Create an AlertDialog to show the "added to cart" popup
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(addedToCartView);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();

        // Set click listeners for buttons
        noButton.setOnClickListener(v -> dialog.dismiss());
        yesButton.setOnClickListener(v -> {
            dialog.dismiss();
            showCartPopup();
        });
    }

    private int parseQuantity(EditText quantityField) {
        try {
            return Integer.parseInt(quantityField.getText().toString());
        } catch (NumberFormatException e) {
            return 0; // Default to 0 if the input is invalid
        }
    }
    private void calculateTotalPrice(EditText quarterEditText, EditText halfEditText, EditText oneEditText, double pricePerUnit, TextView totalTextView) {
        int quantity1_4Value = parseQuantity(quarterEditText);
        int quantity1_2Value = parseQuantity(halfEditText);
        int quantity1kiloValue = parseQuantity(oneEditText);

        // Calculate the total price
        double totalPrice = (quantity1_4Value * pricePerUnit * 0.25) +  // 1/4 kilo price
                (quantity1_2Value * pricePerUnit * 0.5) +  // 1/2 kilo price
                (quantity1kiloValue * pricePerUnit);       // 1 kilo price

        // Update the total price text
        totalTextView.setText(String.format("TOTAL   %.2f", totalPrice));
    }

    private void showCartPopup() {
        // Inflate the cart layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View cartView = inflater.inflate(R.layout.activity_cart, null);

        // Initialize the views from the cart layout
        Button backButton = cartView.findViewById(R.id.backButton);
        Button checkoutButton = cartView.findViewById(R.id.proceedToCheckoutButton);
        TextView totalPrice = cartView.findViewById(R.id.totalPrice);
        GridLayout cartItemsGrid = cartView.findViewById(R.id.cartGridLayout);  // Ensure you're using GridLayout

        // Clear previous views in the cartItemsGrid
        cartItemsGrid.removeAllViews();

        // Set GridLayout properties to display items in two columns
        cartItemsGrid.setColumnCount(2);  // 2 columns in the GridLayout
        cartItemsGrid.setRowCount(GridLayout.UNDEFINED);  // Let GridLayout adjust rows dynamically
        cartItemsGrid.setPadding(16, 16, 16, 16);  // Add padding for the GridLayout

        // Get cart items and display them
        for (CartItem item : CartManager.getInstance().getCartItems()) {
            // Inflate the cart item layout for each item
            View itemView = inflater.inflate(R.layout.cart_item_layout, null);

            ImageView itemImageView = itemView.findViewById(R.id.itemImage);
            // Decode the base64 image and set it
            byte[] decodedBytes = Base64.decode(item.getProductImage(), Base64.DEFAULT);
            Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            itemImageView.setImageBitmap(decodedBitmap);

            TextView itemNameView = itemView.findViewById(R.id.itemName);
            TextView itemQuantityView = itemView.findViewById(R.id.itemQuantity);
            TextView itemPriceView = itemView.findViewById(R.id.itemPrice);
            Button removeButton = itemView.findViewById(R.id.removeButton);  // Get the remove button

            // Set the item name, quantity, and price
            itemNameView.setText(item.getProductName());
            itemQuantityView.setText(String.valueOf(item.getQuantity()) + " kilo");  // Adjust quantity text
            itemPriceView.setText("P" + item.getProductPrice());  // Show price

            // Set up the remove button
            removeButton.setOnClickListener(v -> {
                CartManager.getInstance().removeItem(item);  // Remove the item from the cart
                cartItemsGrid.removeView(itemView);  // Remove the item view from the UI
                updateTotalPrice(totalPrice);  // Update the total price after removal
            });

            // Set layout parameters for proper item spacing and margins
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.setMargins(8, 8, 8, 8);  // Add margins around each item
            params.width = GridLayout.LayoutParams.WRAP_CONTENT;  // Allow width to wrap content
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;  // Allow height to wrap content
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED);  // Ensure each item is properly placed in rows
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED);
            itemView.setLayoutParams(params);  // Apply the layout parameters

            // Add the item view to the GridLayout
            cartItemsGrid.addView(itemView);
        }


        updateTotalPrice(totalPrice);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(cartView);
        builder.setCancelable(true);
        AlertDialog dialog = builder.create();
        dialog.show();


        backButton.setOnClickListener(v -> dialog.dismiss());


        checkoutButton.setOnClickListener(v -> {
            if (CartManager.getInstance().getCartItems().isEmpty()) {

                Toast.makeText(this, "Your cart is empty.", Toast.LENGTH_SHORT).show();
            } else {

                Intent intent = new Intent(cement_activity.this, dorp_activity.class);
                intent.putExtra("TotalPrice", CartManager.getInstance().calculateTotal());  // Pass the updated total price
                startActivity(intent);
                Toast.makeText(this, "Proceeding to Checkout...", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }


    private void updateTotalPrice(TextView totalPrice) {
        double total = CartManager.getInstance().calculateTotal();
        totalPrice.setText("P" + total);
    }

    private void showDorpLayoutPopup() {
        // Inflate the activity_dorp layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View dorpView = inflater.inflate(R.layout.activity_dorp, null);

        // Initialize any views from the dorp layout (e.g., buttons or text views)
        Button proceedButton = dorpView.findViewById(R.id.dbutton2);
        Button cancelButton = dorpView.findViewById(R.id.pbutton3);

        // Create an AlertDialog to display the activity_dorp popup
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dorpView);
        builder.setCancelable(true);  // Allows the dialog to be dismissed by tapping outside
        AlertDialog dorpDialog = builder.create();

        // Show the dorp popup dialog
        dorpDialog.show();

        // Set click listeners for the buttons
        cancelButton.setOnClickListener(v -> dorpDialog.dismiss());  // Dismiss the dialog when clicked

        proceedButton.setOnClickListener(v -> {
            dorpDialog.dismiss();  // Close the current dialog first
            showPaymentLayoutPopup();  // Then show the next popup
        });
    }

    private void showPaymentLayoutPopup() {
        // Inflate the activity_payment_method layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View dorpView = inflater.inflate(R.layout.activity_payment_method, null);

        // Initialize the checkout button from the dorp layout
        Button checkout = dorpView.findViewById(R.id.btn_checkout);

        // Create an AlertDialog to display the payment method popup
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dorpView);
        builder.setCancelable(true);  // Allows the dialog to be dismissed by tapping outside
        AlertDialog dorpDialog = builder.create();

        // Show the dorp popup dialog
        dorpDialog.show();

        // Set click listener for the checkout button
        checkout.setOnClickListener(v -> {
            dorpDialog.dismiss();  // Close the current dialog
            CustomerAddress_Activity cs = new CustomerAddress_Activity();
            Intent intent = new Intent(this, CustomerAddress_Activity.class);
            startActivity(intent);// Then show the next popup
        });
    }

    private void showCsInfoLayoutPopup() {
        // Inflate the activity_csinfo layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View csInfoView = inflater.inflate(R.layout.activity_csinfo, null);

        // Initialize any views from the csinfo layout (e.g., buttons or text views)
        Button someButton = csInfoView.findViewById(R.id.btn_next);  // Replace with actual button ID from activity_csinfo

        // Create an AlertDialog to display the csinfo popup
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(csInfoView);
        builder.setCancelable(true);  // Allows the dialog to be dismissed by tapping outside
        AlertDialog csInfoDialog = builder.create();

        // Show the csinfo popup dialog
        csInfoDialog.show();

        // Set click listener for the button
        someButton.setOnClickListener(v -> {
            csInfoDialog.dismiss();
            Intent intent = new Intent(this, Activity_QR.class);
            startActivity(intent);
        });
    }
}
