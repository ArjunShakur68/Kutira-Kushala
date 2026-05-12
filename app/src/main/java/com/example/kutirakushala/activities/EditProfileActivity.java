package com.example.kutirakushala.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.kutirakushala.R;
import com.example.kutirakushala.utils.FirebaseUtil;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etDailyCapacity, etCapacityUnit, etWeekCapacity, etDescription, etPhone;
    private Switch switchTakingOrders;
    private Button btnSave;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Capacity");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etDailyCapacity = findViewById(R.id.etDailyCapacity);
        etCapacityUnit = findViewById(R.id.etCapacityUnit);
        etWeekCapacity = findViewById(R.id.etWeekCapacity);
        etDescription = findViewById(R.id.etDescription);
        etPhone = findViewById(R.id.etPhone);
        switchTakingOrders = findViewById(R.id.switchTakingOrders);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        loadCurrent();

        btnSave.setOnClickListener(v -> save());
    }

    private void loadCurrent() {
        String uid = FirebaseUtil.currentUid();
        if (uid == null) { finish(); return; }
        FirebaseUtil.businessesRef().document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Long dc = doc.getLong("dailyCapacity");
                        Long wc = doc.getLong("currentWeekCapacity");
                        String unit = doc.getString("capacityUnit");
                        String desc = doc.getString("description");
                        String phone = doc.getString("phoneNumber");
                        Boolean taking = doc.getBoolean("takingOrders");
                        if (dc != null) etDailyCapacity.setText(String.valueOf(dc));
                        if (wc != null) etWeekCapacity.setText(String.valueOf(wc));
                        if (unit != null) etCapacityUnit.setText(unit);
                        if (desc != null) etDescription.setText(desc);
                        if (phone != null) etPhone.setText(phone);
                        if (taking != null) switchTakingOrders.setChecked(taking);
                    }
                });
    }

    private void save() {
        String dcStr = etDailyCapacity.getText().toString().trim();
        String wcStr = etWeekCapacity.getText().toString().trim();
        String unit = etCapacityUnit.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        boolean taking = switchTakingOrders.isChecked();

        if (TextUtils.isEmpty(dcStr) || TextUtils.isEmpty(wcStr)) {
            Toast.makeText(this, "Capacity values required", Toast.LENGTH_SHORT).show();
            return;
        }
        long dc, wc;
        try {
            dc = Long.parseLong(dcStr);
            wc = Long.parseLong(wcStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        Map<String, Object> updates = new HashMap<>();
        updates.put("dailyCapacity", dc);
        updates.put("currentWeekCapacity", wc);
        updates.put("capacityUnit", unit);
        updates.put("description", desc);
        updates.put("phoneNumber", phone);
        updates.put("takingOrders", taking);

        String uid = FirebaseUtil.currentUid();
        FirebaseUtil.businessesRef().document(uid).update(updates)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
