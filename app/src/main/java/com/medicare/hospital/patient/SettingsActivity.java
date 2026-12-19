package com.medicare.hospital.patient;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.medicare.hospital.R;
import com.medicare.hospital.utils.ThemeManager;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((android.widget.TextView) findViewById(R.id.tvHeading)).setText("App Settings");
        ((android.widget.TextView) findViewById(R.id.tvSubtitle)).setText("Toggle Light / Dark theme preference.");
        findViewById(R.id.tilEmail).setVisibility(android.view.View.GONE);
        com.google.android.material.button.MaterialButton btn = findViewById(R.id.btnAction);
        btn.setText(ThemeManager.isDarkMode(this) ? "Switch to Light Mode" : "Switch to Dark Mode");
        btn.setOnClickListener(v -> {
            ThemeManager.setDarkMode(this, !ThemeManager.isDarkMode(this));
            Toast.makeText(this, "Theme updated", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
