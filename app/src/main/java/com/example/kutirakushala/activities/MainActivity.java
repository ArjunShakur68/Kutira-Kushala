package com.example.kutirakushala.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.kutirakushala.R;
import com.example.kutirakushala.fragments.DirectoryFragment;
import com.example.kutirakushala.fragments.MyBusinessFragment;
import com.example.kutirakushala.utils.FirebaseUtil;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Kutira-Kushala");
            getSupportActionBar().setSubtitle("Micro-Factory Showcase");
        }

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_directory) {
                loadFragment(new DirectoryFragment());
                return true;
            } else if (id == R.id.nav_my_business) {
                loadFragment(new MyBusinessFragment());
                return true;
            } else if (id == R.id.nav_logout) {
                FirebaseUtil.auth().signOut();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            loadFragment(new DirectoryFragment());
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
