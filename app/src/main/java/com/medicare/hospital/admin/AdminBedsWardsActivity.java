package com.medicare.hospital.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Bed;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminBedsWardsActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvBanner;
    private String wardFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Beds & Wards");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tvBanner = findViewById(R.id.tvSummaryBanner);
        tvBanner.setVisibility(View.VISIBLE);

        TabLayout tabs = findViewById(R.id.tabLayout);
        tabs.setVisibility(View.VISIBLE);
        tabs.setTabMode(TabLayout.MODE_SCROLLABLE);
        String[] wards = {"All", "General Ward", "Private Ward", "ICU", "Emergency Ward"};
        for (String w : wards) tabs.addTab(tabs.newTab().setText(w));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { wardFilter = t.getText().toString(); load(); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        int free = 0, occ = 0;
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Bed b : repo.getBeds()) {
            if (Constants.BED_AVAILABLE.equals(b.getStatus())) free++;
            if (Constants.BED_OCCUPIED.equals(b.getStatus())) occ++;
            if (!"All".equals(wardFilter) && !wardFilter.equalsIgnoreCase(b.getWardName())) continue;

            GenericCardAdapter.RowItem item = new GenericCardAdapter.RowItem(
                    "Bed " + b.getBedNumber(),
                    b.getWardName() + " • " + DateUtils.formatCurrency(b.getDailyRate()) + "/day",
                    b.getStatus(),
                    Constants.BED_OCCUPIED.equals(b.getStatus()) ? "Patient: " + b.getPatientName() : "Ready for patient admission",
                    "Bed ID: " + b.getBedId()
            );
            if (Constants.BED_AVAILABLE.equals(b.getStatus())) {
                item.withAction2("Admit Patient", () -> showAllocateDialog(b));
            } else if (Constants.BED_OCCUPIED.equals(b.getStatus())) {
                item.withAction2("Discharge", () -> {
                    boolean ok = repo.dischargeBed(b.getBedId());
                    Toast.makeText(this, ok ? "Patient discharged & bed freed!" : "Unable to discharge", Toast.LENGTH_SHORT).show();
                    load();
                });
            }
            rows.add(item);
        }
        tvBanner.setText("Total Beds: " + repo.getBeds().size() + "   •   Available: " + free + "   •   Occupied: " + occ);
        adapter.submitList(rows);
    }

    private void showAllocateDialog(Bed bed) {
        List<Patient> candidates = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Patient p : repo.getPatients()) {
            if (!p.isAdmitted()) {
                candidates.add(p);
                names.add(p.getFullName() + " (" + p.getPatientId() + ")");
            }
        }
        if (candidates.isEmpty()) {
            Toast.makeText(this, "No un-admitted patients available.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Allocate Bed " + bed.getBedNumber() + " (" + bed.getWardName() + ")")
                .setItems(names.toArray(new String[0]), (d, which) -> {
                    Patient p = candidates.get(which);
                    String docId = repo.getDoctors().isEmpty() ? "" : repo.getDoctors().get(0).getDoctorId();
                    boolean ok = repo.allocateBed(bed.getBedId(), p.getPatientId(), docId, "In-patient observation");
                    Toast.makeText(this,
                            ok ? p.getFullName() + " admitted to " + bed.getBedNumber() : "Conflict: Bed already occupied!",
                            Toast.LENGTH_LONG).show();
                    load();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
