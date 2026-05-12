package com.example.kutirakushala.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.kutirakushala.R;
import com.example.kutirakushala.models.Business;
import com.example.kutirakushala.utils.Constants;
import com.example.kutirakushala.utils.FirebaseUtil;
import com.google.firebase.firestore.DocumentReference;

import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;

public class RegisterBusinessActivity extends AppCompatActivity {

    private EditText etBusinessName, etOwnerName, etSkill, etLocation, etDescription,
            etPhone, etDailyCapacity, etCapacityUnit;
    private Spinner spinnerCategory;
    private Button btnPickPhoto, btnSubmit;
    private ProgressBar progressBar;
    private CircleImageView ivTeamPhoto;
    private Uri pickedImageUri = null;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    pickedImageUri = uri;
                    Glide.with(this).load(uri).into(ivTeamPhoto);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_business);

        etBusinessName = findViewById(R.id.etBusinessName);
        etOwnerName = findViewById(R.id.etOwnerName);
        etSkill = findViewById(R.id.etSkill);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        etPhone = findViewById(R.id.etPhone);
        etDailyCapacity = findViewById(R.id.etDailyCapacity);
        etCapacityUnit = findViewById(R.id.etCapacityUnit);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnPickPhoto = findViewById(R.id.btnPickPhoto);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);
        ivTeamPhoto = findViewById(R.id.ivTeamPhoto);

        // Populate category spinner (skip "All")
        String[] cats = new String[Constants.CATEGORIES.length - 1];
        System.arraycopy(Constants.CATEGORIES, 1, cats, 0, cats.length);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cats);
        spinnerCategory.setAdapter(adapter);

        btnPickPhoto.setOnClickListener(v -> imagePicker.launch("image/*"));
        btnSubmit.setOnClickListener(v -> submit());
    }

    private void submit() {
        String name = etBusinessName.getText().toString().trim();
        String owner = etOwnerName.getText().toString().trim();
        String skill = etSkill.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String capStr = etDailyCapacity.getText().toString().trim();
        String unit = etCapacityUnit.getText().toString().trim();
        String category = (String) spinnerCategory.getSelectedItem();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(owner) || TextUtils.isEmpty(skill) ||
                TextUtils.isEmpty(location) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(capStr)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        long dailyCap;
        try { dailyCap = Long.parseLong(capStr); }
        catch (NumberFormatException e) {
            Toast.makeText(this, "Daily capacity must be a number", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        if (pickedImageUri != null) {
            String path = "team_photos/" + UUID.randomUUID() + ".jpg";
            FirebaseUtil.storageRef().child(path).putFile(pickedImageUri)
                    .continueWithTask(task -> FirebaseUtil.storageRef().child(path).getDownloadUrl())
                    .addOnSuccessListener(uri -> saveBusiness(name, owner, skill, category, location,
                            desc, phone, uri.toString(), dailyCap, unit))
                    .addOnFailureListener(e -> {
                        // If storage upload fails (e.g. rules), still save business with empty photo
                        Toast.makeText(this, "Photo upload failed, saving without photo", Toast.LENGTH_SHORT).show();
                        saveBusiness(name, owner, skill, category, location, desc, phone, "", dailyCap, unit);
                    });
        } else {
            saveBusiness(name, owner, skill, category, location, desc, phone, "", dailyCap, unit);
        }
    }

    private void saveBusiness(String name, String owner, String skill, String category, String location,
                              String desc, String phone, String photoUrl, long dailyCap, String unit) {
        String uid = FirebaseUtil.currentUid();
        if (uid == null) {
            Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show();
            return;
        }
        Business b = new Business(uid, name, owner, skill, category, location, desc, phone,
                photoUrl, dailyCap, unit, dailyCap, true);

        DocumentReference docRef = FirebaseUtil.businessesRef().document(uid);
        docRef.set(b.toMap())
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Business profile created!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSubmit.setEnabled(true);
                    Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
