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
import com.medicare.hospital.models.Bill;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.PdfGenerator;
import com.medicare.hospital.utils.ValidationUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdminBillingActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Billing & Revenue");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tvBanner = findViewById(R.id.tvSummaryBanner);
        tvBanner.setVisibility(View.VISIBLE);

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setText("New Bill");
        fab.setOnClickListener(v -> showCreateBill());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        double paid = 0, pending = 0;
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (Bill b : repo.getBills()) {
            if (Constants.PAY_PAID.equals(b.getPaymentStatus())) paid += b.getTotalAmount();
            else pending += b.getTotalAmount();

            GenericCardAdapter.RowItem row = new GenericCardAdapter.RowItem(
                    b.getInvoiceNumber() + " — " + b.getPatientName(),
                    DateUtils.formatCurrencyExact(b.getTotalAmount()),
                    b.getPaymentStatus(),
                    "Consult " + DateUtils.formatCurrency(b.getConsultationCharges())
                            + " • Meds " + DateUtils.formatCurrency(b.getMedicineCharges())
                            + " • Lab " + DateUtils.formatCurrency(b.getLaboratoryCharges())
                            + " • Room " + DateUtils.formatCurrency(b.getRoomCharges()),
                    "Date: " + DateUtils.formatIsoToDisplay(b.getBillDate())
            ).withAction1("PDF Invoice", () -> {
                try {
                    File pdf = PdfGenerator.generateInvoicePdf(this, b);
                    PdfGenerator.openOrSharePdf(this, pdf);
                } catch (Exception e) {
                    Toast.makeText(this, "PDF error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
            if (Constants.PAY_PENDING.equals(b.getPaymentStatus())) {
                row.withAction2("Mark Paid", () -> {
                    repo.payBill(b.getBillId(), Constants.METHOD_CASH);
                    Toast.makeText(this, "Marked paid (Cash)", Toast.LENGTH_SHORT).show();
                    load();
                });
            }
            rows.add(row);
        }
        tvBanner.setText("Collected Revenue: " + DateUtils.formatCurrency(paid) + "   •   Pending: " + DateUtils.formatCurrency(pending));
        adapter.submitList(rows);
    }

    private void showCreateBill() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 20, 48, 8);
        EditText consult = new EditText(this); consult.setHint("Consultation Charges"); consult.setText("800");
        EditText meds = new EditText(this); meds.setHint("Medicine Charges"); meds.setText("300");
        EditText lab = new EditText(this); lab.setHint("Lab Charges"); lab.setText("450");
        EditText room = new EditText(this); room.setHint("Room Charges"); room.setText("0");
        EditText treat = new EditText(this); treat.setHint("Treatment Charges"); treat.setText("0");
        l.addView(consult); l.addView(meds); l.addView(lab); l.addView(room); l.addView(treat);

        new AlertDialog.Builder(this).setTitle("Generate Hospital Bill").setView(l)
                .setPositiveButton("Generate", (d, w) -> {
                    Patient p = repo.getPatients().isEmpty() ? null : repo.getPatients().get(0);
                    Bill b = new Bill();
                    b.setPatientId(p != null ? p.getPatientId() : "PAT_1001");
                    b.setPatientName(p != null ? p.getFullName() : "Aarav Verma");
                    b.setConsultationCharges(ValidationUtils.parseDoubleSafe(consult.getText().toString(), 0));
                    b.setMedicineCharges(ValidationUtils.parseDoubleSafe(meds.getText().toString(), 0));
                    b.setLaboratoryCharges(ValidationUtils.parseDoubleSafe(lab.getText().toString(), 0));
                    b.setRoomCharges(ValidationUtils.parseDoubleSafe(room.getText().toString(), 0));
                    b.setTreatmentCharges(ValidationUtils.parseDoubleSafe(treat.getText().toString(), 0));
                    b.setNotes("Generated by Hospital Billing Desk");
                    repo.saveBill(b); load();
                    Toast.makeText(this, "Invoice generated!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }
}
