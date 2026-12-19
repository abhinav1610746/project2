package com.medicare.hospital.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.medicare.hospital.R;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.AppNotification;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {
    private MediCareRepository repo;
    private GenericCardAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);

        repo = MediCareRepository.getInstance(this);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Notifications");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        MaterialButton btnMark = findViewById(R.id.btnHeaderAction);
        btnMark.setVisibility(View.VISIBLE);
        btnMark.setText("Mark read");
        btnMark.setOnClickListener(v -> {
            repo.markAllNotificationsRead();
            load();
            Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show();
        });

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericCardAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        List<AppNotification> list = repo.getNotificationsForCurrentUser();
        List<GenericCardAdapter.RowItem> rows = new ArrayList<>();
        for (AppNotification n : list) {
            rows.add(new GenericCardAdapter.RowItem(
                    n.getTitle(),
                    n.getType() != null ? n.getType().toUpperCase() : "SYSTEM",
                    n.isRead() ? "completed" : "pending",
                    n.getMessage(),
                    DateUtils.formatDateTime(n.getCreatedAt())
            ));
        }
        adapter.submitList(rows);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
