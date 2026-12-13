package com.bizmanager.app.presentation.sync;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.databinding.ItemSyncQueueBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.date.DateUtils;

/**
 * RecyclerView adapter for sync queue items, showing status, retry count, errors, and conflict actions.
 */
public class SyncQueueAdapter extends ListAdapter<SyncQueueEntity, SyncQueueAdapter.ViewHolder> {

    public interface OnSyncItemActionListener {
        void onKeepLocalRetry(@NonNull SyncQueueEntity item);
        void onDiscardLocal(@NonNull SyncQueueEntity item);
    }

    private final OnSyncItemActionListener listener;

    public SyncQueueAdapter(@NonNull OnSyncItemActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<SyncQueueEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SyncQueueEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull SyncQueueEntity oldItem, @NonNull SyncQueueEntity newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull SyncQueueEntity oldItem, @NonNull SyncQueueEntity newItem) {
                    return oldItem.getSyncStatus().equals(newItem.getSyncStatus())
                            && oldItem.getRetryCount() == newItem.getRetryCount()
                            && String.valueOf(oldItem.getLastError()).equals(String.valueOf(newItem.getLastError()));
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSyncQueueBinding binding = ItemSyncQueueBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemSyncQueueBinding binding;

        ViewHolder(@NonNull ItemSyncQueueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull SyncQueueEntity item) {
            binding.tvSyncEntity.setText(item.getOperationType() + " • " + item.getEntityType());
            binding.tvSyncStatus.setText(item.getSyncStatus());
            binding.tvSyncMeta.setText("Retries: " + item.getRetryCount()
                    + " • " + DateUtils.formatDisplayDateTime(item.getCreatedAt()));

            if (item.getLastError() != null && !item.getLastError().isEmpty()) {
                binding.tvSyncError.setVisibility(View.VISIBLE);
                binding.tvSyncError.setText(item.getLastError());
            } else {
                binding.tvSyncError.setVisibility(View.GONE);
            }

            boolean needsResolution = AppConstants.SYNC_CONFLICT.equals(item.getSyncStatus())
                    || AppConstants.SYNC_FAILED.equals(item.getSyncStatus());
            binding.layoutSyncActions.setVisibility(needsResolution ? View.VISIBLE : View.GONE);
            binding.btnKeepLocal.setOnClickListener(v -> listener.onKeepLocalRetry(item));
            binding.btnDiscardLocal.setOnClickListener(v -> listener.onDiscardLocal(item));
        }
    }
}
