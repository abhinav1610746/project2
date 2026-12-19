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

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.LabReport;
import com.medicare.hospital.models.LabTest;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.PdfGenerator;
import com.medicare.hospital.utils.ValidationUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdminLabActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private int tab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Laboratory Management");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        TabLayout tabs = findViewById(R.id.tabLayout);
        tabs.setVisibility(View.VISIBLE);
        tabs.addTab(tabs.newTab().setText("Lab Reports"));
        tabs.addTab(tabs.newTab().setText("Test Catalog"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { tab = t.getPosition(); load(); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("New Report");
        fab.setOnClickListener(v -> { if (tab == 0) showAddReport(); else showAddTest(); });

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        if (tab == 0) {
            for (LabReport r : repo.getLabReports()) {
                GenericCardAdapter.RowItem item = new GenericCardAdapter.RowItem(
                        r.getTestName(),
                        r.getPatientName() + " • " + DateUtils.formatCurrency(r.getCharge()),
                        r.getStatus(),
                        r.getResultSummary(),
                        "Date: " + DateUtils.formatIsoToDisplay(r.getReportDate())
                ).withAction1("PDF", () -> {
                    try {
                        File pdf = PdfGenerator.generateLabReportPdf(this, r);
                        PdfGenerator.openOrSharePdf(this, pdf);
                    } catch (Exception e) {
                        Toast.makeText(this, "PDF error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
                if (!"completed".equals(r.getStatus())) {
                    item.withAction2("Mark Done", () -> {
                        r.setStatus("completed");
                        r.setResultSummary("Verified normal parameters — report signed by Pathologist.");
                        repo.saveLabReport(r);
                        load();
                    });
                }
                rows.add(item);
            }
        } else {
            for (LabTest t : repo.getLabTests()) {
                rows.add(new GenericCardAdapter.RowItem(
                        t.getName(),
                        t.getCategory() + " • " + DateUtils.formatCurrency(t.getPrice()),
                        "active",
                        "Normal Range: " + t.getNormalRange(),
                        "Turnaround: " + t.getTurnaroundTime()
                ));
            }
        }
        adapter.submitList(rows);
    }

    private void showAddReport() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText test = new EditText(this); test.setHint("Test Name (e.g. CBC)");
        EditText result = new EditText(this); result.setHint("Result Summary");
        EditText charge = new EditText(this); charge.setHint("Charge (INR)");
        l.addView(test); l.addView(result); l.addView(charge);
        new AlertDialog.Builder(this).setTitle("Assign Lab Report").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    if (test.getText().toString().trim().isEmpty()) return;
                    Patient p = repo.getPatients().isEmpty() ? null : repo.getPatients().get(0);
                    LabReport r = new LabReport();
                    r.setTestName(test.getText().toString().trim());
                    r.setPatientId(p != null ? p.getPatientId() : "PAT_1001");
                    r.setPatientName(p != null ? p.getFullName() : "Aarav Verma");
                    r.setDoctorName("Dr. Kavita Menon");
                    r.setResultSummary(result.getText().toString().trim());
                    r.setReferenceRange("Standard clinical range");
                    r.setStatus("completed");
                    r.setCharge(ValidationUtils.parseDoubleSafe(charge.getText().toString(), 500));
                    repo.saveLabReport(r); load();
                    Toast.makeText(this, "Lab report assigned!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }

    private void showAddTest() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText name = new EditText(this); name.setHint("Test Name");
        EditText cat = new EditText(this); cat.setHint("Category");
        EditText price = new EditText(this); price.setHint("Charge (INR)");
        l.addView(name); l.addView(cat); l.addView(price);
        new AlertDialog.Builder(this).setTitle("Add Lab Test").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    LabTest t = new LabTest();
                    t.setName(name.getText().toString().trim());
                    t.setCategory(cat.getText().toString().trim());
                    t.setPrice(ValidationUtils.parseDoubleSafe(price.getText().toString(), 500));
                    t.setNormalRange("Refer report sheet"); t.setTurnaroundTime("12 hours");
                    repo.saveLabTest(t); load();
                }).setNegativeButton("Cancel", null).show();
    }
}
