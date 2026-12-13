package com.bizmanager.app.presentation.staff;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.InvitationEntity;
import com.bizmanager.app.databinding.ItemStaffInvitationBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.date.DateUtils;

/**
 * RecyclerView adapter displaying staff invitations with invite code and revoke action.
 */
public class InvitationAdapter extends ListAdapter<InvitationEntity, InvitationAdapter.ViewHolder> {

    public interface OnRevokeClickListener {
        void onRevokeClick(@NonNull InvitationEntity invitation);
    }

    private final OnRevokeClickListener revokeListener;
    private boolean canManage = false;

    public InvitationAdapter(@NonNull OnRevokeClickListener revokeListener) {
        super(DIFF_CALLBACK);
        this.revokeListener = revokeListener;
    }

    public void setCanManage(boolean canManage) {
        this.canManage = canManage;
        notifyDataSetChanged();
    }

    private static final DiffUtil.ItemCallback<InvitationEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<InvitationEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull InvitationEntity oldItem, @NonNull InvitationEntity newItem) {
                    return oldItem.getInvitationId().equals(newItem.getInvitationId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull InvitationEntity oldItem, @NonNull InvitationEntity newItem) {
                    return oldItem.getStatus().equals(newItem.getStatus())
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStaffInvitationBinding binding = ItemStaffInvitationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemStaffInvitationBinding binding;

        ViewHolder(@NonNull ItemStaffInvitationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull InvitationEntity invite) {
            binding.tvInviteeName.setText(invite.getInviteeName());
            binding.tvInviteeEmail.setText(invite.getEmail());
            binding.tvInviteRole.setText(invite.getRole());
            binding.tvInviteStatus.setText(invite.getStatus());
            binding.tvInviteCode.setText("Code: " + invite.getInviteCode());
            binding.tvInviteDate.setText("Sent " + DateUtils.formatDisplayDate(invite.getCreatedAt()));

            boolean showRevoke = canManage && AppConstants.INVITE_PENDING.equals(invite.getStatus());
            binding.btnRevokeInvite.setVisibility(showRevoke ? View.VISIBLE : View.GONE);
            binding.btnRevokeInvite.setOnClickListener(v -> revokeListener.onRevokeClick(invite));
        }
    }
}
