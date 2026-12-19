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
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Department;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminDepartmentsActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Departments");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("Add Dept");
        fab.setOnClickListener(v -> showAddDialog());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Department d : repo.getDepartments()) {
            rows.add(new GenericCardAdapter.RowItem(
                    d.getName(),
                    "Head: " + d.getHeadDoctor() + " • Floor " + d.getFloor(),
                    d.isActive() ? "active" : "rejected",
                    d.getDescription(),
                    d.getDoctorCount() + " doctors assigned"
            ).withAction2(d.isActive() ? "Deactivate" : "Activate", () -> {
                d.setActive(!d.isActive());
                repo.saveDepartment(d);
                load();
            }));
        }
        adapter.submitList(rows);
    }

    private void showAddDialog() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText name = new EditText(this); name.setHint("Department Name");
        EditText head = new EditText(this); head.setHint("Head Doctor");
        EditText desc = new EditText(this); desc.setHint("Description");
        EditText floor = new EditText(this); floor.setHint("Floor Number");
        l.addView(name); l.addView(head); l.addView(desc); l.addView(floor);

        new AlertDialog.Builder(this).setTitle("Add Department").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) return;
                    Department dept = new Department("", n, desc.getText().toString().trim(),
                            head.getText().toString().trim(), "#2563EB", 0,
                            ValidationUtils.parseIntSafe(floor.getText().toString(), 1));
                    repo.saveDepartment(dept);
                    load();
                    Toast.makeText(this, "Department created!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }
}
