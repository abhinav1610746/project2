package com.medicare.hospital.doctor;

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
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.ThemeManager;
import com.medicare.hospital.utils.UiHelper;

public class DoctorProfileFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        MediCareRepository repo = MediCareRepository.getInstance(requireContext());
        User u = repo.getSession().getCurrentUser();
        Doctor d = repo.getDoctorById(repo.getSession().getLinkedEntityId());

        String name = d != null ? d.getFullName() : (u != null ? u.getFullName() : "Doctor");
        AvatarHelper.loadAvatar(requireContext(), v.findViewById(R.id.ivAvatar), "", name);
        ((TextView) v.findViewById(R.id.tvName)).setText(name);
        ((TextView) v.findViewById(R.id.tvEmail)).setText(u != null ? u.getEmail() : "");
        UiHelper.styleStatusBadge(v.findViewById(R.id.tvRoleBadge), "DOCTOR");

        LinearLayout c = v.findViewById(R.id.detailsContainer);
        if (d != null) {
            addRow(c, "Department", d.getDepartmentName());
            addRow(c, "Specialization", d.getSpecialization());
            addRow(c, "Qualification", d.getQualification());
            addRow(c, "Experience", d.getExperienceYears() + " years");
            addRow(c, "Fee", DateUtils.formatCurrency(d.getConsultationFee()));
            addRow(c, "Room", d.getRoomNumber());
        }

        v.findViewById(R.id.rowEditProfile).setVisibility(View.GONE);
        v.findViewById(R.id.rowBilling).setVisibility(View.GONE);

        MaterialSwitch sw = v.findViewById(R.id.switchDarkMode);
        sw.setChecked(ThemeManager.isDarkMode(requireContext()));
        sw.setOnCheckedChangeListener((b, ch) -> ThemeManager.setDarkMode(requireContext(), ch));
        v.findViewById(R.id.rowEmailVerify).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), EmailVerificationActivity.class)));
        v.findViewById(R.id.btnLogout).setOnClickListener(x -> {
            repo.logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void addRow(LinearLayout parent, String k, String val) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setPadding(0, UiHelper.dp(requireContext(), 7), 0, UiHelper.dp(requireContext(), 7));
        TextView tk = new TextView(requireContext());
        tk.setText(k); tk.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        tk.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.42f));
        TextView tv = new TextView(requireContext());
        tv.setText(val); tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.58f));
        row.addView(tk); row.addView(tv); parent.addView(row);
    }
}
