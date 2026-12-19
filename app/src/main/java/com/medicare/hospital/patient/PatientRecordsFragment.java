package com.medicare.hospital.patient;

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

import com.google.android.material.tabs.TabLayout;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.LabReport;
import com.medicare.hospital.models.MedicalRecord;
import com.medicare.hospital.models.Prescription;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.PdfGenerator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PatientRecordsFragment extends Fragment {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty;
    private int tabIndex = 0;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        ((TextView) v.findViewById(R.id.tvFragTitle)).setText("Medical Records");
        v.findViewById(R.id.etSearch).setVisibility(View.GONE);
        v.findViewById(R.id.chipGroupFilters).setVisibility(View.GONE);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        TabLayout tabs = v.findViewById(R.id.tabLayout);
        tabs.setVisibility(View.VISIBLE);
        tabs.addTab(tabs.newTab().setText("Prescriptions"));
        tabs.addTab(tabs.newTab().setText("Lab Reports"));
        tabs.addTab(tabs.newTab().setText("History"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { tabIndex = tab.getPosition(); load(); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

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
        if (tabIndex == 0) {
            for (Prescription rx : repo.getPrescriptions()) {
                if (!patId.equals(rx.getPatientId())) continue;
                rows.add(new GenericCardAdapter.RowItem(
                        rx.getDiagnosis(),
                        rx.getDoctorName() + " • " + rx.getMedicines().size() + " medicine(s)",
                        "completed",
                        rx.getInstructions(),
                        "Date: " + DateUtils.formatIsoToDisplay(rx.getCreatedDate()) + "  |  Follow-up: " + DateUtils.formatIsoToDisplay(rx.getFollowUpDate())
                ).withAction2("Download PDF", () -> {
                    try {
                        File pdf = PdfGenerator.generatePrescriptionPdf(requireContext(), rx);
                        PdfGenerator.openOrSharePdf(requireContext(), pdf);
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "PDF error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }));
            }
        } else if (tabIndex == 1) {
            for (LabReport r : repo.getLabReports()) {
                if (!patId.equals(r.getPatientId())) continue;
                GenericCardAdapter.RowItem item = new GenericCardAdapter.RowItem(
                        r.getTestName(),
                        "Referred by " + r.getDoctorName(),
                        r.getStatus(),
                        r.getResultSummary(),
                        "Date: " + DateUtils.formatIsoToDisplay(r.getReportDate()) + "  •  " + DateUtils.formatCurrency(r.getCharge())
                );
                if ("completed".equalsIgnoreCase(r.getStatus())) {
                    item.withAction2("Download PDF", () -> {
                        try {
                            File pdf = PdfGenerator.generateLabReportPdf(requireContext(), r);
                            PdfGenerator.openOrSharePdf(requireContext(), pdf);
                        } catch (Exception e) {
                            Toast.makeText(requireContext(), "PDF error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                rows.add(item);
            }
        } else {
            for (MedicalRecord mr : repo.getMedicalRecords()) {
                if (!patId.equals(mr.getPatientId())) continue;
                rows.add(new GenericCardAdapter.RowItem(
                        mr.getTitle(),
                        mr.getDoctorName() + " • " + mr.getRecordType(),
                        "active",
                        mr.getDiagnosis() + "\n" + mr.getTreatmentNotes(),
                        "Date: " + DateUtils.formatIsoToDisplay(mr.getDate())
                ));
            }
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
