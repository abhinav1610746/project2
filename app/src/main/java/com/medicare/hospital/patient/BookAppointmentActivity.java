package com.medicare.hospital.patient;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.activities.QrAppointmentActivity;
import com.medicare.hospital.models.Appointment;
import com.medicare.hospital.models.Department;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.services.NotificationHelper;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookAppointmentActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private AutoCompleteTextView acDept, acDoctor;
    private TextInputEditText etDate, etReason;
    private ChipGroup chipSlots;
    private TextView tvFee;
    private List<Doctor> filteredDoctors = new ArrayList<>();
    private Doctor selectedDoctor;
    private String selectedDate = DateUtils.todayIso();
    private String selectedSlot = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        repo = MediCareRepository.getInstance(this);
        acDept = findViewById(R.id.acDepartment);
        acDoctor = findViewById(R.id.acDoctor);
        etDate = findViewById(R.id.etDate);
        etReason = findViewById(R.id.etReason);
        chipSlots = findViewById(R.id.chipSlots);
        tvFee = findViewById(R.id.tvFeeSummary);

        String preDocId = getIntent().getStringExtra(Constants.EXTRA_DOCTOR_ID);
        Doctor preDoc = preDocId != null ? repo.getDoctorById(preDocId) : null;

        List<String> deptNames = new ArrayList<>();
        deptNames.add("All Departments");
        for (Department d : repo.getDepartments()) deptNames.add(d.getName());
        acDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, deptNames));
        String initialDept = preDoc != null ? preDoc.getDepartmentName() : "All Departments";
        acDept.setText(initialDept, false);
        acDept.setOnItemClickListener((p, v, pos, id) -> populateDoctors(deptNames.get(pos), null));

        etDate.setText(DateUtils.formatIsoToDisplay(selectedDate));
        etDate.setOnClickListener(v -> showDatePicker());

        populateDoctors(initialDept, preDoc);

        findViewById(R.id.btnConfirm).setOnClickListener(v -> submitBooking());
    }

    private void populateDoctors(String deptName, Doctor preselect) {
        filteredDoctors.clear();
        List<String> docLabels = new ArrayList<>();
        for (Doctor d : repo.getDoctors()) {
            if (!d.isActive()) continue;
            if ("All Departments".equals(deptName) || deptName.equalsIgnoreCase(d.getDepartmentName())) {
                filteredDoctors.add(d);
                docLabels.add(d.getFullName() + " • " + DateUtils.formatCurrency(d.getConsultationFee()));
            }
        }
        acDoctor.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, docLabels));
        if (!filteredDoctors.isEmpty()) {
            int idx = 0;
            if (preselect != null) {
                for (int i = 0; i < filteredDoctors.size(); i++) {
                    if (filteredDoctors.get(i).getDoctorId().equals(preselect.getDoctorId())) { idx = i; break; }
                }
            }
            selectedDoctor = filteredDoctors.get(idx);
            acDoctor.setText(docLabels.get(idx), false);
            tvFee.setText(DateUtils.formatCurrency(selectedDoctor.getConsultationFee()));
            renderSlots();
        } else {
            selectedDoctor = null;
            acDoctor.setText("", false);
            chipSlots.removeAllViews();
            tvFee.setText("₹0");
        }
        acDoctor.setOnItemClickListener((p, v, pos, id) -> {
            selectedDoctor = filteredDoctors.get(pos);
            tvFee.setText(DateUtils.formatCurrency(selectedDoctor.getConsultationFee()));
            renderSlots();
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(this, (view, y, m, d) -> {
            selectedDate = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            etDate.setText(DateUtils.formatIsoToDisplay(selectedDate));
            renderSlots();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dlg.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dlg.show();
    }

    private void renderSlots() {
        chipSlots.removeAllViews();
        selectedSlot = "";
        if (selectedDoctor == null) return;
        for (String slot : selectedDoctor.getAvailableSlots()) {
            boolean booked = repo.getStore().isSlotBooked(selectedDoctor.getDoctorId(), selectedDate, slot, null);
            Chip chip = new Chip(this);
            chip.setText(booked ? slot + " (Booked)" : slot);
            chip.setCheckable(!booked);
            chip.setEnabled(!booked);
            chip.setOnClickListener(v -> {
                if (!booked) selectedSlot = slot;
            });
            chipSlots.addView(chip);
        }
    }

    private void submitBooking() {
        if (selectedDoctor == null) {
            Toast.makeText(this, "Please select a doctor", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedSlot.isEmpty()) {
            Toast.makeText(this, "Please choose an available time slot", Toast.LENGTH_SHORT).show();
            return;
        }
        String reason = String.valueOf(etReason.getText()).trim();
        if (reason.isEmpty()) {
            etReason.setError("Please describe the reason for consultation");
            return;
        }
        User u = repo.getSession().getCurrentUser();
        Appointment appt = new Appointment();
        appt.setPatientId(repo.getSession().getLinkedEntityId());
        appt.setPatientName(u != null ? u.getFullName() : "Patient");
        appt.setDoctorId(selectedDoctor.getDoctorId());
        appt.setDoctorName(selectedDoctor.getFullName());
        appt.setDepartmentId(selectedDoctor.getDepartmentId());
        appt.setDepartmentName(selectedDoctor.getDepartmentName());
        appt.setDate(selectedDate);
        appt.setTimeSlot(selectedSlot);
        appt.setReason(reason);
        appt.setFee(selectedDoctor.getConsultationFee());

        String id = repo.bookAppointment(appt);
        if ("CONFLICT".equals(id)) {
            Toast.makeText(this, "Slot was just taken! Please pick another time.", Toast.LENGTH_LONG).show();
            renderSlots();
            return;
        }

        NotificationHelper.showNotification(this, NotificationHelper.CHANNEL_APPOINTMENTS,
                "Appointment Requested",
                selectedDoctor.getFullName() + " • " + DateUtils.formatIsoToDisplay(selectedDate) + " at " + selectedSlot,
                (int) (System.currentTimeMillis() % 99999));

        new AlertDialog.Builder(this)
                .setTitle("Booking Confirmed!")
                .setMessage("ID: " + id + "\nDoctor: " + selectedDoctor.getFullName()
                        + "\nDate: " + DateUtils.formatIsoToDisplay(selectedDate) + " at " + selectedSlot
                        + "\nFee: " + DateUtils.formatCurrency(selectedDoctor.getConsultationFee()))
                .setPositiveButton("View QR Pass", (d, w) -> {
                    Intent i = new Intent(this, QrAppointmentActivity.class);
                    i.putExtra(Constants.EXTRA_APPOINTMENT_ID, id);
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Done", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }
}
