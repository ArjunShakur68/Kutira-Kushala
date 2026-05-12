package com.example.kutirakushala.activities;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.kutirakushala.R;
import com.example.kutirakushala.models.Product;
import com.example.kutirakushala.utils.FirebaseUtil;

import java.util.UUID;

public class AddProductActivity extends AppCompatActivity {

    private EditText etName, etDescription, etPrice, etUnit, etMinOrder;
    private Button btnPickImage, btnSave;
    private ImageView ivProduct;
    private ProgressBar progressBar;
    private Uri pickedImageUri;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    pickedImageUri = uri;
                    Glide.with(this).load(uri).into(ivProduct);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Product");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.etProductName);
        etDescription = findViewById(R.id.etProductDescription);
        etPrice = findViewById(R.id.etPrice);
        etUnit = findViewById(R.id.etUnit);
        etMinOrder = findViewById(R.id.etMinOrder);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnSave = findViewById(R.id.btnSaveProduct);
        ivProduct = findViewById(R.id.ivProduct);
        progressBar = findViewById(R.id.progressBar);

        btnPickImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();
        String minStr = etMinOrder.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Name and price are required", Toast.LENGTH_SHORT).show();
            return;
        }
        double price;
        long minOrder = 1;
        try {
            price = Double.parseDouble(priceStr);
            if (!TextUtils.isEmpty(minStr)) minOrder = Long.parseLong(minStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for price/min order", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        if (pickedImageUri != null) {
            String path = "product_images/" + UUID.randomUUID() + ".jpg";
            final double finalPrice = price;
            final long finalMinOrder = minOrder;
            FirebaseUtil.storageRef().child(path).putFile(pickedImageUri)
                    .continueWithTask(task -> FirebaseUtil.storageRef().child(path).getDownloadUrl())
                    .addOnSuccessListener(uri -> persist(name, desc, finalPrice, unit, finalMinOrder, uri.toString()))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Image upload failed, saving without image", Toast.LENGTH_SHORT).show();
                        persist(name, desc, finalPrice, unit, finalMinOrder, "");
                    });
        } else {
            persist(name, desc, price, unit, minOrder, "");
        }
    }

    private void persist(String name, String desc, double price, String unit, long minOrder, String imageUrl) {
        String uid = FirebaseUtil.currentUid();
        if (uid == null) {
            Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show();
            return;
        }
        Product p = new Product(uid, name, desc, price, unit, minOrder, imageUrl);
        FirebaseUtil.productsRef().add(p.toMap())
                .addOnSuccessListener(ref -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Product added!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
