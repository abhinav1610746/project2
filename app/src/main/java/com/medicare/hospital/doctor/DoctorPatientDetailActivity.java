package com.medicare.hospital.doctor;

import android.app.AlertDialog;
import android.content.Intent;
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
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.MedicalRecord;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class DoctorPatientDetailActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private Patient patient;
    private GenericCardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        patient = repo.getPatientById(getIntent().getStringExtra(Constants.EXTRA_PATIENT_ID));
        if (patient == null) { finish(); return; }

        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(patient.getFullName());
        TextView sub = findViewById(R.id.tvHeaderSubtitle);
        sub.setVisibility(View.VISIBLE);
        sub.setText(patient.getAge() + " yrs • " + patient.getGender() + " • Blood " + patient.getBloodGroup());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        TextView banner = findViewById(R.id.tvSummaryBanner);
        banner.setVisibility(View.VISIBLE);
        banner.setText("Allergies: " + patient.getAllergies() + "   |   Conditions: " + patient.getChronicConditions());

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("Add Note / Rx");
        fab.setOnClickListener(v -> showActionDialog());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (MedicalRecord mr : repo.getMedicalRecords()) {
            if (!patient.getPatientId().equals(mr.getPatientId())) continue;
            rows.add(new GenericCardAdapter.RowItem(
                    mr.getTitle(),
                    mr.getDoctorName() + " • " + mr.getRecordType(),
                    "active",
                    mr.getDiagnosis() + "\n" + mr.getTreatmentNotes()
                            + (mr.getRecommendedTests() != null && !mr.getRecommendedTests().isEmpty()
                            ? "\nRecommended Labs: " + mr.getRecommendedTests() : ""),
                    "Date: " + DateUtils.formatIsoToDisplay(mr.getDate())
            ));
        }
        adapter.submitList(rows);
        findViewById(R.id.tvEmpty).setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showActionDialog() {
        String[] choices = {"Add Diagnosis & Treatment Note", "Create Digital Prescription"};
        new AlertDialog.Builder(this)
                .setTitle("Patient Action")
                .setItems(choices, (d, which) -> {
                    if (which == 0) showAddDiagnosisDialog();
                    else {
                        Intent i = new Intent(this, CreatePrescriptionActivity.class);
                        i.putExtra(Constants.EXTRA_PATIENT_ID, patient.getPatientId());
                        startActivity(i);
                    }
                }).show();
    }

    private void showAddDiagnosisDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);
        EditText etDiag = new EditText(this); etDiag.setHint("Diagnosis title");
        EditText etNotes = new EditText(this); etNotes.setHint("Treatment notes");
        EditText etLab = new EditText(this); etLab.setHint("Recommended lab tests (optional)");
        layout.addView(etDiag); layout.addView(etNotes); layout.addView(etLab);

        new AlertDialog.Builder(this)
                .setTitle("Add Diagnosis Note")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String diag = etDiag.getText().toString().trim();
                    if (diag.isEmpty()) return;
                    User u = repo.getSession().getCurrentUser();
                    MedicalRecord mr = new MedicalRecord();
                    mr.setPatientId(patient.getPatientId());
                    mr.setPatientName(patient.getFullName());
                    mr.setDoctorId(repo.getSession().getLinkedEntityId());
                    mr.setDoctorName(u != null ? u.getFullName() : "Doctor");
                    mr.setRecordType("Diagnosis");
                    mr.setTitle(diag);
                    mr.setDiagnosis(diag);
                    mr.setTreatmentNotes(etNotes.getText().toString().trim());
                    mr.setRecommendedTests(etLab.getText().toString().trim());
                    repo.addMedicalRecord(mr);
                    load();
                    Toast.makeText(this, "Diagnosis saved!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
