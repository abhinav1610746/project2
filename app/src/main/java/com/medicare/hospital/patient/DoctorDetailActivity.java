package com.medicare.hospital.patient;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.medicare.hospital.R;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.UiHelper;

public class DoctorDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_detail);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String doctorId = getIntent().getStringExtra(Constants.EXTRA_DOCTOR_ID);
        Doctor d = MediCareRepository.getInstance(this).getDoctorById(doctorId);
        if (d == null) { finish(); return; }

        AvatarHelper.loadAvatar(this, findViewById(R.id.ivAvatar), d.getPhotoUrl(), d.getFullName());
        ((TextView) findViewById(R.id.tvName)).setText(d.getFullName());
        ((TextView) findViewById(R.id.tvSpec)).setText(d.getSpecialization() + " • " + d.getDepartmentName());
        ((TextView) findViewById(R.id.tvQual)).setText(d.getQualification());
        ((TextView) findViewById(R.id.tvExp)).setText(d.getExperienceYears() + " yrs");
        ((TextView) findViewById(R.id.tvRating)).setText("★ " + d.getRating());
        ((TextView) findViewById(R.id.tvFee)).setText(DateUtils.formatCurrency(d.getConsultationFee()));
        ((TextView) findViewById(R.id.tvBio)).setText(d.getBio());
        ((TextView) findViewById(R.id.tvHours)).setText("Hours: " + d.getWorkingDays() + "  •  " + d.getWorkingHours());
        ((TextView) findViewById(R.id.tvRoom)).setText("Consultation Room: " + d.getRoomNumber() + "  •  " + d.getReviewCount() + " patient reviews");

        TextView badge = findViewById(R.id.tvStatus);
        UiHelper.styleStatusBadge(badge, d.isAvailable() ? "available" : "occupied");
        badge.setText(d.isAvailable() ? "Available for Booking" : "Currently Busy");

        ChipGroup cg = findViewById(R.id.chipSlots);
        for (String slot : d.getAvailableSlots()) {
            Chip chip = new Chip(this);
            chip.setText(slot);
            cg.addView(chip);
        }

        findViewById(R.id.btnBookNow).setOnClickListener(v -> {
            Intent i = new Intent(this, BookAppointmentActivity.class);
            i.putExtra(Constants.EXTRA_DOCTOR_ID, d.getDoctorId());
            startActivity(i);
        });
    }
}
