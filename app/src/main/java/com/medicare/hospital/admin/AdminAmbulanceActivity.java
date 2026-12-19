package com.medicare.hospital.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Ambulance;
import com.medicare.hospital.repositories.MediCareRepository;

import java.util.ArrayList;
import java.util.List;

public class AdminAmbulanceActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Ambulance Fleet");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("Add Unit");
        fab.setOnClickListener(v -> showAdd());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Ambulance a : repo.getAmbulances()) {
            rows.add(new GenericCardAdapter.RowItem(
                    a.getVehicleNumber(),
                    a.getType(),
                    a.getStatus(),
                    "Driver: " + a.getDriverName() + " • " + a.getDriverPhone(),
                    "Location: " + a.getCurrentLocation()
            ).withAction1("Call Driver", () ->
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + a.getDriverPhone())))
            ).withAction2("Toggle Status", () -> {
                a.setStatus("available".equals(a.getStatus()) ? "on_duty" : "available");
                repo.saveAmbulance(a); load();
            }));
        }
        adapter.submitList(rows);
    }

    private void showAdd() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText veh = new EditText(this); veh.setHint("Vehicle Number (e.g. DL-01-MC-1085)");
        EditText type = new EditText(this); type.setHint("Type (ALS / BLS / ICU Mobile)");
        EditText driver = new EditText(this); driver.setHint("Driver Name");
        EditText phone = new EditText(this); phone.setHint("Driver Phone");
        l.addView(veh); l.addView(type); l.addView(driver); l.addView(phone);

        new AlertDialog.Builder(this).setTitle("Register Ambulance").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    if (veh.getText().toString().trim().isEmpty()) return;
                    Ambulance a = new Ambulance();
                    a.setVehicleNumber(veh.getText().toString().trim());
                    a.setType(type.getText().toString().trim());
                    a.setDriverName(driver.getText().toString().trim());
                    a.setDriverPhone(phone.getText().toString().trim());
                    a.setStatus("available"); a.setCurrentLocation("Hospital Bay");
                    repo.saveAmbulance(a); load();
                }).setNegativeButton("Cancel", null).show();
    }
}
