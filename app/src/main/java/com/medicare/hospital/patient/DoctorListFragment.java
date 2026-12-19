package com.medicare.hospital.patient;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.DoctorAdapter;
import com.medicare.hospital.models.Department;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class DoctorListFragment extends Fragment {
    private MediCareRepository repo;
    private DoctorAdapter adapter;
    private String selectedFilter = "All";
    private String query = "";
    private TextView tvEmpty;

    public static DoctorListFragment newInstance(String initialDept) {
        DoctorListFragment f = new DoctorListFragment();
        Bundle b = new Bundle();
        b.putString(Constants.EXTRA_DEPARTMENT_NAME, initialDept);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        if (getArguments() != null && getArguments().getString(Constants.EXTRA_DEPARTMENT_NAME) != null) {
            selectedFilter = getArguments().getString(Constants.EXTRA_DEPARTMENT_NAME);
        }

        tvEmpty = v.findViewById(R.id.tvEmpty);
        RecyclerView rv = v.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DoctorAdapter(new DoctorAdapter.Listener() {
            @Override public void onViewProfile(Doctor d) {
                Intent i = new Intent(requireContext(), DoctorDetailActivity.class);
                i.putExtra(Constants.EXTRA_DOCTOR_ID, d.getDoctorId());
                startActivity(i);
            }
            @Override public void onBook(Doctor d) {
                Intent i = new Intent(requireContext(), BookAppointmentActivity.class);
                i.putExtra(Constants.EXTRA_DOCTOR_ID, d.getDoctorId());
                startActivity(i);
            }
        });
        rv.setAdapter(adapter);

        ChipGroup cg = v.findViewById(R.id.chipGroupFilters);
        List<String> filters = new ArrayList<>();
        filters.add("All");
        filters.add("Available");
        filters.add("Fee ≤ ₹800");
        for (Department d : repo.getDepartments()) filters.add(d.getName());

        for (String f : filters) {
            Chip chip = new Chip(requireContext());
            chip.setText(f);
            chip.setCheckable(true);
            chip.setChecked(f.equalsIgnoreCase(selectedFilter));
            chip.setOnClickListener(x -> { selectedFilter = f; applyFilter(); });
            cg.addView(chip);
        }

        EditText etSearch = v.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase();
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        applyFilter();
        repo.getDataVersion().observe(getViewLifecycleOwner(), ver -> applyFilter());
    }

    private void applyFilter() {
        List<Doctor> out = new ArrayList<>();
        for (Doctor d : repo.getDoctors()) {
            if (!d.isActive()) continue;
            if ("Available".equals(selectedFilter) && !d.isAvailable()) continue;
            else if ("Fee ≤ ₹800".equals(selectedFilter) && d.getConsultationFee() > 800) continue;
            else if (!"All".equals(selectedFilter) && !"Available".equals(selectedFilter) && !"Fee ≤ ₹800".equals(selectedFilter)) {
                if (!selectedFilter.equalsIgnoreCase(d.getDepartmentName())) continue;
            }
            if (!query.isEmpty()) {
                String hay = (d.getFullName() + " " + d.getSpecialization() + " " + d.getDepartmentName()).toLowerCase();
                if (!hay.contains(query)) continue;
            }
            out.add(d);
        }
        adapter.submitList(out);
        tvEmpty.setVisibility(out.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
