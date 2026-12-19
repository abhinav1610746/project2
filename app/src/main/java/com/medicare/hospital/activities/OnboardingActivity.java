package com.medicare.hospital.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.medicare.hospital.R;
import com.medicare.hospital.authentication.LoginActivity;
import com.medicare.hospital.authentication.SessionManager;
import com.medicare.hospital.utils.UiHelper;

public class OnboardingActivity extends AppCompatActivity {
    private static class PageItem {
        final int imageRes;
        final String title;
        final String desc;
        PageItem(int img, String t, String d) { imageRes = img; title = t; desc = d; }
    }

    private final PageItem[] pages = {
            new PageItem(R.drawable.illus_onboarding_1,
                    "Smart Hospital Care",
                    "Connect patients, doctors, pharmacy, labs, and administration in one unified healthcare platform."),
            new PageItem(R.drawable.illus_onboarding_2,
                    "Conflict-Free Appointments",
                    "Search specialists, view real-time availability, book instant slots, and check in with QR appointment IDs."),
            new PageItem(R.drawable.illus_onboarding_3,
                    "Digital Records & PDF Invoices",
                    "Receive signed digital prescriptions, lab reports, and downloadable GST-ready invoices securely.")
    };

    private ViewPager2 viewPager;
    private LinearLayout dotsContainer;
    private MaterialButton btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        dotsContainer = findViewById(R.id.dotsContainer);
        btnNext = findViewById(R.id.btnNext);

        viewPager.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding, parent, false);
                return new RecyclerView.ViewHolder(v) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
                PageItem item = pages[pos];
                ((ImageView) holder.itemView.findViewById(R.id.ivIllustration)).setImageResource(item.imageRes);
                ((TextView) holder.itemView.findViewById(R.id.tvTitle)).setText(item.title);
                ((TextView) holder.itemView.findViewById(R.id.tvDesc)).setText(item.desc);
            }
            @Override public int getItemCount() { return pages.length; }
        });

        updateDots(0);
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int pos) {
                updateDots(pos);
                btnNext.setText(pos == pages.length - 1 ? "Get Started" : "Next");
            }
        });

        findViewById(R.id.btnSkip).setOnClickListener(v -> finishOnboarding());
        btnNext.setOnClickListener(v -> {
            int cur = viewPager.getCurrentItem();
            if (cur < pages.length - 1) viewPager.setCurrentItem(cur + 1, true);
            else finishOnboarding();
        });
    }

    private void updateDots(int active) {
        dotsContainer.removeAllViews();
        for (int i = 0; i < pages.length; i++) {
            View dot = new View(this);
            int width = UiHelper.dp(this, i == active ? 24 : 8);
            int height = UiHelper.dp(this, 8);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
            lp.setMargins(UiHelper.dp(this, 4), 0, UiHelper.dp(this, 4), 0);
            dot.setLayoutParams(lp);
            dot.setBackgroundResource(R.drawable.bg_badge_pill);
            dot.getBackground().setTint(ContextCompat.getColor(this,
                    i == active ? R.color.primary : R.color.card_stroke));
            dotsContainer.addView(dot);
        }
    }

    private void finishOnboarding() {
        new SessionManager(this).setOnboardingDone(true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
