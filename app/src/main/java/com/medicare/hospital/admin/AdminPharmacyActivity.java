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
import com.medicare.hospital.models.Medicine;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminPharmacyActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Pharmacy Management");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tvBanner = findViewById(R.id.tvSummaryBanner);
        tvBanner.setVisibility(View.VISIBLE);

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("Add Medicine");
        fab.setOnClickListener(v -> showAddMedicine());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        int low = 0, exp = 0;
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Medicine m : repo.getMedicines()) {
            boolean isExp = DateUtils.isExpired(m.getExpiryDate());
            boolean isLow = m.isLowStock();
            if (isExp) exp++;
            if (isLow) low++;
            String status = isExp ? "expired" : (isLow ? "low stock" : "available");
            rows.add(new GenericCardAdapter.RowItem(
                    m.getName(),
                    m.getCategory() + " • " + DateUtils.formatCurrency(m.getPrice()) + " / " + m.getUnit(),
                    status,
                    "Stock: " + m.getStockQuantity() + " " + m.getUnit() + " (Reorder ≤ " + m.getReorderLevel() + ")",
                    "Mfg: " + m.getManufacturer() + " • Expiry: " + DateUtils.formatIsoToDisplay(m.getExpiryDate())
            ).withAction1("-10 Dispense", () -> {
                boolean ok = repo.adjustStock(m.getMedicineId(), -10);
                Toast.makeText(this, ok ? "Dispensed 10 units" : "Insufficient stock!", Toast.LENGTH_SHORT).show();
                load();
            }).withAction2("+25 Restock", () -> {
                repo.adjustStock(m.getMedicineId(), 25);
                Toast.makeText(this, "Restocked +25 units", Toast.LENGTH_SHORT).show();
                load();
            }));
        }
        tvBanner.setText("Alerts: " + low + " low-stock  •  " + exp + " expired batch(es)");
        adapter.submitList(rows);
    }

    private void showAddMedicine() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText name = new EditText(this); name.setHint("Medicine Name");
        EditText cat = new EditText(this); cat.setHint("Category (Antibiotic/Cardiac/etc.)");
        EditText price = new EditText(this); price.setHint("Price (INR)");
        EditText qty = new EditText(this); qty.setHint("Stock Quantity");
        EditText exp = new EditText(this); exp.setHint("Expiry Date (YYYY-MM-DD)"); exp.setText(DateUtils.daysFromNowIso(180));
        l.addView(name); l.addView(cat); l.addView(price); l.addView(qty); l.addView(exp);

        new AlertDialog.Builder(this).setTitle("Add Medicine").setView(l)
                .setPositiveButton("Save", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) return;
                    Medicine m = new Medicine();
                    m.setName(name.getText().toString().trim());
                    m.setCategory(cat.getText().toString().trim());
                    m.setManufacturer("MediCare Pharma");
                    m.setPrice(ValidationUtils.parseDoubleSafe(price.getText().toString(), 50));
                    m.setStockQuantity(ValidationUtils.parseIntSafe(qty.getText().toString(), 100));
                    m.setReorderLevel(30);
                    m.setExpiryDate(exp.getText().toString().trim());
                    m.setUnit("Strips");
                    repo.saveMedicine(m);
                    load();
                    Toast.makeText(this, "Medicine added!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }
}
