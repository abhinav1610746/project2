package com.medicare.hospital.patient;

import android.app.AlertDialog;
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
import com.medicare.hospital.activities.QrAppointmentActivity;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Appointment;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class PatientAppointmentsFragment extends Fragment {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty;
    private String filter = "Upcoming";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        ((TextView) v.findViewById(R.id.tvFragTitle)).setText("My Appointments");
        v.findViewById(R.id.etSearch).setVisibility(View.GONE);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        ChipGroup cg = v.findViewById(R.id.chipGroupFilters);
        for (String f : new String[]{"Upcoming", "Completed", "Cancelled", "All"}) {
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
        String patId = repo.getSession().getLinkedEntityId();
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Appointment a : repo.getAppointments()) {
            if (!patId.equals(a.getPatientId())) continue;
            boolean isUp = Constants.APPT_PENDING.equals(a.getStatus()) || Constants.APPT_CONFIRMED.equals(a.getStatus());
            if ("Upcoming".equals(filter) && !isUp) continue;
            if ("Completed".equals(filter) && !Constants.APPT_COMPLETED.equals(a.getStatus())) continue;
            if ("Cancelled".equals(filter) && !Constants.APPT_CANCELLED.equals(a.getStatus()) && !Constants.APPT_REJECTED.equals(a.getStatus())) continue;

            GenericCardAdapter.RowItem row = new GenericCardAdapter.RowItem(
                    a.getDoctorName(),
                    a.getDepartmentName() + "  •  " + DateUtils.formatCurrency(a.getFee()),
                    a.getStatus(),
                    DateUtils.formatIsoToDisplay(a.getDate()) + " at " + a.getTimeSlot(),
                    "Reason: " + (a.getReason() == null ? "-" : a.getReason())
            );
            row.withAction1("QR Pass", () -> {
                Intent i = new Intent(requireContext(), QrAppointmentActivity.class);
                i.putExtra(Constants.EXTRA_APPOINTMENT_ID, a.getAppointmentId());
                startActivity(i);
            });
            if (isUp) {
                row.withAction2("Cancel", () -> new AlertDialog.Builder(requireContext())
                        .setTitle("Cancel Appointment")
                        .setMessage("Cancel visit with " + a.getDoctorName() + " on " + a.getDate() + "?")
                        .setPositiveButton("Cancel Visit", (d, w) -> {
                            repo.updateAppointmentStatus(a.getAppointmentId(), Constants.APPT_CANCELLED);
                            Toast.makeText(requireContext(), "Appointment cancelled", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Keep", null)
                        .show());
            } else {
                row.withAction2("Rebook", () -> {
                    Intent i = new Intent(requireContext(), BookAppointmentActivity.class);
                    i.putExtra(Constants.EXTRA_DOCTOR_ID, a.getDoctorId());
                    startActivity(i);
                });
            }
            rows.add(row);
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
