package com.medicare.hospital.admin;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.medicare.hospital.R;
import com.medicare.hospital.activities.NotificationsActivity;
import com.medicare.hospital.models.Bed;
import com.medicare.hospital.models.Bill;
import com.medicare.hospital.models.Medicine;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.services.HospitalChartView;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.UiHelper;

import java.util.Arrays;

public class AdminDashboardFragment extends Fragment {
    private MediCareRepository repo;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        v.findViewById(R.id.btnNotifications).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));
        v.findViewById(R.id.btnQuickBeds).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AdminBedsWardsActivity.class)));
        v.findViewById(R.id.btnQuickPharmacy).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AdminPharmacyActivity.class)));
        bind(v);
        repo.getDataVersion().observe(getViewLifecycleOwner(), ver -> bind(v));
    }

    private void bind(View v) {
        int patients = repo.getPatients().size();
        int doctors = repo.getDoctors().size();
        int staff = repo.getStaff().size();
        int todayAppts = 0;
        String today = DateUtils.todayIso();
        for (var a : repo.getAppointments()) if (today.equals(a.getDate())) todayAppts++;

        int availBeds = 0, occBeds = 0, maintBeds = 0;
        for (Bed b : repo.getBeds()) {
            if (Constants.BED_AVAILABLE.equals(b.getStatus())) availBeds++;
            else if (Constants.BED_OCCUPIED.equals(b.getStatus())) occBeds++;
            else maintBeds++;
        }

        double paidRev = 0, pendingRev = 0;
        for (Bill bill : repo.getBills()) {
            if (Constants.PAY_PAID.equals(bill.getPaymentStatus())) paidRev += bill.getTotalAmount();
            else pendingRev += bill.getTotalAmount();
        }

        int lowStock = 0, expired = 0;
        for (Medicine m : repo.getMedicines()) {
            if (m.isLowStock()) lowStock++;
            if (DateUtils.isExpired(m.getExpiryDate())) expired++;
        }

        TextView alert = v.findViewById(R.id.tvAlertBanner);
        if (lowStock > 0 || expired > 0) {
            alert.setVisibility(View.VISIBLE);
            alert.setText("Pharmacy Alerts: " + lowStock + " low-stock item(s) • " + expired + " expired batch(es). Tap Pharmacy to resolve.");
            alert.setOnClickListener(x -> startActivity(new Intent(requireContext(), AdminPharmacyActivity.class)));
        } else {
            alert.setVisibility(View.GONE);
        }

        GridLayout grid = v.findViewById(R.id.statsGrid);
        grid.removeAllViews();
        addStat(grid, String.valueOf(patients), "Patients", R.color.primary);
        addStat(grid, String.valueOf(doctors), "Doctors", R.color.secondary_dark);
        addStat(grid, String.valueOf(staff), "Staff", R.color.purple);
        addStat(grid, String.valueOf(todayAppts), "Today Appts", R.color.info);
        addStat(grid, String.valueOf(availBeds), "Free Beds", R.color.success);
        addStat(grid, String.valueOf(occBeds), "Occupied", R.color.error);
        addStat(grid, DateUtils.formatCurrency(paidRev), "Revenue", R.color.success);
        addStat(grid, DateUtils.formatCurrency(pendingRev), "Pending", R.color.warning);
        addStat(grid, String.valueOf(lowStock), "Low Stock", R.color.error);

        HospitalChartView revChart = v.findViewById(R.id.chartRevenue);
        revChart.setData(HospitalChartView.ChartType.LINE,
                Arrays.asList("Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
                Arrays.asList(28000f, 34000f, 31500f, 42000f, 39000f, (float) Math.max(paidRev, 35560)),
                Arrays.asList(Color.parseColor("#2563EB")), "₹", "");

        HospitalChartView bedChart = v.findViewById(R.id.chartBeds);
        bedChart.setData(HospitalChartView.ChartType.DONUT,
                Arrays.asList("Available", "Occupied", "Service"),
                Arrays.asList((float) availBeds, (float) occBeds, (float) maintBeds),
                Arrays.asList(Color.parseColor("#16A34A"), Color.parseColor("#DC2626"), Color.parseColor("#D97706")),
                "", "");
    }

    private void addStat(GridLayout grid, String val, String label, int colorRes) {
        MaterialCardView card = new MaterialCardView(requireContext());
        card.setRadius(UiHelper.dp(requireContext(), 14));
        card.setCardElevation(0);
        card.setStrokeWidth(UiHelper.dp(requireContext(), 1));
        card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.card_stroke));
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface));

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        int m = UiHelper.dp(requireContext(), 4);
        lp.setMargins(m, m, m, m);
        card.setLayoutParams(lp);

        LinearLayout inner = new LinearLayout(requireContext());
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(UiHelper.dp(requireContext(), 10), UiHelper.dp(requireContext(), 10),
                UiHelper.dp(requireContext(), 10), UiHelper.dp(requireContext(), 10));

        TextView tvVal = new TextView(requireContext());
        tvVal.setText(val);
        tvVal.setTextSize(17f);
        tvVal.setTypeface(null, android.graphics.Typeface.BOLD);
        tvVal.setTextColor(ContextCompat.getColor(requireContext(), colorRes));

        TextView tvLbl = new TextView(requireContext());
        tvLbl.setText(label);
        tvLbl.setTextSize(11f);
        tvLbl.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));

        inner.addView(tvVal);
        inner.addView(tvLbl);
        card.addView(inner);
        grid.addView(card);
    }
}
