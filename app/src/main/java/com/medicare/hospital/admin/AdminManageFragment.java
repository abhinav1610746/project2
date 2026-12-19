package com.medicare.hospital.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;

import java.util.Arrays;
import java.util.List;

public class AdminManageFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        MediCareRepository repo = MediCareRepository.getInstance(requireContext());
        ((TextView) v.findViewById(R.id.tvFragTitle)).setText("Hospital Modules");
        v.findViewById(R.id.etSearch).setVisibility(View.GONE);
        v.findViewById(R.id.chipGroupFilters).setVisibility(View.GONE);

        RecyclerView rv = v.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        GenericCardAdapter adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);

        List<GenericCardAdapter.RowItem> modules = Arrays.asList(
                new GenericCardAdapter.RowItem("Patients Management", repo.getPatients().size() + " registered", "active", "Add, search, update patient records & admission status.", "")
                        .withAction2("Open", () -> openUsers(0)),
                new GenericCardAdapter.RowItem("Doctors Management", repo.getDoctors().size() + " specialists", "active", "Provision doctors, assign departments, manage fees & availability.", "")
                        .withAction2("Open", () -> openUsers(1)),
                new GenericCardAdapter.RowItem("Staff Management", repo.getStaff().size() + " employees", "active", "Nurses, receptionists, pharmacists, lab technicians & shifts.", "")
                        .withAction2("Open", () -> openUsers(2)),
                new GenericCardAdapter.RowItem("Departments", repo.getDepartments().size() + " units", "active", "General Medicine, Cardiology, Neurology, ICU, Pediatrics & more.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminDepartmentsActivity.class))),
                new GenericCardAdapter.RowItem("Beds & Wards", repo.getBeds().size() + " total beds", "active", "General, Private, ICU & Emergency wards with conflict-free allocation.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminBedsWardsActivity.class))),
                new GenericCardAdapter.RowItem("Pharmacy & Stock", repo.getMedicines().size() + " medicines", "pending", "Track quantities, expiry dates, low-stock & expired alerts.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminPharmacyActivity.class))),
                new GenericCardAdapter.RowItem("Laboratory", repo.getLabTests().size() + " tests • " + repo.getLabReports().size() + " reports", "active", "Manage test catalog, assign reports & generate lab PDFs.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminLabActivity.class))),
                new GenericCardAdapter.RowItem("Billing & Invoices", repo.getBills().size() + " invoices", "active", "Generate itemized bills, mark payments & download PDF invoices.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminBillingActivity.class))),
                new GenericCardAdapter.RowItem("Equipment Inventory", repo.getInventory().size() + " items", "active", "Track medical devices, conditions & maintenance schedules.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminInventoryActivity.class))),
                new GenericCardAdapter.RowItem("Ambulance Fleet", repo.getAmbulances().size() + " vehicles", "available", "Manage ALS/BLS units, driver contacts & dispatch availability.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminAmbulanceActivity.class))),
                new GenericCardAdapter.RowItem("Security Audit Logs", repo.getAuditLogs().size() + " events", "active", "Track logins, bed allocations, doctor creations & bill payments.", "")
                        .withAction2("Open", () -> startActivity(new Intent(requireContext(), AdminAuditLogsActivity.class)))
        );
        adapter.submitList(modules);
    }

    private void openUsers(int tab) {
        Intent i = new Intent(requireContext(), AdminUsersActivity.class);
        i.putExtra(Constants.EXTRA_USERS_TAB, tab);
        startActivity(i);
    }
}
