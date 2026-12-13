package com.bizmanager.app.presentation.customers;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.databinding.ItemLedgerEntryBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;

/**
 * Shared RecyclerView adapter for Customer and Supplier ledger timelines.
 */
public class LedgerAdapter extends ListAdapter<LedgerEntryEntity, LedgerAdapter.LedgerViewHolder> {

    public LedgerAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public LedgerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLedgerEntryBinding binding = ItemLedgerEntryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LedgerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LedgerViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class LedgerViewHolder extends RecyclerView.ViewHolder {
        private final ItemLedgerEntryBinding binding;

        LedgerViewHolder(@NonNull ItemLedgerEntryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull LedgerEntryEntity item) {
            binding.tvEntryType.setText(item.getEntryType());
            binding.tvDescription.setText(item.getDescription() != null ? item.getDescription() : "");
            binding.tvDate.setText(DateUtils.formatDisplayDateTime(item.getCreatedAt()));
            long amountMinor = item.getDebitMinor() > 0 ? item.getDebitMinor() : item.getCreditMinor();
            String prefix = item.getDebitMinor() > 0 ? "+ " : "- ";
            binding.tvAmount.setText(prefix + MoneyUtils.format(amountMinor, AppConstants.DEFAULT_CURRENCY_CODE));
            binding.tvBalanceAfter.setText("Bal: " + MoneyUtils.format(item.getBalanceAfterMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
        }
    }

    private static final DiffUtil.ItemCallback<LedgerEntryEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<LedgerEntryEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull LedgerEntryEntity oldItem, @NonNull LedgerEntryEntity newItem) {
                    return oldItem.getEntryId().equals(newItem.getEntryId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull LedgerEntryEntity oldItem, @NonNull LedgerEntryEntity newItem) {
                    return oldItem.getCreatedAt() == newItem.getCreatedAt()
                            && oldItem.getBalanceAfterMinor() == newItem.getBalanceAfterMinor();
                }
            };
}
