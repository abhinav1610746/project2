package com.medicare.hospital.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Appointment;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class DoctorAppointmentsFragment extends Fragment {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty;
    private String filter = "All";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        ((TextView) v.findViewById(R.id.tvFragTitle)).setText("Appointments");
        v.findViewById(R.id.etSearch).setVisibility(View.GONE);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        ChipGroup cg = v.findViewById(R.id.chipGroupFilters);
        for (String f : new String[]{"All", "Pending", "Confirmed", "Completed"}) {
            Chip chip = new Chip(requireContext());
            chip.setText(f);
            chip.setCheckable(true);
            chip.setChecked(f.equals(filter));
            chip.setOnClickListener(x -> { filter = f; load(); });
            cg.addView(chip);
        }

        RecyclerView rv = v.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
        repo.getDataVersion().observe(getViewLifecycleOwner(), ver -> load());
    }

    private void load() {
        String docId = repo.getSession().getLinkedEntityId();
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Appointment a : repo.getAppointments()) {
            if (!docId.equals(a.getDoctorId())) continue;
            if (!"All".equals(filter) && !filter.equalsIgnoreCase(a.getStatus())) continue;

            GenericCardAdapter.RowItem item = new GenericCardAdapter.RowItem(
                    a.getPatientName(),
                    DateUtils.formatIsoToDisplay(a.getDate()) + " • " + a.getTimeSlot(),
                    a.getStatus(),
                    "Reason: " + a.getReason(),
                    "Fee: " + DateUtils.formatCurrency(a.getFee())
            );
            if (Constants.APPT_PENDING.equals(a.getStatus())) {
                item.withAction1("Reject", () -> {
                    repo.updateAppointmentStatus(a.getAppointmentId(), Constants.APPT_REJECTED);
                    Toast.makeText(requireContext(), "Appointment rejected", Toast.LENGTH_SHORT).show();
                }).withAction2("Accept", () -> {
                    repo.updateAppointmentStatus(a.getAppointmentId(), Constants.APPT_CONFIRMED);
                    Toast.makeText(requireContext(), "Appointment accepted!", Toast.LENGTH_SHORT).show();
                });
            } else if (Constants.APPT_CONFIRMED.equals(a.getStatus())) {
                item.withAction1("Write Rx", () -> {
                    Intent i = new Intent(requireContext(), CreatePrescriptionActivity.class);
                    i.putExtra(Constants.EXTRA_PATIENT_ID, a.getPatientId());
                    i.putExtra(Constants.EXTRA_APPOINTMENT_ID, a.getAppointmentId());
                    startActivity(i);
                }).withAction2("Mark Done", () -> repo.updateAppointmentStatus(a.getAppointmentId(), Constants.APPT_COMPLETED));
            }
            rows.add(item);
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
