package com.medicare.hospital.patient;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.UiHelper;

public class PatientMainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_shell);
        UiHelper.applyDemoBanner(findViewById(R.id.tvDemoBanner));

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.inflateMenu(R.menu.menu_patient_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) loadFragment(new PatientHomeFragment());
            else if (id == R.id.nav_doctors) loadFragment(new DoctorListFragment());
            else if (id == R.id.nav_appointments) loadFragment(new PatientAppointmentsFragment());
            else if (id == R.id.nav_records) loadFragment(new PatientRecordsFragment());
            else if (id == R.id.nav_profile) loadFragment(new PatientProfileFragment());
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void navigateToTab(int menuItemId) {
        bottomNav.setSelectedItemId(menuItemId);
    }

    public void openDoctorsWithFilter(String deptName) {
        DoctorListFragment f = DoctorListFragment.newInstance(deptName);
        bottomNav.getMenu().findItem(R.id.nav_doctors).setChecked(true);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, f)
                .commit();
    }

    private void loadFragment(Fragment f) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, f)
                .commit();
    }
}
