package com.example.newsonkiosksystem.Activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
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

import androidx.appcompat.app.AppCompatActivity;

import com.example.newsonkiosksystem.Database.ProductModel.Product;
import com.example.newsonkiosksystem.R;

import java.util.List;
public class start_activity extends AppCompatActivity {

    private ProductFilter productFilter;
    private LinearLayout mainContent;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();
        setContentView(R.layout.activity_orderstart);


        productFilter = new ProductFilter();


        productFilter.fetchProducts(new ProductFilter.OnProductsFetchedListener() {
            @Override
            public void onProductsFetched(List<Product> panels) {
                // Initial setup of products or content if needed
            }

            @Override
            public void onError(Exception exception) {
                // Handle error
                exception.printStackTrace();
            }
        });


        searchInput = findViewById(R.id.searchInput);
        mainContent = findViewById(R.id.mainContent);


        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        setupButton(R.id.nailsButton, Order_Activity.class);
        setupButton(R.id.panelingButton, Paneling_activity.class);
        setupButton(R.id.cementButton, cement_activity.class);
        setupButton(R.id.LumberButton, plumbing_activity.class);
        setupButton(R.id.paintButton, paintncoatings_activity.class);
        setupButton(R.id.bricksnblockButton, bricksnblocks_activity.class);
        setupButton(R.id.electricalButton, electricalsupplies_activity.class);
        setupButton(R.id.handpowerButton, handpower_activity.class);
        setupButton(R.id.insulationButton, insulation_activity.class);

        ImageButton cart = findViewById(R.id.cartButton);
        cart.setOnClickListener(v -> showCartPopup());

        ImageButton qrbtn = findViewById(R.id.qrButton);
        qrbtn.setOnClickListener(v -> startActivity(CustomScannerActivity.class));
    }

    private void setupButton(int buttonId, Class<?> activityClass) {
        ImageButton button = findViewById(buttonId);
        if (button != null) {
            button.setOnClickListener(v -> startActivity(activityClass));
        }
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

                Intent intent = new Intent(start_activity.this, dorp_activity.class);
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

    private void filterProducts(String query) {
        List<Product> filteredProducts = productFilter.filterProducts(query);

        // Clear the previous content
        mainContent.removeAllViews();

        if (filteredProducts.isEmpty()) {
            TextView noResults = new TextView(this);
            noResults.setText("No products found.");
            noResults.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            mainContent.addView(noResults);
        } else {
            for (Product product : filteredProducts) {
                addProductFrame(product);
            }
        }
    }


    private void addProductFrame(Product product) {
        int widthInDp = 150;  // Adjust width
        int heightInDp = 150; // Adjust height
        float scale = getResources().getDisplayMetrics().density;
        int widthInPx = (int) (widthInDp * scale + 0.5f);
        int heightInPx = (int) (heightInDp * scale + 0.5f);

        // Create a FrameLayout to hold the product image and details
        FrameLayout productFrame = new FrameLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(widthInPx, heightInPx);
        params.setMargins(10, 10, 10, 10);  // Add margins for spacing
        productFrame.setLayoutParams(params);

        // Set background with rounded corners (frame)
        productFrame.setBackgroundResource(R.drawable.rounded_corners);

        // Create an ImageView for the product image
        ImageView productImage = new ImageView(this);
        productImage.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        productImage.setImageBitmap(getProductImageBitmap(product.getImageUri())); // Assuming product.getImageUri() contains the image

        // Set the scale type for the image
        productImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

        // Add ImageView to the FrameLayout
        productFrame.addView(productImage);

        // Create a TextView for product name and price
        TextView productDetails = new TextView(this);
        productDetails.setText(String.format("%s\nPrice: %s", product.getName(), product.getPrice()));
        productDetails.setTextColor(getResources().getColor(R.color.black));
        productDetails.setTextSize(12);
        productDetails.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); // Align text to the bottom
        FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        productDetails.setLayoutParams(textParams);

        // Add TextView to the FrameLayout
        productFrame.addView(productDetails);

        // Add the product frame to the main content area
        mainContent.addView(productFrame);
    }

    // Helper function to convert base64 image string to Bitmap
    private Bitmap getProductImageBitmap(String base64Image) {
        byte[] decodedBytes = Base64.decode(base64Image, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
    }
    private void startActivity(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
    }

}
