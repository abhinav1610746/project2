package com.medicare.hospital.authentication;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.medicare.hospital.MediCareApp;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.ValidationUtils;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        TextInputEditText etEmail = findViewById(R.id.etEmail);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAction).setOnClickListener(v -> {
            String email = String.valueOf(etEmail.getText()).trim();
            if (!ValidationUtils.isValidEmail(email)) {
                etEmail.setError("Enter a valid email address");
                return;
            }
            if (MediCareApp.isFirebaseActive()) {
                FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Reset email sent to " + email, Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                Toast.makeText(this, "Simulated in Demo Mode: Reset link would be emailed to " + email, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}
