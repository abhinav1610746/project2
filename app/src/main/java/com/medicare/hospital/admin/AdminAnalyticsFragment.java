package com.medicare.hospital.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.medicare.hospital.R;
import com.medicare.hospital.models.Bed;
import com.medicare.hospital.models.Department;
import com.medicare.hospital.models.Medicine;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.services.HospitalChartView;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.UiHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminAnalyticsFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_analytics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        MediCareRepository repo = MediCareRepository.getInstance(requireContext());
        LinearLayout root = v.findViewById(R.id.chartsRoot);

        // 1. Monthly Revenue (Line)
        addChartCard(root, "Monthly Revenue (INR)", HospitalChartView.ChartType.LINE,
                Arrays.asList("Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
                Arrays.asList(28000f, 34500f, 31000f, 42500f, 39800f, 48200f),
                Arrays.asList(Color.parseColor("#2563EB")), "₹", "");

        // 2. Patient Registrations (Bar)
        addChartCard(root, "Monthly Patient Registrations", HospitalChartView.ChartType.BAR,
                Arrays.asList("Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
                Arrays.asList(42f, 58f, 51f, 67f, 74f, 89f),
                Arrays.asList(Color.parseColor("#14B8A6")), "", "");

        // 3. Appointment Status Breakdown (Donut)
        int pend = 0, conf = 0, done = 0, canc = 0;
        for (var a : repo.getAppointments()) {
            if (Constants.APPT_PENDING.equals(a.getStatus())) pend++;
            else if (Constants.APPT_CONFIRMED.equals(a.getStatus())) conf++;
            else if (Constants.APPT_COMPLETED.equals(a.getStatus())) done++;
            else canc++;
        }
        addChartCard(root, "Appointment Statistics", HospitalChartView.ChartType.DONUT,
                Arrays.asList("Pending", "Confirmed", "Completed", "Cancelled"),
                Arrays.asList((float) pend, (float) conf, (float) done, (float) canc),
                Arrays.asList(Color.parseColor("#D97706"), Color.parseColor("#2563EB"), Color.parseColor("#16A34A"), Color.parseColor("#DC2626")), "", "");

        // 4. Department-wise Doctors/Capacity (Bar)
        List<String> deptLabels = new ArrayList<>();
        List<Float> deptVals = new ArrayList<>();
        for (int i = 0; i < Math.min(6, repo.getDepartments().size()); i++) {
            Department d = repo.getDepartments().get(i);
            deptLabels.add(d.getName());
            deptVals.add((float) d.getDoctorCount());
        }
        addChartCard(root, "Department-wise Specialists", HospitalChartView.ChartType.BAR,
                deptLabels, deptVals, null, "", "");

        // 5. Bed Occupancy (Donut)
        int avail = 0, occ = 0, maint = 0;
        for (Bed b : repo.getBeds()) {
            if (Constants.BED_AVAILABLE.equals(b.getStatus())) avail++;
            else if (Constants.BED_OCCUPIED.equals(b.getStatus())) occ++;
            else maint++;
        }
        addChartCard(root, "Live Bed Occupancy", HospitalChartView.ChartType.DONUT,
                Arrays.asList("Available", "Occupied", "Service"),
                Arrays.asList((float) avail, (float) occ, (float) maint),
                Arrays.asList(Color.parseColor("#16A34A"), Color.parseColor("#DC2626"), Color.parseColor("#D97706")), "", "");

        // 6. Medicine Stock Levels (Bar)
        List<String> medLabels = new ArrayList<>();
        List<Float> medVals = new ArrayList<>();
        List<Integer> medColors = new ArrayList<>();
        for (int i = 0; i < Math.min(6, repo.getMedicines().size()); i++) {
            Medicine m = repo.getMedicines().get(i);
            medLabels.add(m.getName().split(" ")[0]);
            medVals.add((float) m.getStockQuantity());
            medColors.add(Color.parseColor(m.isLowStock() ? "#DC2626" : "#16A34A"));
        }
        addChartCard(root, "Medicine Stock (Red = Low Stock)", HospitalChartView.ChartType.BAR,
                medLabels, medVals, medColors, "", "");
    }

    private void addChartCard(LinearLayout root, String title, HospitalChartView.ChartType type,
                              List<String> labels, List<Float> values, List<Integer> colors, String prefix, String suffix) {
        MaterialCardView card = new MaterialCardView(requireContext());
        card.setRadius(UiHelper.dp(requireContext(), 16));
        card.setCardElevation(0);
        card.setStrokeWidth(UiHelper.dp(requireContext(), 1));
        card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.card_stroke));
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiHelper.dp(requireContext(), 14);
        card.setLayoutParams(lp);

        LinearLayout inner = new LinearLayout(requireContext());
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(UiHelper.dp(requireContext(), 14), UiHelper.dp(requireContext(), 14),
                UiHelper.dp(requireContext(), 14), UiHelper.dp(requireContext(), 14));

        TextView tv = new TextView(requireContext());
        tv.setText(title);
        tv.setTextSize(15.5f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));

        HospitalChartView chart = new HospitalChartView(requireContext());
        chart.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiHelper.dp(requireContext(), 180)));
        chart.setData(type, labels, values, colors, prefix, suffix);

        inner.addView(tv);
        inner.addView(chart);
        card.addView(inner);
        root.addView(card);
    }
}
