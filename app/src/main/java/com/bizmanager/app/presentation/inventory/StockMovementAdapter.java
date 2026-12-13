package com.bizmanager.app.presentation.inventory;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.databinding.ItemStockMovementBinding;
import com.bizmanager.app.utils.date.DateUtils;

public class StockMovementAdapter extends ListAdapter<StockMovementEntity, StockMovementAdapter.MovementViewHolder> {

    public StockMovementAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public MovementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStockMovementBinding binding = ItemStockMovementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MovementViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MovementViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class MovementViewHolder extends RecyclerView.ViewHolder {
        private final ItemStockMovementBinding binding;

        MovementViewHolder(@NonNull ItemStockMovementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull StockMovementEntity item) {
            binding.tvProductName.setText(item.getProductNameSnapshot());
            binding.tvMovementType.setText(item.getMovementType() + " • Qty: " + item.getQuantity().toPlainString());
            binding.tvStockDelta.setText(
                    item.getPreviousStock().toPlainString() + " → " + item.getNewStock().toPlainString()
            );
            binding.tvTimestamp.setText(DateUtils.formatDisplayDateTime(item.getCreatedAt()));
        }
    }

    private static final DiffUtil.ItemCallback<StockMovementEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<StockMovementEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull StockMovementEntity oldItem, @NonNull StockMovementEntity newItem) {
                    return oldItem.getMovementId().equals(newItem.getMovementId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull StockMovementEntity oldItem, @NonNull StockMovementEntity newItem) {
                    return oldItem.getCreatedAt() == newItem.getCreatedAt();
                }
            };
}
