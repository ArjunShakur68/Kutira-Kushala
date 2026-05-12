package com.example.kutirakushala.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kutirakushala.R;
import com.example.kutirakushala.activities.AddProductActivity;
import com.example.kutirakushala.activities.EditProfileActivity;
import com.example.kutirakushala.activities.RegisterBusinessActivity;
import com.example.kutirakushala.adapters.ProductAdapter;
import com.example.kutirakushala.models.Business;
import com.example.kutirakushala.models.Product;
import com.example.kutirakushala.utils.FirebaseUtil;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyBusinessFragment extends Fragment {

    private TextView tvBusinessName, tvOwnerName, tvSkill, tvLocation, tvCapacityMeter, tvStatus;
    private ImageView ivTeamPhoto;
    private Button btnEditProfile, btnAddProduct, btnToggleOrders;
    private RecyclerView rvMyProducts;
    private LinearLayout layoutNoBusiness, layoutHasBusiness;
    private Button btnCreateBusiness;

    private ProductAdapter productAdapter;
    private final List<Product> productList = new ArrayList<>();
    private boolean takingOrders = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_my_business, container, false);

        tvBusinessName = v.findViewById(R.id.tvBusinessName);
        tvOwnerName = v.findViewById(R.id.tvOwnerName);
        tvSkill = v.findViewById(R.id.tvSkill);
        tvLocation = v.findViewById(R.id.tvLocation);
        tvCapacityMeter = v.findViewById(R.id.tvCapacityMeter);
        tvStatus = v.findViewById(R.id.tvStatus);
        ivTeamPhoto = v.findViewById(R.id.ivTeamPhoto);
        btnEditProfile = v.findViewById(R.id.btnEditProfile);
        btnAddProduct = v.findViewById(R.id.btnAddProduct);
        btnToggleOrders = v.findViewById(R.id.btnToggleOrders);
        rvMyProducts = v.findViewById(R.id.rvMyProducts);
        layoutNoBusiness = v.findViewById(R.id.layoutNoBusiness);
        layoutHasBusiness = v.findViewById(R.id.layoutHasBusiness);
        btnCreateBusiness = v.findViewById(R.id.btnCreateBusiness);

        rvMyProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        productAdapter = new ProductAdapter(getContext(), productList, true, this::deleteProduct);
        rvMyProducts.setAdapter(productAdapter);

        btnEditProfile.setOnClickListener(view ->
                startActivity(new Intent(getContext(), EditProfileActivity.class)));
        btnAddProduct.setOnClickListener(view ->
                startActivity(new Intent(getContext(), AddProductActivity.class)));
        btnCreateBusiness.setOnClickListener(view ->
                startActivity(new Intent(getContext(), RegisterBusinessActivity.class)));
        btnToggleOrders.setOnClickListener(view -> toggleOrders());

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMyBusiness();
    }

    private void loadMyBusiness() {
        String uid = FirebaseUtil.currentUid();
        if (uid == null) return;
        FirebaseUtil.businessesRef().document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Business b = doc.toObject(Business.class);
                        if (b != null) {
                            b.setId(doc.getId());
                            populateUi(b);
                            loadMyProducts(uid);
                            layoutHasBusiness.setVisibility(View.VISIBLE);
                            layoutNoBusiness.setVisibility(View.GONE);
                        }
                    } else {
                        layoutHasBusiness.setVisibility(View.GONE);
                        layoutNoBusiness.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void populateUi(Business b) {
        tvBusinessName.setText(b.getBusinessName());
        tvOwnerName.setText("Run by: " + b.getOwnerName());
        tvSkill.setText(b.getSkillArea());
        tvLocation.setText("📍 " + b.getLocation());
        tvCapacityMeter.setText("Ready for " + b.getCurrentWeekCapacity() + " units this week");
        takingOrders = b.isTakingOrders();
        updateStatusUi();
        if (b.getTeamPhotoUrl() != null && !b.getTeamPhotoUrl().isEmpty()) {
            Glide.with(this).load(b.getTeamPhotoUrl())
                    .placeholder(R.drawable.ic_business_placeholder)
                    .into(ivTeamPhoto);
        }
    }

    private void updateStatusUi() {
        if (takingOrders) {
            tvStatus.setText("● ACCEPTING ORDERS");
            tvStatus.setTextColor(getResources().getColor(R.color.green_700));
            btnToggleOrders.setText("Pause Orders");
        } else {
            tvStatus.setText("● PAUSED");
            tvStatus.setTextColor(getResources().getColor(R.color.red_700));
            btnToggleOrders.setText("Resume Orders");
        }
    }

    private void toggleOrders() {
        String uid = FirebaseUtil.currentUid();
        if (uid == null) return;
        boolean newState = !takingOrders;
        Map<String, Object> updates = new HashMap<>();
        updates.put("takingOrders", newState);
        FirebaseUtil.businessesRef().document(uid).update(updates)
                .addOnSuccessListener(unused -> {
                    takingOrders = newState;
                    updateStatusUi();
                    Toast.makeText(getContext(),
                            newState ? "Now accepting orders" : "Orders paused",
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void loadMyProducts(String uid) {
        FirebaseUtil.productsRef()
                .whereEqualTo("businessId", uid)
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

    private void deleteProduct(Product p) {
        FirebaseUtil.productsRef().document(p.getId()).delete()
                .addOnSuccessListener(unused ->
                        Toast.makeText(getContext(), "Product removed", Toast.LENGTH_SHORT).show());
    }
}
