package com.medicare.hospital.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.models.Staff;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminUsersActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty;
    private int tab = 0;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("People Management");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tab = getIntent().getIntExtra(Constants.EXTRA_USERS_TAB, 0);

        TabLayout tabs = findViewById(R.id.tabLayout);
        tabs.setVisibility(View.VISIBLE);
        tabs.addTab(tabs.newTab().setText("Patients"));
        tabs.addTab(tabs.newTab().setText("Doctors"));
        tabs.addTab(tabs.newTab().setText("Staff"));
        TabLayout.Tab initial = tabs.getTabAt(tab);
        if (initial != null) initial.select();
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { tab = t.getPosition(); load(); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.setVisibility(View.VISIBLE);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase(); load();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("Add");
        fab.setOnClickListener(v -> {
            if (tab == 0) showAddPatient();
            else if (tab == 1) showAddDoctor();
            else showAddStaff();
        });

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        if (tab == 0) {
            for (Patient p : repo.getPatients()) {
                if (!matches(p.getFullName() + " " + p.getPatientId() + " " + p.getBloodGroup())) continue;
                rows.add(new GenericCardAdapter.RowItem(
                        p.getFullName(),
                        p.getPatientId() + " • " + p.getAge() + " yrs • " + p.getBloodGroup(),
                        p.isAdmitted() ? "occupied" : "active",
                        p.getPhone() + " • " + p.getEmail(),
                        p.isAdmitted() ? "Admitted: " + p.getCurrentWardName() : "Outpatient"
                ));
            }
        } else if (tab == 1) {
            for (Doctor d : repo.getDoctors()) {
                if (!matches(d.getFullName() + " " + d.getDepartmentName() + " " + d.getSpecialization())) continue;
                rows.add(new GenericCardAdapter.RowItem(
                        d.getFullName(),
                        d.getDepartmentName() + " • " + DateUtils.formatCurrency(d.getConsultationFee()),
                        d.isActive() ? (d.isAvailable() ? "available" : "pending") : "rejected",
                        d.getQualification() + " • " + d.getExperienceYears() + " yrs exp",
                        d.getWorkingDays() + " | " + d.getWorkingHours()
                ).withAction1(d.isAvailable() ? "Set Busy" : "Set Free", () -> {
                    d.setAvailable(!d.isAvailable());
                    repo.saveDoctor(d);
                    load();
                }).withAction2(d.isActive() ? "Deactivate" : "Activate", () -> {
                    d.setActive(!d.isActive());
                    repo.saveDoctor(d);
                    load();
                }));
            }
        } else {
            for (Staff s : repo.getStaff()) {
                if (!matches(s.getFullName() + " " + s.getRoleTitle() + " " + s.getDepartmentName())) continue;
                rows.add(new GenericCardAdapter.RowItem(
                        s.getFullName(),
                        s.getRoleTitle() + " • " + s.getDepartmentName(),
                        s.isActive() ? "active" : "rejected",
                        "Shift: " + s.getShiftSchedule(),
                        s.getPhone() + " • " + s.getEmail()
                ).withAction2(s.isActive() ? "Deactivate" : "Activate", () -> {
                    s.setActive(!s.isActive());
                    repo.saveStaff(s);
                    load();
                }));
            }
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean matches(String hay) {
        return query.isEmpty() || hay.toLowerCase().contains(query);
    }

    private void showAddPatient() {
        LinearLayout l = dialogLayout();
        EditText name = input(l, "Full Name"), phone = input(l, "Phone"), age = input(l, "Age"), blood = input(l, "Blood Group (e.g. O+)");
        new AlertDialog.Builder(this).setTitle("Add Patient").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) return;
                    Patient p = new Patient();
                    p.setFullName(name.getText().toString().trim());
                    p.setPhone(phone.getText().toString().trim());
                    p.setAge(ValidationUtils.parseIntSafe(age.getText().toString(), 30));
                    p.setGender("Not specified");
                    p.setBloodGroup(blood.getText().toString().trim().isEmpty() ? "O+" : blood.getText().toString().trim());
                    p.setEmail("patient@demo.medicare");
                    p.setAllergies("None"); p.setChronicConditions("None");
                    repo.savePatient(p); load();
                    Toast.makeText(this, "Patient added!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }

    private void showAddDoctor() {
        LinearLayout l = dialogLayout();
        EditText name = input(l, "Doctor Name (e.g. Dr. Neha Verma)"), dept = input(l, "Department (e.g. Cardiology)"),
                spec = input(l, "Specialization"), qual = input(l, "Qualification (e.g. MD)"), fee = input(l, "Consultation Fee");
        new AlertDialog.Builder(this).setTitle("Provision Doctor Account").setView(l)
                .setPositiveButton("Create", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) return;
                    Doctor doc = new Doctor();
                    doc.setFullName(name.getText().toString().trim());
                    doc.setDepartmentName(dept.getText().toString().trim().isEmpty() ? "General Medicine" : dept.getText().toString().trim());
                    doc.setSpecialization(spec.getText().toString().trim());
                    doc.setQualification(qual.getText().toString().trim());
                    doc.setConsultationFee(ValidationUtils.parseDoubleSafe(fee.getText().toString(), 800));
                    doc.setExperienceYears(5); doc.setWorkingDays("Mon - Sat"); doc.setWorkingHours("09:00 AM - 05:00 PM");
                    doc.setRoomNumber("Room 201"); doc.setBio("Board-certified specialist at MediCare Hospital.");
                    doc.setAvailableSlots(Arrays.asList("09:30 AM", "10:30 AM", "11:30 AM", "02:30 PM", "04:00 PM"));
                    repo.saveDoctor(doc); load();
                    Toast.makeText(this, "Doctor added & logged in Audit Logs!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }

    private void showAddStaff() {
        LinearLayout l = dialogLayout();
        EditText name = input(l, "Full Name"), role = input(l, "Role (Nurse/Receptionist/Pharmacist)"),
                dept = input(l, "Department"), shift = input(l, "Shift Schedule"), phone = input(l, "Phone");
        new AlertDialog.Builder(this).setTitle("Add Staff Member").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) return;
                    Staff s = new Staff();
                    s.setFullName(name.getText().toString().trim());
                    s.setRoleTitle(role.getText().toString().trim());
                    s.setDepartmentName(dept.getText().toString().trim());
                    s.setShiftSchedule(shift.getText().toString().trim());
                    s.setPhone(phone.getText().toString().trim());
                    s.setEmail("staff@demo.medicare");
                    repo.saveStaff(s); load();
                    Toast.makeText(this, "Staff added!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }

    private LinearLayout dialogLayout() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 20, 48, 8);
        return l;
    }

    private EditText input(LinearLayout parent, String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        parent.addView(et);
        return et;
    }
}
