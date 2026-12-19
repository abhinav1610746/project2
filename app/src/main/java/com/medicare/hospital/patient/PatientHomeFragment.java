package com.medicare.hospital.patient;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicare.hospital.R;
import com.medicare.hospital.activities.FeedbackActivity;
import com.medicare.hospital.activities.NotificationsActivity;
import com.medicare.hospital.activities.QrAppointmentActivity;
import com.medicare.hospital.adapters.DoctorAdapter;
import com.medicare.hospital.models.Appointment;
import com.medicare.hospital.models.Department;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class PatientHomeFragment extends Fragment {
    private MediCareRepository repo;
    private Appointment nextAppointment;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_patient_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        repo = MediCareRepository.getInstance(requireContext());
        bindData(v);
        repo.getDataVersion().observe(getViewLifecycleOwner(), ver -> bindData(v));

        v.findViewById(R.id.btnNotifications).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));
        v.findViewById(R.id.btnEmergency).setOnClickListener(x -> {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + getString(R.string.emergency_number)));
            startActivity(dial);
        });
        v.findViewById(R.id.tvSearchShortcut).setOnClickListener(x ->
                ((PatientMainActivity) requireActivity()).navigateToTab(R.id.nav_doctors));
        v.findViewById(R.id.shortcutBook).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), BookAppointmentActivity.class)));
        v.findViewById(R.id.shortcutRecords).setOnClickListener(x ->
                ((PatientMainActivity) requireActivity()).navigateToTab(R.id.nav_records));
        v.findViewById(R.id.shortcutBilling).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), BillingActivity.class)));
        v.findViewById(R.id.shortcutFeedback).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), FeedbackActivity.class)));
        v.findViewById(R.id.tvSeeAllDepts).setOnClickListener(x ->
                ((PatientMainActivity) requireActivity()).navigateToTab(R.id.nav_doctors));
        v.findViewById(R.id.tvSeeAllDoctors).setOnClickListener(x ->
                ((PatientMainActivity) requireActivity()).navigateToTab(R.id.nav_doctors));
        v.findViewById(R.id.btnUpcomingBook).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), BookAppointmentActivity.class)));
        v.findViewById(R.id.btnUpcomingQr).setOnClickListener(x -> {
            if (nextAppointment != null) {
                Intent i = new Intent(requireContext(), QrAppointmentActivity.class);
                i.putExtra(Constants.EXTRA_APPOINTMENT_ID, nextAppointment.getAppointmentId());
                startActivity(i);
            }
        });
    }

    private void bindData(View v) {
        User u = repo.getSession().getCurrentUser();
        String name = u != null ? u.getFullName() : "Patient";
        ((TextView) v.findViewById(R.id.tvGreeting)).setText(DateUtils.greetingByTime() + ",");
        ((TextView) v.findViewById(R.id.tvPatientName)).setText(name);
        AvatarHelper.loadAvatar(requireContext(), v.findViewById(R.id.ivPatientAvatar), u != null ? u.getPhotoUrl() : "", name);

        // Upcoming appointment
        String patId = repo.getSession().getLinkedEntityId();
        nextAppointment = null;
        for (Appointment a : repo.getAppointments()) {
            if (patId.equals(a.getPatientId()) &&
                    (Constants.APPT_CONFIRMED.equals(a.getStatus()) || Constants.APPT_PENDING.equals(a.getStatus()))) {
                nextAppointment = a;
                break;
            }
        }
        TextView tvDoc = v.findViewById(R.id.tvUpcomingDoctor);
        TextView tvMeta = v.findViewById(R.id.tvUpcomingMeta);
        TextView tvStatus = v.findViewById(R.id.tvUpcomingStatus);
        View btnQr = v.findViewById(R.id.btnUpcomingQr);
        if (nextAppointment != null) {
            tvDoc.setText(nextAppointment.getDoctorName());
            tvMeta.setText(nextAppointment.getDepartmentName() + "  •  "
                    + DateUtils.formatIsoToDisplay(nextAppointment.getDate()) + ", " + nextAppointment.getTimeSlot());
            tvStatus.setText(nextAppointment.getStatus().toUpperCase());
            btnQr.setVisibility(View.VISIBLE);
        } else {
            tvDoc.setText("No upcoming visits");
            tvMeta.setText("Book a consultation with our specialists today.");
            tvStatus.setText("NONE");
            btnQr.setVisibility(View.GONE);
        }

        // Departments horizontal list
        RecyclerView rvDepts = v.findViewById(R.id.rvDepartments);
        rvDepts.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false));
        List<Department> depts = repo.getDepartments();
        rvDepts.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                return new RecyclerView.ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_department_card, p, false)) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                Department d = depts.get(pos);
                ((TextView) h.itemView.findViewById(R.id.tvDeptName)).setText(d.getName());
                ((TextView) h.itemView.findViewById(R.id.tvDeptCount)).setText(d.getDoctorCount() + " Doctors");
                try {
                    int tint = Color.parseColor(d.getColorHex());
                    ImageView iv = h.itemView.findViewById(R.id.ivDeptIcon);
                    iv.setColorFilter(tint);
                } catch (Exception ignored) {}
                h.itemView.setOnClickListener(x -> ((PatientMainActivity) requireActivity()).openDoctorsWithFilter(d.getName()));
            }
            @Override public int getItemCount() { return depts.size(); }
        });

        // Top Doctors
        RecyclerView rvDocs = v.findViewById(R.id.rvTopDoctors);
        rvDocs.setLayoutManager(new LinearLayoutManager(requireContext()));
        DoctorAdapter docAdapter = new DoctorAdapter(new DoctorAdapter.Listener() {
            @Override public void onViewProfile(Doctor d) {
                Intent i = new Intent(requireContext(), DoctorDetailActivity.class);
                i.putExtra(Constants.EXTRA_DOCTOR_ID, d.getDoctorId());
                startActivity(i);
            }
            @Override public void onBook(Doctor d) {
                Intent i = new Intent(requireContext(), BookAppointmentActivity.class);
                i.putExtra(Constants.EXTRA_DOCTOR_ID, d.getDoctorId());
                startActivity(i);
            }
        });
        List<Doctor> top = new ArrayList<>();
        for (Doctor d : repo.getDoctors()) {
            if (d.isActive()) top.add(d);
            if (top.size() >= 3) break;
        }
        docAdapter.submitList(top);
        rvDocs.setAdapter(docAdapter);
    }
}
