package com.medicare.hospital.authentication;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.UiHelper;
import com.medicare.hospital.utils.ValidationUtils;
import com.medicare.hospital.viewmodels.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        AuthViewModel vm = new ViewModelProvider(this).get(AuthViewModel.class);
        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPhone = findViewById(R.id.etPhone);
        TextInputEditText etAge = findViewById(R.id.etAge);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        AutoCompleteTextView acGender = findViewById(R.id.acGender);
        AutoCompleteTextView acBlood = findViewById(R.id.acBloodGroup);

        acGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line,
                new String[]{"Male", "Female", "Other"}));
        acBlood.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line,
                new String[]{"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"}));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        vm.getError().observe(this, err -> {
            if (err != null) Toast.makeText(this, err, Toast.LENGTH_LONG).show();
        });
        vm.getAuthenticatedUser().observe(this, user -> {
            if (user != null) {
                Toast.makeText(this, "Welcome to MediCare, " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();
                UiHelper.routeByRole(this, user);
            }
        });

        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String name = String.valueOf(etName.getText()).trim();
            String email = String.valueOf(etEmail.getText()).trim();
            String phone = String.valueOf(etPhone.getText()).trim();
            String pass = String.valueOf(etPassword.getText());
            int age = ValidationUtils.parseIntSafe(String.valueOf(etAge.getText()), 25);
            String gender = String.valueOf(acGender.getText()).trim();
            String blood = String.valueOf(acBlood.getText()).trim();

            if (!ValidationUtils.isNotBlank(name)) { etName.setError("Required"); return; }
            if (!ValidationUtils.isValidEmail(email)) { etEmail.setError("Invalid email"); return; }
            if (!ValidationUtils.isValidPhone(phone)) { etPhone.setError("Enter valid 10-digit phone"); return; }
            if (age < 1 || age > 120) { etAge.setError("Enter valid age"); return; }
            if (!ValidationUtils.isValidPassword(pass)) { etPassword.setError("Min 6 characters"); return; }

            vm.registerPatient(name, email, phone, pass, age, gender, blood);
        });
    }
}
