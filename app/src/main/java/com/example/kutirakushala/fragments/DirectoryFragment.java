package com.example.kutirakushala.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kutirakushala.R;
import com.example.kutirakushala.adapters.BusinessAdapter;
import com.example.kutirakushala.models.Business;
import com.example.kutirakushala.utils.Constants;
import com.example.kutirakushala.utils.FirebaseUtil;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DirectoryFragment extends Fragment {

    private RecyclerView rvBusinesses;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private EditText etSearch;
    private Spinner spinnerCategoryFilter;

    private BusinessAdapter adapter;
    private final List<Business> allBusinesses = new ArrayList<>();
    private final List<Business> filteredBusinesses = new ArrayList<>();

    private String currentCategory = "All";
    private String currentSearch = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_directory, container, false);

        rvBusinesses = v.findViewById(R.id.rvBusinesses);
        progressBar = v.findViewById(R.id.progressBar);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        etSearch = v.findViewById(R.id.etSearch);
        spinnerCategoryFilter = v.findViewById(R.id.spinnerCategoryFilter);

        rvBusinesses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BusinessAdapter(getContext(), filteredBusinesses);
        rvBusinesses.setAdapter(adapter);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, Constants.CATEGORIES);
        spinnerCategoryFilter.setAdapter(catAdapter);
        spinnerCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                currentCategory = Constants.CATEGORIES[pos];
                applyFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                currentSearch = s.toString().toLowerCase(Locale.ROOT).trim();
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadBusinesses();
        return v;
    }

    private void loadBusinesses() {
        progressBar.setVisibility(View.VISIBLE);
        FirebaseUtil.businessesRef()
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null || value == null) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Could not load directory");
                        return;
                    }
                    allBusinesses.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        Business b = doc.toObject(Business.class);
                        b.setId(doc.getId());
                        allBusinesses.add(b);
                    }
                    applyFilter();
                });
    }

    private void applyFilter() {
        filteredBusinesses.clear();
        for (Business b : allBusinesses) {
            boolean catMatch = currentCategory.equals("All") ||
                    (b.getCategory() != null && b.getCategory().equalsIgnoreCase(currentCategory));
            boolean searchMatch = currentSearch.isEmpty()
                    || (b.getBusinessName() != null && b.getBusinessName().toLowerCase(Locale.ROOT).contains(currentSearch))
                    || (b.getSkillArea() != null && b.getSkillArea().toLowerCase(Locale.ROOT).contains(currentSearch))
                    || (b.getLocation() != null && b.getLocation().toLowerCase(Locale.ROOT).contains(currentSearch));
            if (catMatch && searchMatch) filteredBusinesses.add(b);
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(filteredBusinesses.isEmpty() ? View.VISIBLE : View.GONE);
        if (filteredBusinesses.isEmpty()) {
            tvEmpty.setText("No businesses found.\nBe the first to list your home business!");
        }
    }
}
