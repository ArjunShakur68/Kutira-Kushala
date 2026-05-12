package com.example.kutirakushala.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kutirakushala.R;
import com.example.kutirakushala.adapters.ProductAdapter;
import com.example.kutirakushala.models.Business;
import com.example.kutirakushala.models.Product;
import com.example.kutirakushala.utils.Constants;
import com.example.kutirakushala.utils.FirebaseUtil;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class BusinessDetailActivity extends AppCompatActivity {

    private TextView tvBusinessName, tvOwnerName, tvSkill, tvLocation, tvDescription,
            tvDailyCapacity, tvCapacityMeter, tvStatus, tvCategory;
    private ImageView ivTeamPhoto;
    private Button btnCall;
    private RecyclerView rvProducts;
    private ProductAdapter productAdapter;
    private final List<Product> productList = new ArrayList<>();
    private String businessId;
    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_business_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Business Details");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        businessId = getIntent().getStringExtra(Constants.EXTRA_BUSINESS_ID);
        if (businessId == null) {
            Toast.makeText(this, "Invalid business", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvBusinessName = findViewById(R.id.tvBusinessName);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvSkill = findViewById(R.id.tvSkill);
        tvLocation = findViewById(R.id.tvLocation);
        tvDescription = findViewById(R.id.tvDescription);
        tvDailyCapacity = findViewById(R.id.tvDailyCapacity);
        tvCapacityMeter = findViewById(R.id.tvCapacityMeter);
        tvStatus = findViewById(R.id.tvStatus);
        tvCategory = findViewById(R.id.tvCategory);
        ivTeamPhoto = findViewById(R.id.ivTeamPhoto);
        btnCall = findViewById(R.id.btnCall);
        rvProducts = findViewById(R.id.rvProducts);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductAdapter(this, productList, false, null);
        rvProducts.setAdapter(productAdapter);

        loadBusiness();
        loadProducts();

        btnCall.setOnClickListener(v -> initiateCall());
    }

    private void loadBusiness() {
        FirebaseUtil.businessesRef().document(businessId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Business b = doc.toObject(Business.class);
                        if (b != null) {
                            b.setId(doc.getId());
                            populateUi(b);
                        }
                    } else {
                        Toast.makeText(this, "Business not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void populateUi(Business b) {
        tvBusinessName.setText(b.getBusinessName());
        tvOwnerName.setText("Run by: " + b.getOwnerName());
        tvSkill.setText(b.getSkillArea());
        tvLocation.setText("📍 " + b.getLocation());
        tvDescription.setText(b.getDescription());
        tvCategory.setText(b.getCategory());
        tvDailyCapacity.setText("Daily Capacity: " + b.getDailyCapacity() + " " +
                (b.getCapacityUnit() == null ? "" : b.getCapacityUnit()));
        tvCapacityMeter.setText("Ready to take orders for " + b.getCurrentWeekCapacity() + " units this week");
        if (b.isTakingOrders()) {
            tvStatus.setText("● ACCEPTING ORDERS");
            tvStatus.setTextColor(getResources().getColor(R.color.green_700));
        } else {
            tvStatus.setText("● NOT TAKING ORDERS");
            tvStatus.setTextColor(getResources().getColor(R.color.red_700));
        }
        phoneNumber = b.getPhoneNumber();
        if (b.getTeamPhotoUrl() != null && !b.getTeamPhotoUrl().isEmpty()) {
            Glide.with(this).load(b.getTeamPhotoUrl())
                    .placeholder(R.drawable.ic_business_placeholder)
                    .into(ivTeamPhoto);
        } else {
            ivTeamPhoto.setImageResource(R.drawable.ic_business_placeholder);
        }
    }

    private void loadProducts() {
        FirebaseUtil.productsRef()
                .whereEqualTo("businessId", businessId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    productList.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        Product p = doc.toObject(Product.class);
                        p.setId(doc.getId());
                        productList.add(p);
                    }
                    productAdapter.notifyDataSetChanged();
                });
    }

    private void initiateCall() {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, 1001);
            return;
        }
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(callIntent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            initiateCall();
        } else {
            // Fallback to dialer
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(dialIntent);
        }
    }
}
