package com.medicare.hospital.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.medicare.hospital.R;
import com.medicare.hospital.utils.UiHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable Material 3 card adapter for appointments, records, prescriptions, bills,
 * beds, medicines, labs, inventory, ambulances, notifications, and audit logs.
 */
public class GenericCardAdapter extends RecyclerView.Adapter<GenericCardAdapter.VH> {
    public static class RowItem {
        public String title;
        public String subtitle;
        public String status;
        public String detail1;
        public String detail2;
        public String action1Label;
        public String action2Label;
        public Runnable onAction1;
        public Runnable onAction2;
        public Runnable onClick;

        public RowItem(String title, String subtitle, String status, String detail1, String detail2) {
            this.title = title;
            this.subtitle = subtitle;
            this.status = status;
            this.detail1 = detail1;
            this.detail2 = detail2;
        }

        public RowItem withAction1(String label, Runnable r) {
            this.action1Label = label; this.onAction1 = r; return this;
        }

        public RowItem withAction2(String label, Runnable r) {
            this.action2Label = label; this.onAction2 = r; return this;
        }

        public RowItem withClick(Runnable r) {
            this.onClick = r; return this;
        }
    }

    private List<RowItem> items = new ArrayList<>();

    public void submitList(List<RowItem> list) {
        this.items = list == null ? new ArrayList<>() : new ArrayList<>(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_generic_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RowItem item = items.get(position);
        h.tvTitle.setText(item.title);

        if (item.subtitle != null && !item.subtitle.isEmpty()) {
            h.tvSubtitle.setVisibility(View.VISIBLE);
            h.tvSubtitle.setText(item.subtitle);
        } else {
            h.tvSubtitle.setVisibility(View.GONE);
        }

        if (item.status != null && !item.status.isEmpty()) {
            h.tvStatus.setVisibility(View.VISIBLE);
            UiHelper.styleStatusBadge(h.tvStatus, item.status);
        } else {
            h.tvStatus.setVisibility(View.GONE);
        }

        if (item.detail1 != null && !item.detail1.isEmpty()) {
            h.tvDetail1.setVisibility(View.VISIBLE);
            h.tvDetail1.setText(item.detail1);
        } else {
            h.tvDetail1.setVisibility(View.GONE);
        }

        if (item.detail2 != null && !item.detail2.isEmpty()) {
            h.tvDetail2.setVisibility(View.VISIBLE);
            h.tvDetail2.setText(item.detail2);
        } else {
            h.tvDetail2.setVisibility(View.GONE);
        }

        boolean hasA1 = item.action1Label != null && item.onAction1 != null;
        boolean hasA2 = item.action2Label != null && item.onAction2 != null;
        if (!hasA1 && !hasA2) {
            h.actionsRow.setVisibility(View.GONE);
        } else {
            h.actionsRow.setVisibility(View.VISIBLE);
            h.btn1.setVisibility(hasA1 ? View.VISIBLE : View.GONE);
            h.btn2.setVisibility(hasA2 ? View.VISIBLE : View.GONE);
            if (hasA1) {
                h.btn1.setText(item.action1Label);
                h.btn1.setOnClickListener(v -> item.onAction1.run());
            }
            if (hasA2) {
                h.btn2.setText(item.action2Label);
                h.btn2.setOnClickListener(v -> item.onAction2.run());
            }
        }
        h.itemView.setOnClickListener(item.onClick != null ? v -> item.onClick.run() : null);
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvSubtitle, tvStatus, tvDetail1, tvDetail2;
        final LinearLayout actionsRow;
        final MaterialButton btn1, btn2;

        VH(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSubtitle = v.findViewById(R.id.tvSubtitle);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvDetail1 = v.findViewById(R.id.tvDetail1);
            tvDetail2 = v.findViewById(R.id.tvDetail2);
            actionsRow = v.findViewById(R.id.actionsRow);
            btn1 = v.findViewById(R.id.btnAction1);
            btn2 = v.findViewById(R.id.btnAction2);
        }
    }
}
