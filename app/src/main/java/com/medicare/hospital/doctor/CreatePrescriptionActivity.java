package com.medicare.hospital.doctor;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.models.Prescription;
import com.medicare.hospital.models.PrescriptionItem;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.PdfGenerator;
import com.medicare.hospital.utils.UiHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CreatePrescriptionActivity extends AppCompatActivity {
    private static class MedRow {
        EditText name, dosage, freq, duration;
    }

    private LinearLayout medsContainer;
    private final List<MedRow> medRows = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_prescription);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        MediCareRepository repo = MediCareRepository.getInstance(this);
        Patient p = repo.getPatientById(getIntent().getStringExtra(Constants.EXTRA_PATIENT_ID));
        if (p == null && !repo.getPatients().isEmpty()) p = repo.getPatients().get(0);
        if (p == null) { finish(); return; }
        final Patient targetPatient = p;

        ((TextView) findViewById(R.id.tvPatientInfo)).setText(
                "Patient: " + p.getFullName() + " (" + p.getAge() + " yrs • " + p.getGender() + " • " + p.getBloodGroup() + ")");

        medsContainer = findViewById(R.id.medsContainer);
        addMedicineRow();

        findViewById(R.id.btnAddMed).setOnClickListener(v -> addMedicineRow());
        TextInputEditText etDiag = findViewById(R.id.etDiagnosis);
        TextInputEditText etInstr = findViewById(R.id.etInstructions);
        TextInputEditText etFollow = findViewById(R.id.etFollowUp);
        etFollow.setText(DateUtils.daysFromNowIso(7));

        String apptId = getIntent().getStringExtra(Constants.EXTRA_APPOINTMENT_ID);

        findViewById(R.id.btnIssueRx).setOnClickListener(v -> {
            String diag = String.valueOf(etDiag.getText()).trim();
            if (diag.isEmpty()) { etDiag.setError("Enter diagnosis"); return; }

            List<PrescriptionItem> items = new ArrayList<>();
            for (MedRow row : medRows) {
                String n = row.name.getText().toString().trim();
                if (!n.isEmpty()) {
                    items.add(new PrescriptionItem(
                            n,
                            row.dosage.getText().toString().trim(),
                            row.freq.getText().toString().trim(),
                            row.duration.getText().toString().trim()
                    ));
                }
            }
            if (items.isEmpty()) {
                Toast.makeText(this, "Add at least one medicine", Toast.LENGTH_SHORT).show();
                return;
            }

            User u = repo.getSession().getCurrentUser();
            Doctor doc = repo.getDoctorById(repo.getSession().getLinkedEntityId());

            Prescription rx = new Prescription();
            rx.setAppointmentId(apptId == null ? "" : apptId);
            rx.setPatientId(targetPatient.getPatientId());
            rx.setPatientName(targetPatient.getFullName());
            rx.setPatientAgeGender(targetPatient.getAge() + " yrs • " + targetPatient.getGender());
            rx.setDoctorId(doc != null ? doc.getDoctorId() : repo.getSession().getLinkedEntityId());
            rx.setDoctorName(doc != null ? doc.getFullName() : (u != null ? u.getFullName() : "Doctor"));
            rx.setDoctorSpecialization(doc != null ? doc.getSpecialization() : "Consultant Physician");
            rx.setDiagnosis(diag);
            rx.setMedicines(items);
            rx.setInstructions(String.valueOf(etInstr.getText()).trim());
            rx.setFollowUpDate(String.valueOf(etFollow.getText()).trim());

            repo.addPrescription(rx);
            if (apptId != null && !apptId.isEmpty()) {
                repo.updateAppointmentStatus(apptId, Constants.APPT_COMPLETED);
            }

            try {
                File pdf = PdfGenerator.generatePrescriptionPdf(this, rx);
                PdfGenerator.openOrSharePdf(this, pdf);
            } catch (Exception e) {
                Toast.makeText(this, "Prescription saved! (PDF error: " + e.getMessage() + ")", Toast.LENGTH_LONG).show();
            }
            Toast.makeText(this, "Digital Prescription issued!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void addMedicineRow() {
        MedRow r = new MedRow();
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(UiHelper.dp(this, 10), UiHelper.dp(this, 8), UiHelper.dp(this, 10), UiHelper.dp(this, 8));
        card.setBackgroundResource(R.drawable.bg_search_input);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = UiHelper.dp(this, 8);
        card.setLayoutParams(lp);

        r.name = new EditText(this); r.name.setHint("Medicine name (e.g. Paracetamol 500mg)");
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        r.dosage = new EditText(this); r.dosage.setHint("Dosage"); r.dosage.setText("1 Tab");
        r.freq = new EditText(this); r.freq.setHint("Freq (BD/TDS)"); r.freq.setText("BD");
        r.duration = new EditText(this); r.duration.setHint("Duration"); r.duration.setText("5 Days");
        LinearLayout.LayoutParams eq = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        r.dosage.setLayoutParams(eq); r.freq.setLayoutParams(eq); r.duration.setLayoutParams(eq);
        row2.addView(r.dosage); row2.addView(r.freq); row2.addView(r.duration);

        card.addView(r.name);
        card.addView(row2);
        medsContainer.addView(card);
        medRows.add(r);
    }
}
