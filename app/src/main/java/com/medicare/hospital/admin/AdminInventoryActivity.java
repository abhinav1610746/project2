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
import com.medicare.hospital.models.InventoryItem;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminInventoryActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Equipment Inventory");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("Add Equipment");
        fab.setOnClickListener(v -> showAdd());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (InventoryItem item : repo.getInventory()) {
            rows.add(new GenericCardAdapter.RowItem(
                    item.getName(),
                    item.getCategory() + " • " + item.getDepartmentName(),
                    item.getCondition(),
                    "Quantity: " + item.getQuantity() + " units",
                    "Last Service: " + item.getLastMaintenanceDate() + "  |  Next: " + item.getNextMaintenanceDate()
            ).withAction2("Mark Serviced", () -> {
                item.setCondition("Good");
                item.setLastMaintenanceDate(DateUtils.todayIso());
                item.setNextMaintenanceDate(DateUtils.daysFromNowIso(90));
                repo.saveInventoryItem(item); load();
                Toast.makeText(this, "Maintenance record updated!", Toast.LENGTH_SHORT).show();
            }));
        }
        adapter.submitList(rows);
    }

    private void showAdd() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText name = new EditText(this); name.setHint("Equipment Name");
        EditText cat = new EditText(this); cat.setHint("Category (Diagnostic/Life Support)");
        EditText qty = new EditText(this); qty.setHint("Quantity");
        EditText dept = new EditText(this); dept.setHint("Department");
        l.addView(name); l.addView(cat); l.addView(qty); l.addView(dept);

        new AlertDialog.Builder(this).setTitle("Add Medical Equipment").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) return;
                    InventoryItem it = new InventoryItem();
                    it.setName(name.getText().toString().trim());
                    it.setCategory(cat.getText().toString().trim());
                    it.setQuantity(ValidationUtils.parseIntSafe(qty.getText().toString(), 1));
                    it.setDepartmentName(dept.getText().toString().trim());
                    it.setCondition("Good");
                    it.setLastMaintenanceDate(DateUtils.todayIso());
                    it.setNextMaintenanceDate(DateUtils.daysFromNowIso(90));
                    repo.saveInventoryItem(it); load();
                }).setNegativeButton("Cancel", null).show();
    }
}
