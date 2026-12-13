package com.bizmanager.app.presentation.staff;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.AuditLogEntity;
import com.bizmanager.app.databinding.ItemAuditLogBinding;
import com.bizmanager.app.utils.date.DateUtils;

/**
 * RecyclerView adapter displaying staff and security audit log entries.
 */
public class AuditLogAdapter extends ListAdapter<AuditLogEntity, AuditLogAdapter.ViewHolder> {

    public AuditLogAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<AuditLogEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<AuditLogEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull AuditLogEntity oldItem, @NonNull AuditLogEntity newItem) {
                    return oldItem.getLogId().equals(newItem.getLogId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull AuditLogEntity oldItem, @NonNull AuditLogEntity newItem) {
                    return oldItem.getCreatedAt() == newItem.getCreatedAt()
                            && oldItem.getSummary().equals(newItem.getSummary());
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAuditLogBinding binding = ItemAuditLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAuditLogBinding binding;

        ViewHolder(@NonNull ItemAuditLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull AuditLogEntity log) {
            binding.tvAuditAction.setText(log.getAction().replace('_', ' '));
            binding.tvAuditSummary.setText(log.getSummary());
            binding.tvAuditMeta.setText(log.getActorName() + " • " + DateUtils.formatDisplayDateTime(log.getCreatedAt()));
        }
    }
}
