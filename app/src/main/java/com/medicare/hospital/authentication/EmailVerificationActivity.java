package com.medicare.hospital.authentication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.medicare.hospital.MediCareApp;
import com.medicare.hospital.R;

public class EmailVerificationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        ((TextView) findViewById(R.id.tvHeading)).setText("Verify Your Email");
        ((TextView) findViewById(R.id.tvSubtitle)).setText(
                MediCareApp.isFirebaseActive()
                        ? "Tap below to send a verification email via Firebase Authentication."
                        : "Demo Mode active: Emails are auto-verified locally. Connect Firebase for live verification.");
        findViewById(R.id.tilEmail).setVisibility(View.GONE);
        MaterialButton btn = findViewById(R.id.btnAction);
        btn.setText("Send Verification Email");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btn.setOnClickListener(v -> {
            if (MediCareApp.isFirebaseActive()) {
                FirebaseUser fu = FirebaseAuth.getInstance().getCurrentUser();
                if (fu != null) {
                    fu.sendEmailVerification()
                            .addOnSuccessListener(u -> Toast.makeText(this, "Verification link sent!", Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
                }
            } else {
                Toast.makeText(this, "Email marked verified in Demo Mode.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
