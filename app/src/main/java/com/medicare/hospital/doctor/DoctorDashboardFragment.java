package com.medicare.hospital.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicare.hospital.R;
import com.medicare.hospital.activities.NotificationsActivity;
import com.medicare.hospital.adapters.GenericCardAdapter;
import com.medicare.hospital.models.Appointment;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.services.HospitalChartView;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DoctorDashboardFragment extends Fragment {
    private MediCareRepository repo;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_doctor_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        v.findViewById(R.id.btnNotifications).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));
        bind(v);
        repo.getDataVersion().observe(getViewLifecycleOwner(), ver -> bind(v));
    }

    private void bind(View v) {
        User u = repo.getSession().getCurrentUser();
        String docId = repo.getSession().getLinkedEntityId();
        String name = u != null ? u.getFullName() : "Doctor";
        ((TextView) v.findViewById(R.id.tvDocName)).setText(name);
        AvatarHelper.loadAvatar(requireContext(), v.findViewById(R.id.ivDocAvatar), "", name);

        Set<String> patients = new HashSet<>();
        int todayCount = 0, pending = 0, completed = 0;
        String today = DateUtils.todayIso();
        List<GenericCardAdapter.RowItem> upcoming = new ArrayList<>();

        for (Appointment a : repo.getAppointments()) {
            if (!docId.equals(a.getDoctorId())) continue;
            patients.add(a.getPatientId());
            if (today.equals(a.getDate())) todayCount++;
            if (Constants.APPT_PENDING.equals(a.getStatus())) pending++;
            if (Constants.APPT_COMPLETED.equals(a.getStatus())) completed++;
            if (Constants.APPT_CONFIRMED.equals(a.getStatus()) || Constants.APPT_PENDING.equals(a.getStatus())) {
                upcoming.add(new GenericCardAdapter.RowItem(
                        a.getPatientName(),
                        DateUtils.formatIsoToDisplay(a.getDate()) + " • " + a.getTimeSlot(),
                        a.getStatus(),
                        a.getReason(),
                        "Appt ID: " + a.getAppointmentId()
                ).withAction1("Write Rx", () -> {
                    Intent i = new Intent(requireContext(), CreatePrescriptionActivity.class);
                    i.putExtra(Constants.EXTRA_PATIENT_ID, a.getPatientId());
                    i.putExtra(Constants.EXTRA_APPOINTMENT_ID, a.getAppointmentId());
                    startActivity(i);
                }).withAction2("Complete", () -> repo.updateAppointmentStatus(a.getAppointmentId(), Constants.APPT_COMPLETED)));
            }
        }

        ((TextView) v.findViewById(R.id.tvStatPatients)).setText(String.valueOf(patients.size()));
        ((TextView) v.findViewById(R.id.tvStatToday)).setText(String.valueOf(todayCount));
        ((TextView) v.findViewById(R.id.tvStatPending)).setText(String.valueOf(pending));
        ((TextView) v.findViewById(R.id.tvStatCompleted)).setText(String.valueOf(completed));

        HospitalChartView chart = v.findViewById(R.id.chartConsultations);
        chart.setData(HospitalChartView.ChartType.BAR,
                Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
                Arrays.asList(6f, 9f, 7f, 11f, 8f, Math.max(3f, todayCount + 2f)),
                null, "", "");

        RecyclerView rv = v.findViewById(R.id.rvUpcoming);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        GenericCardAdapter adapter = new GenericCardAdapter();
        adapter.submitList(upcoming);
        rv.setAdapter(adapter);
    }
}
