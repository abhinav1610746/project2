package com.medicare.hospital.authentication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.UiHelper;
import com.medicare.hospital.utils.ValidationUtils;
import com.medicare.hospital.viewmodels.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private AuthViewModel viewModel;
    private TextInputEditText etEmail, etPassword;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        UiHelper.applyDemoBanner(findViewById(R.id.tvDemoBanner));
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        progressBar = findViewById(R.id.progressBar);

        viewModel.getLoading().observe(this, loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getError().observe(this, err -> {
            if (err != null && !err.isEmpty()) Toast.makeText(this, err, Toast.LENGTH_LONG).show();
        });
        viewModel.getAuthenticatedUser().observe(this, user -> {
            if (user != null) UiHelper.routeByRole(this, user);
        });

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = String.valueOf(etEmail.getText()).trim();
            String pass = String.valueOf(etPassword.getText());
            if (!ValidationUtils.isValidEmail(email)) {
                etEmail.setError("Enter a valid email address");
                return;
            }
            if (!ValidationUtils.isValidPassword(pass)) {
                etPassword.setError("Password must be at least 6 characters");
                return;
            }
            viewModel.login(email, pass);
        });

        findViewById(R.id.btnDemoPatient).setOnClickListener(v -> viewModel.loginDemoRole(Constants.ROLE_PATIENT));
        findViewById(R.id.btnDemoDoctor).setOnClickListener(v -> viewModel.loginDemoRole(Constants.ROLE_DOCTOR));
        findViewById(R.id.btnDemoAdmin).setOnClickListener(v -> viewModel.loginDemoRole(Constants.ROLE_ADMIN));

        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}
