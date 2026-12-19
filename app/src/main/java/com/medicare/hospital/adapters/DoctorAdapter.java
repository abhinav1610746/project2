package com.medicare.hospital.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicare.hospital.R;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.utils.AvatarHelper;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.UiHelper;

import java.util.ArrayList;
import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.VH> {
    public interface Listener {
        void onViewProfile(Doctor doctor);
        void onBook(Doctor doctor);
    }

    private List<Doctor> items = new ArrayList<>();
    private final Listener listener;

    public DoctorAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Doctor> list) {
        this.items = list == null ? new ArrayList<>() : new ArrayList<>(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_doctor_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Doctor d = items.get(position);
        AvatarHelper.loadAvatar(h.itemView.getContext(), h.avatar, d.getPhotoUrl(), d.getFullName());
        h.name.setText(d.getFullName());
        h.spec.setText(d.getSpecialization() + " • " + d.getDepartmentName());
        h.meta.setText(d.getQualification() + "  •  " + d.getExperienceYears() + " yrs exp  •  ★ " + d.getRating());
        h.fee.setText(DateUtils.formatCurrency(d.getConsultationFee()));
        UiHelper.styleStatusBadge(h.availability, d.isAvailable() ? "available" : "occupied");
        if (!d.isAvailable()) h.availability.setText("Busy");

        h.btnProfile.setOnClickListener(v -> listener.onViewProfile(d));
        h.btnBook.setOnClickListener(v -> listener.onBook(d));
        h.itemView.setOnClickListener(v -> listener.onViewProfile(d));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final TextView name, spec, meta, fee, availability;
        final View btnProfile, btnBook;

        VH(@NonNull View v) {
            super(v);
            avatar = v.findViewById(R.id.ivDoctorAvatar);
            name = v.findViewById(R.id.tvDoctorName);
            spec = v.findViewById(R.id.tvSpecialization);
            meta = v.findViewById(R.id.tvMeta);
            fee = v.findViewById(R.id.tvFee);
            availability = v.findViewById(R.id.tvAvailability);
            btnProfile = v.findViewById(R.id.btnViewProfile);
            btnBook = v.findViewById(R.id.btnBook);
        }
    }
}
