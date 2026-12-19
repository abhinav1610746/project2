package com.medicare.hospital.doctor;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.UiHelper;

public class DoctorMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_shell);
        UiHelper.applyDemoBanner(findViewById(R.id.tvDemoBanner));

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.inflateMenu(R.menu.menu_doctor_nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_doc_dashboard) load(new DoctorDashboardFragment());
            else if (id == R.id.nav_doc_appointments) load(new DoctorAppointmentsFragment());
            else if (id == R.id.nav_doc_patients) load(new DoctorPatientsFragment());
            else if (id == R.id.nav_doc_schedule) load(new DoctorScheduleFragment());
            else if (id == R.id.nav_doc_profile) load(new DoctorProfileFragment());
            return true;
        });

        if (savedInstanceState == null) nav.setSelectedItemId(R.id.nav_doc_dashboard);
    }

    private void load(Fragment f) {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, f).commit();
    }
}
