package com.medicare.hospital.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.medicare.hospital.MediCareApp;
import com.medicare.hospital.R;
import com.medicare.hospital.authentication.EmailVerificationActivity;
import com.medicare.hospital.authentication.LoginActivity;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.ThemeManager;
import com.medicare.hospital.utils.UiHelper;

public class AdminProfileFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        MediCareRepository repo = MediCareRepository.getInstance(requireContext());
        User u = repo.getSession().getCurrentUser();
        String name = u != null ? u.getFullName() : "Administrator";
        AvatarHelper.loadAvatar(requireContext(), v.findViewById(R.id.ivAvatar), "", name);
        ((TextView) v.findViewById(R.id.tvName)).setText(name);
        ((TextView) v.findViewById(R.id.tvEmail)).setText(u != null ? u.getEmail() : "");
        UiHelper.styleStatusBadge(v.findViewById(R.id.tvRoleBadge), "ADMIN");

        LinearLayout c = v.findViewById(R.id.detailsContainer);
        addRow(c, "Backend Mode", MediCareApp.isFirebaseActive() ? "Live Cloud Firestore" : "Offline Demo Sandbox");
        addRow(c, "Hospital", getString(R.string.hospital_name));
        addRow(c, "Audit Events", String.valueOf(repo.getAuditLogs().size()));

        v.findViewById(R.id.rowEditProfile).setVisibility(View.GONE);
        ((TextView) v.findViewById(R.id.tvSecondaryAction)).setText("Reset Demo Sample Data");
        v.findViewById(R.id.rowBilling).setOnClickListener(x -> new AlertDialog.Builder(requireContext())
                .setTitle("Reset Demo Data")
                .setMessage("Restore all 20 fictional collections to their clean initial state?")
                .setPositiveButton("Reset", (d, w) -> {
                    repo.resetDemoData();
                    Toast.makeText(requireContext(), "Demo data restored!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show());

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
