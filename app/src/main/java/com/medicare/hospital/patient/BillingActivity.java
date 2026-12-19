package com.medicare.hospital.patient;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Bill;
import com.medicare.hospital.models.Payment;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.PdfGenerator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BillingActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty, tvBanner;
    private int tab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Billing & Payments");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tvBanner = findViewById(R.id.tvSummaryBanner);
        tvBanner.setVisibility(View.VISIBLE);
        tvBanner.setText(getString(R.string.simulated_payment_note));

        TabLayout tabs = findViewById(R.id.tabLayout);
        tabs.setVisibility(View.VISIBLE);
        tabs.addTab(tabs.newTab().setText("Invoices"));
        tabs.addTab(tabs.newTab().setText("Payment History"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { tab = t.getPosition(); load(); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        String patId = repo.getSession().getLinkedEntityId();
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        if (tab == 0) {
            for (Bill b : repo.getBills()) {
                if (!patId.equals(b.getPatientId())) continue;
                String breakdown = "Consult " + DateUtils.formatCurrency(b.getConsultationCharges())
                        + " • Meds " + DateUtils.formatCurrency(b.getMedicineCharges())
                        + " • Lab " + DateUtils.formatCurrency(b.getLaboratoryCharges())
                        + " • Room " + DateUtils.formatCurrency(b.getRoomCharges());
                GenericCardAdapter.RowItem row = new GenericCardAdapter.RowItem(
                        b.getInvoiceNumber(),
                        "Total: " + DateUtils.formatCurrencyExact(b.getTotalAmount()),
                        b.getPaymentStatus(),
                        breakdown,
                        "Date: " + DateUtils.formatIsoToDisplay(b.getBillDate())
                ).withAction1("PDF Invoice", () -> {
                    try {
                        File pdf = PdfGenerator.generateInvoicePdf(this, b);
                        PdfGenerator.openOrSharePdf(this, pdf);
                    } catch (Exception e) {
                        Toast.makeText(this, "PDF error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
                if (Constants.PAY_PENDING.equalsIgnoreCase(b.getPaymentStatus())) {
                    row.withAction2("Pay Now", () -> showPaymentDialog(b));
                }
                rows.add(row);
            }
        } else {
            for (Payment p : repo.getPayments()) {
                if (!patId.equals(p.getPatientId())) continue;
                String m = Constants.METHOD_SIMULATED_ONLINE.equals(p.getMethod())
                        ? "Simulated Online (Demo)" : "Cash Payment";
                rows.add(new GenericCardAdapter.RowItem(
                        p.getInvoiceNumber(),
                        DateUtils.formatCurrencyExact(p.getAmount()) + " • " + m,
                        p.getStatus(),
                        "Ref: " + p.getTransactionRef(),
                        "Paid on: " + DateUtils.formatIsoToDisplay(p.getPaidDate())
                ));
            }
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showPaymentDialog(Bill b) {
        String[] options = {"Cash at Hospital Desk", "Simulated Online Payment (Demo Only)"};
        new AlertDialog.Builder(this)
                .setTitle("Pay " + b.getInvoiceNumber() + " (" + DateUtils.formatCurrencyExact(b.getTotalAmount()) + ")")
                .setItems(options, (d, which) -> {
                    String method = which == 1 ? Constants.METHOD_SIMULATED_ONLINE : Constants.METHOD_CASH;
                    repo.payBill(b.getBillId(), method);
                    Toast.makeText(this, "Payment recorded! (" + options[which] + ")", Toast.LENGTH_LONG).show();
                    load();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
