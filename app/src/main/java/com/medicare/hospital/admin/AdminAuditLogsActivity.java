package com.medicare.hospital.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.AuditLog;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminAuditLogsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Security Audit Logs");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        GenericCardAdapter adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);

        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (AuditLog log : MediCareRepository.getInstance(this).getAuditLogs()) {
            rows.add(new GenericCardAdapter.RowItem(
                    log.getAction(),
                    log.getActorName() + " (" + log.getActorRole() + ")",
                    "active",
                    "Target: " + log.getTargetEntity() + " — " + log.getDetails(),
                    DateUtils.formatDateTime(log.getTimestamp())
            ));
        }
        adapter.submitList(rows);
        findViewById(R.id.tvEmpty).setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
