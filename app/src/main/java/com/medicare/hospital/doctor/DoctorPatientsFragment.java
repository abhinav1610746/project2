package com.medicare.hospital.doctor;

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

import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class DoctorPatientsFragment extends Fragment {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty;
    private String query = "";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        ((TextView) v.findViewById(R.id.tvFragTitle)).setText("Patients");
        v.findViewById(R.id.chipGroupFilters).setVisibility(View.GONE);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        EditText et = v.findViewById(R.id.etSearch);
        et.setHint("Search patient name, ID, or blood group…");
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase(); load();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        RecyclerView rv = v.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Patient p : repo.getPatients()) {
            String hay = (p.getFullName() + " " + p.getPatientId() + " " + p.getBloodGroup()).toLowerCase();
            if (!query.isEmpty() && !hay.contains(query)) continue;
            rows.add(new GenericCardAdapter.RowItem(
                    p.getFullName(),
                    p.getAge() + " yrs • " + p.getGender() + " • Blood " + p.getBloodGroup(),
                    p.isAdmitted() ? "occupied" : "active",
                    "Allergies: " + p.getAllergies() + "  |  Conditions: " + p.getChronicConditions(),
                    p.isAdmitted() ? "Admitted: " + p.getCurrentWardName() : "Outpatient • " + p.getPhone()
            ).withAction1("History", () -> {
                Intent i = new Intent(requireContext(), DoctorPatientDetailActivity.class);
                i.putExtra(Constants.EXTRA_PATIENT_ID, p.getPatientId());
                startActivity(i);
            }).withAction2("Write Rx", () -> {
                Intent i = new Intent(requireContext(), CreatePrescriptionActivity.class);
                i.putExtra(Constants.EXTRA_PATIENT_ID, p.getPatientId());
                startActivity(i);
            }));
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
