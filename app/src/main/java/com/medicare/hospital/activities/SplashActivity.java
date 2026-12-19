package com.medicare.hospital.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;

import androidx.appcompat.app.AppCompatActivity;

import com.medicare.hospital.R;
import com.medicare.hospital.authentication.LoginActivity;
import com.medicare.hospital.authentication.SessionManager;
import com.medicare.hospital.utils.UiHelper;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(700);
        findViewById(R.id.ivLogo).startAnimation(fade);
        findViewById(R.id.tvAppName).startAnimation(fade);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            if (!session.isOnboardingDone()) {
                startActivity(new Intent(this, OnboardingActivity.class));
                finish();
            } else if (session.isLoggedIn()) {
                UiHelper.routeByRole(this, session.getCurrentUser());
            } else {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
        }, 1250);
    }
}
