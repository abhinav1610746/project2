package com.medicare.hospital.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.medicare.hospital.R;
import com.medicare.hospital.authentication.EmailVerificationActivity;
import com.medicare.hospital.authentication.LoginActivity;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.ThemeManager;
import com.medicare.hospital.utils.UiHelper;

public class PatientProfileFragment extends Fragment {
    private MediCareRepository repo;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        bind(v);
        repo.getDataVersion().observe(getViewLifecycleOwner(), ver -> bind(v));

        MaterialSwitch swDark = v.findViewById(R.id.switchDarkMode);
        swDark.setChecked(ThemeManager.isDarkMode(requireContext()));
        swDark.setOnCheckedChangeListener((buttonView, checked) -> ThemeManager.setDarkMode(requireContext(), checked));

        v.findViewById(R.id.rowEditProfile).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        v.findViewById(R.id.rowBilling).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), BillingActivity.class)));
        v.findViewById(R.id.rowEmailVerify).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), EmailVerificationActivity.class)));
        v.findViewById(R.id.btnLogout).setOnClickListener(x -> {
            repo.logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void bind(View v) {
        User u = repo.getSession().getCurrentUser();
        Patient p = repo.getPatientById(repo.getSession().getLinkedEntityId());
        String name = p != null ? p.getFullName() : (u != null ? u.getFullName() : "Patient");
        String email = p != null ? p.getEmail() : (u != null ? u.getEmail() : "");
        AvatarHelper.loadAvatar(requireContext(), v.findViewById(R.id.ivAvatar), u != null ? u.getPhotoUrl() : "", name);
        ((TextView) v.findViewById(R.id.tvName)).setText(name);
        ((TextView) v.findViewById(R.id.tvEmail)).setText(email);
        UiHelper.styleStatusBadge(v.findViewById(R.id.tvRoleBadge), "PATIENT");

        LinearLayout container = v.findViewById(R.id.detailsContainer);
        container.removeAllViews();
        if (p != null) {
            addRow(container, "Patient ID", p.getPatientId());
            addRow(container, "Age / Gender", p.getAge() + " yrs • " + p.getGender());
            addRow(container, "Blood Group", p.getBloodGroup());
            addRow(container, "Phone", p.getPhone());
            addRow(container, "Address", p.getAddress());
            addRow(container, "Emergency Contact", p.getEmergencyContact());
            addRow(container, "Allergies", p.getAllergies());
        }
    }

    private void addRow(LinearLayout parent, String label, String val) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, UiHelper.dp(requireContext(), 7), 0, UiHelper.dp(requireContext(), 7));
        TextView k = new TextView(requireContext());
        k.setText(label);
        k.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        k.setTextSize(13f);
        k.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.42f));
        TextView tv = new TextView(requireContext());
        tv.setText(val == null || val.isEmpty() ? "-" : val);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        tv.setTextSize(13.5f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.58f));
        row.addView(k); row.addView(tv);
        parent.addView(row);
    }
}
