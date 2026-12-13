package com.bizmanager.app.presentation.staff;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.databinding.ItemStaffMemberBinding;
import com.bizmanager.app.utils.date.DateUtils;

/**
 * RecyclerView adapter displaying business staff members, roles, and active/suspended status.
 */
public class StaffMemberAdapter extends ListAdapter<MemberEntity, StaffMemberAdapter.ViewHolder> {

    public interface OnMemberClickListener {
        void onMemberClick(@NonNull MemberEntity member);
    }

    private final OnMemberClickListener listener;

    public StaffMemberAdapter(@NonNull OnMemberClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<MemberEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<MemberEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull MemberEntity oldItem, @NonNull MemberEntity newItem) {
                    return oldItem.getUid().equals(newItem.getUid())
                            && oldItem.getBusinessId().equals(newItem.getBusinessId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull MemberEntity oldItem, @NonNull MemberEntity newItem) {
                    return oldItem.getRole().equals(newItem.getRole())
                            && oldItem.isActive() == newItem.isActive()
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStaffMemberBinding binding = ItemStaffMemberBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemStaffMemberBinding binding;

        ViewHolder(@NonNull ItemStaffMemberBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull MemberEntity member) {
            String name = member.getDisplayName() != null && !member.getDisplayName().isEmpty()
                    ? member.getDisplayName() : "Team Member";
            binding.tvMemberName.setText(name);
            binding.tvMemberEmail.setText(member.getEmail() != null ? member.getEmail() : "");
            binding.tvMemberRole.setText(member.getRole());
            binding.tvMemberStatus.setText(member.isActive() ? "ACTIVE" : "SUSPENDED");
            binding.tvMemberJoined.setText("Joined " + DateUtils.formatDisplayDate(member.getJoinedAt()));
            binding.getRoot().setAlpha(member.isActive() ? 1.0f : 0.6f);
            binding.getRoot().setOnClickListener(v -> listener.onMemberClick(member));
        }
    }
}
