package com.medicare.hospital.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.medicare.hospital.MediCareApp;
import com.medicare.hospital.R;
import com.medicare.hospital.admin.AdminMainActivity;
import com.medicare.hospital.doctor.DoctorMainActivity;
import com.medicare.hospital.models.User;
import com.medicare.hospital.patient.PatientMainActivity;

public final class UiHelper {
    private UiHelper() {}

    public static void routeByRole(Context context, User user) {
        Intent intent;
        String role = user != null && user.getRole() != null ? user.getRole().toLowerCase() : Constants.ROLE_PATIENT;
        switch (role) {
            case Constants.ROLE_DOCTOR:
                intent = new Intent(context, DoctorMainActivity.class);
                break;
            case Constants.ROLE_ADMIN:
                intent = new Intent(context, AdminMainActivity.class);
                break;
            default:
                intent = new Intent(context, PatientMainActivity.class);
                break;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    public static void applyDemoBanner(View bannerView) {
        if (bannerView == null) return;
        bannerView.setVisibility(MediCareApp.isFirebaseActive() ? View.GONE : View.VISIBLE);
    }

    public static void styleStatusBadge(TextView badge, String status) {
        if (badge == null) return;
        String s = status == null ? "" : status.trim().toLowerCase();
        int textColor;
        int bgColor;
        switch (s) {
            case "confirmed":
            case "completed":
            case "paid":
            case "available":
            case "good":
            case "success":
            case "active":
                textColor = ContextCompat.getColor(badge.getContext(), R.color.success);
                bgColor = ContextCompat.getColor(badge.getContext(), R.color.success_bg);
                break;
            case "cancelled":
            case "rejected":
            case "expired":
            case "damaged":
            case "occupied":
                textColor = ContextCompat.getColor(badge.getContext(), R.color.error);
                bgColor = ContextCompat.getColor(badge.getContext(), R.color.error_bg);
                break;
            case "pending":
            case "processing":
            case "maintenance":
            case "needs service":
            case "low stock":
            case "on_duty":
                textColor = ContextCompat.getColor(badge.getContext(), R.color.warning);
                bgColor = ContextCompat.getColor(badge.getContext(), R.color.warning_bg);
                break;
            default:
                textColor = ContextCompat.getColor(badge.getContext(), R.color.primary);
                bgColor = ContextCompat.getColor(badge.getContext(), R.color.primary_light);
                break;
        }
        badge.setText(formatLabel(status));
        badge.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(999f);
        bg.setColor(bgColor);
        badge.setBackground(bg);
    }

    public static String formatLabel(String s) {
        if (s == null || s.isEmpty()) return "-";
        String clean = s.replace('_', ' ');
        return clean.substring(0, 1).toUpperCase() + clean.substring(1);
    }

    public static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
