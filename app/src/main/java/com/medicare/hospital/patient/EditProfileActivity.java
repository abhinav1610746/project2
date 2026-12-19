package com.medicare.hospital.patient;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.models.Patient;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.ValidationUtils;

public class EditProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        MediCareRepository repo = MediCareRepository.getInstance(this);
        Patient p = repo.getPatientById(repo.getSession().getLinkedEntityId());
        if (p == null) { finish(); return; }

        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPhone = findViewById(R.id.etPhone);
        TextInputEditText etAge = findViewById(R.id.etAge);
        etEmail.setEnabled(false);

        etName.setText(p.getFullName());
        etEmail.setText(p.getEmail());
        etPhone.setText(p.getPhone());
        etAge.setText(String.valueOf(p.getAge()));
        findViewById(R.id.etPassword).setVisibility(android.view.View.GONE);
        ((com.google.android.material.button.MaterialButton) findViewById(R.id.btnRegister)).setText("Save Changes");

        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String name = String.valueOf(etName.getText()).trim();
            String phone = String.valueOf(etPhone.getText()).trim();
            int age = ValidationUtils.parseIntSafe(String.valueOf(etAge.getText()), p.getAge());
            if (!ValidationUtils.isNotBlank(name)) { etName.setError("Required"); return; }
            p.setFullName(name);
            p.setPhone(phone);
            p.setAge(age);
            repo.savePatient(p);
            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
