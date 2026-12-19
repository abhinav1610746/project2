package com.medicare.hospital.doctor;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.repositories.MediCareRepository;

import java.util.List;

public class DoctorScheduleFragment extends Fragment {
    private MediCareRepository repo;
    private Doctor doc;
    private ChipGroup chipSlots;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_doctor_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        doc = repo.getDoctorById(repo.getSession().getLinkedEntityId());
        if (doc == null && !repo.getDoctors().isEmpty()) doc = repo.getDoctors().get(0);
        if (doc == null) return;

        MaterialSwitch sw = v.findViewById(R.id.switchAvailable);
        TextInputEditText etDays = v.findViewById(R.id.etWorkingDays);
        TextInputEditText etHours = v.findViewById(R.id.etWorkingHours);
        chipSlots = v.findViewById(R.id.chipSlots);

        sw.setChecked(doc.isAvailable());
        etDays.setText(doc.getWorkingDays());
        etHours.setText(doc.getWorkingHours());
        renderSlots();

        sw.setOnCheckedChangeListener((b, checked) -> {
            doc.setAvailable(checked);
            repo.saveDoctor(doc);
            Toast.makeText(requireContext(), checked ? "Marked Available" : "Marked Busy / On Leave", Toast.LENGTH_SHORT).show();
        });

        v.findViewById(R.id.btnSaveHours).setOnClickListener(x -> {
            doc.setWorkingDays(String.valueOf(etDays.getText()).trim());
            doc.setWorkingHours(String.valueOf(etHours.getText()).trim());
            repo.saveDoctor(doc);
            Toast.makeText(requireContext(), "Schedule updated!", Toast.LENGTH_SHORT).show();
        });

        v.findViewById(R.id.btnAddSlot).setOnClickListener(x -> {
            EditText input = new EditText(requireContext());
            input.setHint("e.g. 06:00 PM");
            new AlertDialog.Builder(requireContext())
                    .setTitle("Add Consultation Slot")
                    .setView(input)
                    .setPositiveButton("Add", (d, w) -> {
                        String s = input.getText().toString().trim();
                        if (!s.isEmpty()) {
                            List<String> slots = doc.getAvailableSlots();
                            if (!slots.contains(s)) slots.add(s);
                            doc.setAvailableSlots(slots);
                            repo.saveDoctor(doc);
                            renderSlots();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void renderSlots() {
        chipSlots.removeAllViews();
        for (String slot : doc.getAvailableSlots()) {
            Chip chip = new Chip(requireContext());
            chip.setText(slot);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> {
                List<String> list = doc.getAvailableSlots();
                list.remove(slot);
                doc.setAvailableSlots(list);
                repo.saveDoctor(doc);
                renderSlots();
            });
            chipSlots.addView(chip);
        }
    }
}
