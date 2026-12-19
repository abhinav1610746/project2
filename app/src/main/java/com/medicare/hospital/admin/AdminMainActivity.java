package com.medicare.hospital.admin;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.UiHelper;

public class AdminMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_shell);
        UiHelper.applyDemoBanner(findViewById(R.id.tvDemoBanner));

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.inflateMenu(R.menu.menu_admin_nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_dashboard) load(new AdminDashboardFragment());
            else if (id == R.id.nav_admin_manage) load(new AdminManageFragment());
            else if (id == R.id.nav_admin_analytics) load(new AdminAnalyticsFragment());
            else if (id == R.id.nav_admin_profile) load(new AdminProfileFragment());
            return true;
        });

        if (savedInstanceState == null) nav.setSelectedItemId(R.id.nav_admin_dashboard);
    }

    private void load(Fragment f) {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, f).commit();
    }
}
